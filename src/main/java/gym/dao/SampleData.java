package gym.dao;

import gym.model.*;
import java.sql.SQLException;
import java.time.*;
import java.util.List;

// Dữ liệu minh họa chỉ tạo khi khởi chạy lần đầu. Không ghi đè dữ liệu của người dùng.
public class SampleData {
    public static void initialize(Database db, boolean demo) throws SQLException {
        AccountDao accounts = new AccountDao(db);
        if (!accounts.empty()) return;
        db.transaction(() -> {
            var env = System.getenv();
            String admin = demo ? "admin12345" : env.get("GYM_ADMIN_PASSWORD");
            String staff = demo ? "staff12345" : env.get("GYM_STAFF_PASSWORD");
            if (admin == null || staff == null || admin.length() < 8 || staff.length() < 8)
                throw new GymException("Lần đầu chạy MySQL cần GYM_ADMIN_PASSWORD và GYM_STAFF_PASSWORD từ 8 ký tự.");
            accounts.create("admin", admin, "Minh Anh", "ADMIN");
            accounts.create("staff", staff, "Hoàng Nam", "STAFF");
            if (demo) populate(db);
        });
    }

    private static void populate(Database db) throws SQLException {
        TrainerDao trainers = new TrainerDao(db);
        trainers.save(new Trainer(0, "Ngô Tuấn Anh", "0900000111", "Thể hình", "06:00 – 14:00", 12000000, true));
        trainers.save(new Trainer(0, "Trần Mai Chi", "0900000222", "Yoga", "14:00 – 22:00", 11000000, true));
        trainers.save(new Trainer(0, "Lý Đức Long", "0900000333", "Boxing", "08:00 – 16:00", 13000000, true));
        var coaches = trainers.all(true);
        PlanDao plans = new PlanDao(db);
        plans.save(new Plan(0, "Cơ bản", 1, 350000));
        plans.save(new Plan(0, "Năng động", 3, 900000));
        plans.save(new Plan(0, "Bền bỉ", 6, 1650000));
        plans.save(new Plan(0, "Toàn diện", 12, 3000000));
        List<Plan> catalog = plans.all();

        String[] names = {"Lê Hồng Quân", "Trần Gia Hân", "Võ Khánh Linh", "Đào Văn Phúc", "Hồ Việt Dũng",
                "Bùi Thu Trang", "Phạm Ngọc Hà", "Vũ Anh Tú", "Lê Gia Bảo", "Nguyễn Huy Hoàng", "Đỗ Khánh An",
                "Trần Mỹ Duyên", "Phạm Thu Thảo", "Phan Quang Minh", "Võ Đức Anh", "Tạ Hải Yến", "Đỗ Thanh Vân",
                "Dương Việt Anh", "Ngô Kim Ngân", "Mai Bảo Châu", "Cao Anh Thư", "Nguyễn Thanh Sơn", "Trịnh Minh Trí",
                "Lưu Hải Nam", "Trần Thu Giang", "Nguyễn Hữu Đạt", "Phạm Minh Khoa", "Lê Thùy Dương"};
        MemberDao members = new MemberDao(db);
        for (int i = 0; i < names.length; i++) {
            int trainer = i % 4 == 3 ? 0 : coaches.get(i % 4).getId();
            members.save(new Member(names[i], "098100%04d".formatted(i), trainer));
        }

        ActivityDao activity = new ActivityDao(db);
        LocalDateTime now = LocalDateTime.now().withNano(0);
        List<Member> list = members.all();
        for (int i = 0; i < list.size() - 2; i++) {
            Member m = list.get(i);
            int monthsAgo = i / 5;
            LocalDateTime paid = now.minusMonths(monthsAgo).minusMinutes(i + 3);
            Plan plan = catalog.get(switch (monthsAgo) {
                case 0 -> i % 4;
                case 1 -> 1;
                case 2 -> i % 2 + 1;
                case 3 -> 2;
                default -> i % 3;
            });
            if (i >= 18 && i <= 21) {
                plan = catalog.get(1);
                paid = now.minusMonths(3).plusDays(i - 16);
            }
            LocalDate start = paid.toLocalDate();
            members.setExpiry(m.getId(), plan.endDate(start));
            boolean cash = i % 2 == 0;
            activity.addInvoice(m, plan, start, cash ? "Tiền mặt" : "Chuyển khoản",
                    cash ? null : "DEMO" + i, paid);
            if (i >= 5 && i < 15) {
                LocalDateTime entered = now.minusMinutes(10L * i);
                if (i < 9) activity.enter(m.getId(), entered);
                else db.update("INSERT INTO visits(member_id,entered,exited) VALUES(?,?,?)",
                        m.getId(), entered, entered.plusMinutes(45));
            }
        }
    }
}
