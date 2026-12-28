package gym.controller;

import gym.dao.*;
import gym.model.*;
import java.sql.SQLException;
import java.time.*;
import java.util.List;

public class GymController {
    private final Database db;
    private final AccountDao accounts;
    private final MemberDao members;
    private final TrainerDao trainers;
    private final PlanDao plans;
    private final ActivityDao activity;
    private final WorkoutDao training;
    private Account current;

    public GymController(Database db) {
        this.db = db;
        accounts = new AccountDao(db);
        members = new MemberDao(db);
        trainers = new TrainerDao(db);
        plans = new PlanDao(db);
        activity = new ActivityDao(db);
        training = new WorkoutDao(db);
    }

    public void login(String username, String password) throws SQLException {
        current = null;
        current = accounts.login(username, password);
    }

    public void logout() { current = null; }

    public void registerCustomer(String name, String phone, String user, String password, String confirm)
            throws SQLException {
        if (current != null) throw new GymException("Hãy đăng xuất trước khi đăng ký.");
        if (!password.equals(confirm)) throw new GymException("Mật khẩu xác nhận không khớp.");
        Member customer = new Member(name, phone, 0);
        db.transaction(() -> {
            Member saved = members.insert(customer);
            accounts.link(saved, user.strip(), password);
        });
    }

    public Account account() {
        if (current == null) throw new GymException("Hãy đăng nhập trước.");
        return current;
    }

    private void requireAdmin() {
        if (!account().isAdmin()) throw new GymException("Chỉ quản trị viên được dùng chức năng này.");
    }

    private void requireDesk() {
        if (!account().isDesk()) throw new GymException("Chức năng dành cho nhân viên tại quầy.");
    }

    public List<Member> members() throws SQLException { requireDesk(); return members.all(); }
    public List<Plan> plans() throws SQLException { requireDesk(); return plans.all(); }
    public List<Trainer> trainers() throws SQLException { requireDesk(); return trainers.all(account().isAdmin()); }

    public List<Visit> visits() throws SQLException {
        return activity.visits(account().isDesk() ? 0 : myMember().getId());
    }

    public List<Invoice> invoices() throws SQLException {
        return activity.invoices(account().isDesk() ? 0 : myMember().getId());
    }

    public String username(Person person) throws SQLException {
        requireAdmin();
        return accounts.username(person);
    }

    public void createAccount(Person person, String user, String password) throws SQLException {
        requireAdmin();
        db.transaction(() -> {
            if (person instanceof Trainer) trainers.lock(person.getId(), true);
            else members.lock(person.getId());
            accounts.link(person, user.strip(), password);
        });
    }

    public void save(Member m) throws SQLException {
        requireDesk();
        db.transaction(() -> {
            if (m.getTrainerId() != 0) trainers.lock(m.getTrainerId(), true);
            if (m.getId() != 0 && members.lock(m.getId()).getTrainerId() != m.getTrainerId())
                training.closePending(m.getId());
            members.save(m);
        });
    }

    public void save(Trainer t) throws SQLException { requireAdmin(); trainers.save(t); }
    public void save(Plan p) throws SQLException { requireAdmin(); plans.save(p); }

    public void remove(Member m) throws SQLException {
        requireAdmin();
        db.transaction(() -> {
            members.lock(m.getId());
            activity.requireOutside(m.getId());
            members.archive(m.getId());
        });
    }

    public void remove(Trainer t) throws SQLException {
        requireAdmin();
        db.transaction(() -> trainers.archive(t.getId()));
    }

    public void remove(Plan p) throws SQLException { requireAdmin(); plans.archive(p.getId()); }

    // Tạo mới và gia hạn dùng chung một quy tắc. Hai lệnh ghi cùng thành công hoặc cùng bị hủy.
    public void register(int memberId, Plan chosen, PaymentMethod payment) throws SQLException {
        requireDesk();
        db.transaction(() -> {
            Member member = members.lock(memberId);
            Plan plan = plans.lock(chosen.getId());
            if (chosen.getPrice() != plan.getPrice() || chosen.getMonths() != plan.getMonths()
                    || !chosen.getName().equals(plan.getName())) {
                throw new GymException("Thông tin gói đã đổi. Hãy mở lại cửa sổ đăng ký.");
            }
            LocalDateTime now = LocalDateTime.now();
            LocalDate start = member.nextStart(now.toLocalDate());
            String reference = payment.validate(plan.getPrice());
            members.setExpiry(memberId, plan.endDate(start));
            activity.addInvoice(member, plan, start, payment.getName(), reference, now);
        });
    }

    public void checkIn(int memberId) throws SQLException {
        requireDesk();
        db.transaction(() -> {
            Member member = members.lock(memberId);
            LocalDateTime now = LocalDateTime.now();
            if (!member.isActive(now.toLocalDate())) throw new GymException("Hội viên chưa có gói còn hạn.");
            activity.requireOutside(memberId);
            activity.enter(memberId, now);
        });
    }

    public void checkOut(int visitId) throws SQLException {
        requireDesk();
        activity.leave(visitId);
    }

    public Member myMember() throws SQLException {
        if (!account().isCustomer()) throw new GymException("Chỉ hội viên thực hiện được thao tác này.");
        return members.lock(current.getProfileId());
    }

    public Trainer myTrainer() throws SQLException {
        if (account().isCustomer()) {
            int id = myMember().getTrainerId();
            return id == 0 ? null : trainers.find(id);
        }
        if (!current.isTrainer()) throw new GymException("Chỉ HLV thực hiện được thao tác này.");
        Trainer t = trainers.find(current.getProfileId());
        if (!t.isWorking()) throw new GymException("HLV đang tạm nghỉ.");
        return t;
    }

    public List<Member> roster() throws SQLException {
        if (!account().isTrainer()) throw new GymException("Chỉ HLV được xem danh sách phụ trách.");
        return members.assigned(myTrainer().getId());
    }

    // Luôn kiểm tra phân công hiện tại, kể cả khi giao diện đang mở hồ sơ cũ.
    private Member checkMember(int id) throws SQLException {
        if (account().isCustomer() && current.getProfileId() == id) return myMember();
        if (current.isTrainer()) {
            trainers.lock(current.getProfileId(), true);
            Member m = members.lock(id);
            if (m.getTrainerId() == current.getProfileId()) return m;
        }
        throw new GymException("Bạn không được truy cập hồ sơ này.");
    }

    public FitnessProfile fitness(int memberId) throws SQLException {
        checkMember(memberId);
        return training.profile(memberId);
    }

    public void updateFitness(FitnessProfile profile) throws SQLException {
        db.transaction(() -> training.saveProfile(myMember().getId(), profile));
    }

    public List<Workout> workouts(int memberId) throws SQLException {
        Member m = checkMember(memberId);
        return training.list(memberId, m.getTrainerId(), current.isCustomer());
    }

    public void assign(Workout w) throws SQLException {
        if (!account().isTrainer() || current.getProfileId() != w.trainerId())
            throw new GymException("Chỉ HLV phụ trách được giao bài.");
        db.transaction(() -> {
            checkMember(w.memberId());
            if (w.scheduled().toLocalDate().isBefore(LocalDate.now()))
                throw new GymException("Chọn lịch từ hôm nay trở đi.");
            training.save(w);
        });
    }

    public void cancel(Workout w) throws SQLException {
        if (!account().isTrainer()) throw new GymException("Chỉ HLV được hủy bài.");
        db.transaction(() -> {
            checkMember(w.memberId());
            training.cancel(w.id(), w.memberId(), current.getProfileId());
        });
    }

    public void complete(int workoutId, String feedback) throws SQLException {
        if (feedback.length() > 250) throw new GymException("Phản hồi tối đa 250 ký tự.");
        db.transaction(() -> {
            Member m = myMember();
            training.complete(workoutId, m.getId(), m.getTrainerId(), feedback.strip());
        });
    }
}
