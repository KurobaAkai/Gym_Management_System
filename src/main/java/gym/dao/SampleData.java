package gym.dao;

import gym.model.*;
import java.sql.SQLException;
import java.time.*;
import java.util.List;

// Dữ liệu minh họa chỉ tạo khi khởi chạy lần đầu. Không ghi đè dữ liệu của người dùng.
public class SampleData {
    private static final String DEMO_TRAINER = "Trần Văn Thọ";
    private static final String DEMO_CUSTOMER = "Chu Tiến Dũng";
    private static final String SECOND_CUSTOMER = "Phạm Tiến Dũng";

    public static void initialize(Database db, boolean demo) throws SQLException {
        AccountDao accounts = new AccountDao(db);
        if (!accounts.empty()) {
            if (demo) db.transaction(() -> coaching(db));
            return;
        }
        db.transaction(() -> {
            var env = System.getenv();
            String admin = demo ? "admin12345" : env.get("GYM_ADMIN_PASSWORD");
            String staff = demo ? "staff12345" : env.get("GYM_STAFF_PASSWORD");
            if (admin == null || staff == null || admin.length() < 8 || staff.length() < 8)
                throw new GymException("Lần đầu chạy MySQL cần GYM_ADMIN_PASSWORD và GYM_STAFF_PASSWORD từ 8 ký tự.");
            accounts.create("admin", admin, "Minh Anh", "ADMIN");
            accounts.create("staff", staff, "Hoàng Nam", "STAFF");
            if (demo) {
                populate(db);
                coaching(db);
            }
        });
    }

    // Nâng cấp bản demo cũ đúng một lần, chỉ liên kết hồ sơ mẫu còn nguyên.
    private static void coaching(Database db) throws SQLException {
        try (var ps = db.prepare("SELECT username FROM accounts WHERE username IN ('trainer','customer')");
             var rs = ps.executeQuery()) {
            if (rs.next()) return;
        }
        AccountDao accounts = new AccountDao(db);
        WorkoutDao workouts = new WorkoutDao(db);
        for (Trainer t : new TrainerDao(db).all(true)) {
            if (!t.isWorking() || !t.getPhone().equals("0981000024") || !t.getName().equals(DEMO_TRAINER)) continue;
            if (accounts.username(t) != null) return;
            for (Member m : new MemberDao(db).assigned(t.getId())) {
                if (!m.getPhone().equals("0981000027") || !m.getName().equals(DEMO_CUSTOMER)) continue;
                if (accounts.username(m) != null || workouts.profile(m.getId()) != null) return;
                for (Member second : new MemberDao(db).assigned(t.getId())) {
                    if (second.getPhone().equals("0981000026") && second.getName().equals(SECOND_CUSTOMER)
                            && workouts.profile(second.getId()) == null && workouts.list(second.getId(), t.getId(), true).isEmpty()) {
                        workouts.saveProfile(second.getId(), new FitnessProfile("Cải thiện kỹ thuật", "Đã tập 6 tháng",
                                "Mình muốn được quan sát và góp ý tư thế khi tập với dây."));
                        workouts.save(new Workout(0, second.getId(), t.getId(), LocalDate.now().atTime(8,0),
                                "Kéo dây kháng lực", "2 hiệp × 8 lần", "Tập cùng HLV để xem lại tư thế.", false, null));
                    }
                }
                accounts.link(t, "trainer", "trainer12345");
                accounts.link(m, "customer", "customer12345");
                int id = m.getId();
                workouts.saveProfile(id, new FitnessProfile("Tăng sức bền", "Mới bắt đầu",
                        "Mình thích các buổi ngắn, ít bật nhảy và có thể tập vào buổi chiều."));
                LocalDateTime slot = LocalDate.now().atTime(17, 30);
                workouts.save(new Workout(0, id, t.getId(), slot.minusDays(2), "Đi bộ tại chỗ",
                        "5 phút", "Làm quen với nhịp tập.", false, null));
                workouts.complete(workouts.list(id, t.getId(), true).getFirst().id(), id, t.getId(), "Vừa sức, mình thích bài này.");
                workouts.save(new Workout(0, id, t.getId(), slot, "Đạp xe tại chỗ",
                        "8 phút", "Chọn nhịp thoải mái và ghi lại cảm nhận sau buổi tập.", false, null));
                workouts.save(new Workout(0, id, t.getId(), slot, "Đứng lên từ ghế",
                        "2 hiệp × 6 lần", "Buổi làm quen, ưu tiên kiểm soát động tác.", false, null));
                workouts.save(new Workout(0, id, t.getId(), slot.plusDays(2), "Đi bộ trên máy",
                        "10 phút", "Trao đổi với HLV về nhịp tập trước khi bắt đầu.", false, null));
                return;
            }
        }
    }

    private static void populate(Database db) throws SQLException {
        TrainerDao trainers = new TrainerDao(db);
        trainers.save(new Trainer(0, "Ngô Tuấn Anh", "0900000111", "Thể hình", "06:00 – 14:00", 12000000, true));
        trainers.save(new Trainer(0, "Trần Mai Chi", "0900000222", "Yoga", "14:00 – 22:00", 11000000, true));
        trainers.save(new Trainer(0, "Lý Đức Long", "0900000333", "Boxing", "08:00 – 16:00", 13000000, true));
        trainers.save(new Trainer(0, DEMO_TRAINER, "0981000024", "Thể lực", "08:00 – 18:00", 12000000, true));
        var coaches = trainers.all(true);
        PlanDao plans = new PlanDao(db);
        plans.save(new Plan(0, "Cơ bản", 1, 350000));
        plans.save(new Plan(0, "Năng động", 3, 900000));
        plans.save(new Plan(0, "Bền bỉ", 6, 1650000));
        plans.save(new Plan(0, "Toàn diện", 12, 3000000));
        List<Plan> catalog = plans.all();

        String[] names = {
                "Hoàng Bảo Minh", "Đinh Việt Dũng", "Hoàng Bảo Long", "Hoàng Gia Nhật Anh",
                "Vũ Duy Tiến Thành", "Vũ Nhất Phong", "Phạm Trung Hiếu", "Nguyễn Thọ Anh Đức",
                "Nguyễn Chí Kiên", "Nguyễn Gia Bảo", "Nguyễn Ngọc Hùng", "Phùng Đoài Anh",
                "Nguyễn Việt Dũng", SECOND_CUSTOMER, DEMO_CUSTOMER
        };
        MemberDao members = new MemberDao(db);
        // Bỏ mã HV0025 của Thọ để giữ nguyên mã và số điện thoại của các hội viên còn lại.
        int id = 13;
        for (String name : names) {
            if (id == 25) id++;
            int slot = (id - 13) % 4;
            Integer trainer = slot == 3 ? null : coaches.get(slot).getId();
            if (name.equals(DEMO_CUSTOMER) || name.equals(SECOND_CUSTOMER)) {
                trainer = coaches.getLast().getId();
            }
            db.update("INSERT INTO members(id,full_name,phone,trainer_id) VALUES(?,?,?,?)",
                    id, name, "098100%04d".formatted(id - 1), trainer);
            id++;
        }

        ActivityDao activity = new ActivityDao(db);
        LocalDateTime now = LocalDateTime.now().withNano(0);
        for (Member m : members.all()) {
            if (m.getId() <= 14) continue;
            int i = 28 - m.getId();
            int monthsAgo = i / 5;
            LocalDateTime paid = now.minusMonths(monthsAgo).minusMinutes(i + 3);
            Plan plan = catalog.get(monthsAgo == 0 ? i % 4 : 1);
            if (i == 9 || i == 10) {
                // Hai gói sắp hết hạn để minh họa cảnh báo trên trang tổng quan.
                paid = now.minusMonths(3).plusDays(i - 6);
            } else if (i >= 12) {
                plan = catalog.get(0);
            }
            LocalDate start = paid.toLocalDate();
            members.setExpiry(m.getId(), plan.endDate(start));
            boolean cash = i % 2 == 0;
            activity.addInvoice(m, plan, start, cash ? "Tiền mặt" : "Chuyển khoản",
                    cash ? null : "DEMO" + i, paid);
            if (i >= 5 && i < 12) {
                LocalDateTime entered = now.minusMinutes(10L * i);
                if (i < 9) activity.enter(m.getId(), entered);
                else db.update("INSERT INTO visits(member_id,entered,exited) VALUES(?,?,?)",
                        m.getId(), entered, entered.plusMinutes(45));
            }
        }
    }
}
