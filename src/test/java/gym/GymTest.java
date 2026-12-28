package gym;

import gym.dao.*;
import gym.model.*;
import gym.controller.GymController;
import org.junit.jupiter.api.*;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class GymTest {
    @Test void demoMembers() throws Exception {
        try (Database db = new Database("jdbc:h2:mem:demoMembers;MODE=MySQL", "sa", "")) {
            SampleData.initialize(db, true);
            SampleData.initialize(db, true);
            GymController c = new GymController(db);
            c.login("admin", "admin12345");
            var members = c.members();
            assertEquals(15, members.size());
            assertEquals(15, members.stream().map(Member::getName).distinct().count());
            assertTrue(members.stream().noneMatch(m -> m.getName().equals("Trần Văn Thọ")));
            assertEquals(4, c.trainers().size());
            assertEquals(13, c.invoices().size());
            for (Invoice bill : c.invoices()) {
                assertTrue(members.stream().anyMatch(m -> m.getId() == bill.memberId()
                        && m.getName().equals(bill.memberName())));
            }
            c.login("customer", "customer12345");
            assertEquals("Chu Tiến Dũng", c.myMember().getName());
            assertEquals("Trần Văn Thọ", c.myTrainer().getName());
            assertEquals(4, c.workouts(c.myMember().getId()).size());
            c.login("trainer", "trainer12345");
            assertEquals("Trần Văn Thọ", c.myTrainer().getName());
            assertEquals(2, c.roster().size());
            assertEquals("Chu Tiến Dũng", c.roster().getFirst().getName());
            assertEquals("Phạm Tiến Dũng", c.roster().getLast().getName());
            for (Member m : c.roster()) {
                assertEquals(c.myTrainer().getId(), m.getTrainerId());
                assertNotNull(c.fitness(m.getId()));
                assertFalse(c.workouts(m.getId()).isEmpty());
            }
            c.logout();
            c.registerCustomer("An", "0901000000", "an_test", "test12345", "test12345");
            c.login("an_test", "test12345");
            assertTrue(c.myMember().getId() > 28);
        }
    }

    @Test void customerRegistration() throws Exception {
        try (Database db = new Database("jdbc:h2:mem:signup;MODE=MySQL", "sa", "")) {
            GymController c = new GymController(db);
            MemberDao members = new MemberDao(db);
            AccountDao accounts = new AccountDao(db);
            String pass = "test12345";
            accounts.create("admin", pass, "Quản trị", "ADMIN");
            members.save(new Member("An", "0900000001", 0));
            Member existing = members.all().getFirst();
            assertThrows(GymException.class, () -> c.registerCustomer("Bình", "0900000001", "binh", pass, pass));
            assertNull(accounts.username(existing));
            String phone = "0900000002";
            assertThrows(GymException.class, () -> c.registerCustomer("Bình", "123", "binh", pass, pass));
            assertThrows(GymException.class, () -> c.registerCustomer("Bình", phone, "binh", pass, "khác"));
            assertThrows(GymException.class, () -> c.registerCustomer("Bình", phone, "binh", "123", "123"));
            assertThrows(GymException.class, () -> c.registerCustomer("Bình", phone, "admin", pass, pass));
            assertEquals(1, members.all().size(), "Không để lại hồ sơ nếu tạo tài khoản thất bại");
            c.registerCustomer(" Bình ", phone, " binh ", pass, pass);
            assertThrows(GymException.class, c::account);
            c.login("binh", pass);
            assertTrue(c.account().isCustomer());
            assertEquals(phone, c.myMember().getPhone());
            assertEquals("Bình", c.myMember().getName());
            assertNull(c.myMember().getExpiry());
            assertNull(c.myTrainer());
            assertTrue(c.invoices().isEmpty());
            assertThrows(GymException.class, c::members);
            assertThrows(GymException.class, () -> c.createAccount(existing, "an1", pass));
            c.login("admin", pass);
            c.createAccount(existing, "an1", pass);
            assertEquals("an1", c.username(existing));
            c.remove(existing);
            c.logout();
            assertThrows(GymException.class, () -> c.registerCustomer("An", "0900000001", "an2", pass, pass));
        }
    }

    @Test void dateRules() {
        LocalDate day = LocalDate.of(2026, 12, 14);
        Member m = new Member(1, "An", "0900000000", 0, day);
        assertTrue(m.isActive(day));
        assertEquals("Sắp hết hạn", m.status(day));
        assertEquals(day.plusDays(1), m.nextStart(day));
        assertFalse(m.isActive(day.plusDays(1)));
        assertEquals(day.plusDays(2), m.nextStart(day.plusDays(2)));
        assertEquals(day.plusMonths(1).minusDays(1), new Plan(1, "A", 1, 10).endDate(day));
    }

    @Test void validation() {
        assertThrows(GymException.class, () -> new Member("An", "9234", 0));
        assertThrows(GymException.class, () -> new Plan(0, "A", 0, 100));
        assertThrows(GymException.class, () -> new BankTransfer("").validate(1));
        assertEquals(50000, new CashPayment(400000).change(350000));
    }

    @Test void workflow() throws Exception {
        try (Database db = new Database("jdbc:h2:mem:workflow;MODE=MySQL", "sa", "")) {
            checkWorkflow(db);
        }
    }

    // Dùng riêng với một database MySQL trống, tách biệt dữ liệu thật.
    public static void main(String[] args) throws Exception {
        if (!"YES".equals(System.getenv("EMPTY_TEST_DB"))) throw new IllegalStateException();
        try (Database db = Database.open(true)) {
            if (!new AccountDao(db).empty()) throw new IllegalStateException("Cần database trống");
            checkWorkflow(db);
            CoachingTest.workflow(db);
            System.out.println("MYSQL WORKFLOW OK");
        }
    }

    static void checkWorkflow(Database db) throws Exception {
        AccountDao accounts = new AccountDao(db);
        accounts.create("admin", "pass12345", "Quản lý", "ADMIN");
        accounts.create("staff", "staff12345", "Nhân viên", "STAFF");
        GymController c = new GymController(db);
        assertThrows(GymException.class, c::members);
        assertThrows(GymException.class, () -> c.login("admin", "wrong"));
        c.login("admin", "pass12345");
        c.save(new Trainer(0, "Lan", "0911234567", "Yoga", "Sáng", 8000000, true));
        Trainer t = c.trainers().getFirst();
        c.save(new Member("Bình", "0981234567", t.getId()));
        Member m = c.members().getFirst();
        int id = m.getId();
        assertThrows(GymException.class, () -> c.save(new Member("B", m.getPhone(), 0)));
        assertThrows(GymException.class, () -> c.remove(t));
        assertThrows(GymException.class, () -> c.checkIn(id));
        c.save(new Plan(0, "Cơ bản", 1, 350000));
        Plan p = c.plans().getFirst();
        assertThrows(GymException.class, () -> c.register(id, p, new CashPayment(1)));
        assertTrue(c.invoices().isEmpty());
        c.register(id, p, new BankTransfer("GD123"));
        LocalDate expiry = c.members().getFirst().getExpiry();
        assertEquals(p.endDate(LocalDate.now()), expiry);
        assertThrows(GymException.class, () -> c.register(id, p, new BankTransfer("gd123")));
        assertEquals(expiry, c.members().getFirst().getExpiry(), "Rollback nếu lỗi ghi hóa đơn");
        assertEquals(1, c.invoices().size());
        c.register(id, p, new CashPayment(400000));
        assertEquals(expiry.plusDays(1), c.invoices().getFirst().start());
        c.checkIn(id);
        assertThrows(GymException.class, () -> c.checkIn(id));
        assertThrows(GymException.class, () -> c.remove(m));
        int visit = c.visits().getFirst().id();
        c.checkOut(visit);
        assertThrows(GymException.class, () -> c.checkOut(visit));
        assertFalse(c.visits().getFirst().isOpen());
        c.save(new Plan(p.getId(), "Mới", 3, 800000));
        assertThrows(GymException.class, () -> c.register(id, p, new CashPayment(900000)));
        c.save(new Member(id, "Bình An", m.getPhone(), 0, null));
        assertNotNull(c.members().getFirst().getExpiry());
        c.logout();
        assertThrows(GymException.class, c::invoices);
        c.login("staff", "staff12345");
        assertThrows(GymException.class, () -> c.remove(m));
        assertThrows(GymException.class, () -> c.save(p));
        assertThrows(GymException.class, () -> c.save(t));
        assertEquals(0, c.trainers().getFirst().getSalary());
        c.login("admin", "pass12345");
        c.remove(t);
        c.remove(m);
        c.remove(p);
        assertTrue(c.members().isEmpty());
        assertTrue(c.trainers().isEmpty());
        assertTrue(c.plans().isEmpty());
        Invoice bill = c.invoices().getFirst();
        assertEquals("Bình", bill.memberName());
        assertEquals("Cơ bản", bill.planName());
        assertEquals(350000, bill.amount());
    }
}
