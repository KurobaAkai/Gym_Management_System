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
    private Account current;

    public GymController(Database db) {
        this.db = db;
        accounts = new AccountDao(db);
        members = new MemberDao(db);
        trainers = new TrainerDao(db);
        plans = new PlanDao(db);
        activity = new ActivityDao(db);
    }

    public void login(String username, String password) throws SQLException {
        current = null;
        current = accounts.login(username, password);
    }

    public void logout() { current = null; }

    public Account account() {
        if (current == null) throw new GymException("Hãy đăng nhập trước.");
        return current;
    }

    private void requireAdmin() {
        if (!account().isAdmin()) throw new GymException("Chỉ quản trị viên được dùng chức năng này.");
    }

    public List<Member> members() throws SQLException { account(); return members.all(); }
    public List<Plan> plans() throws SQLException { account(); return plans.all(); }
    public List<Trainer> trainers() throws SQLException { return trainers.all(account().isAdmin()); }
    public List<Visit> visits() throws SQLException { account(); return activity.visits(); }
    public List<Invoice> invoices() throws SQLException { account(); return activity.invoices(); }

    public void save(Member m) throws SQLException {
        account();
        db.transaction(() -> {
            if (m.getTrainerId() != 0) trainers.lock(m.getTrainerId(), true);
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
        account();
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
        account();
        db.transaction(() -> {
            Member member = members.lock(memberId);
            LocalDateTime now = LocalDateTime.now();
            if (!member.isActive(now.toLocalDate())) throw new GymException("Hội viên chưa có gói còn hạn.");
            activity.requireOutside(memberId);
            activity.enter(memberId, now);
        });
    }

    public void checkOut(int visitId) throws SQLException {
        account();
        activity.leave(visitId);
    }
}
