package gym;

import gym.controller.GymController;
import gym.dao.Database;
import gym.model.*;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class CoachingTest {
    @Test void coaching() throws Exception {
        try (Database db = new Database("jdbc:h2:mem:coaching;MODE=MySQL", "sa", "")) {
            GymTest.checkWorkflow(db);
            workflow(db);
        }
    }

    static void workflow(Database db) throws Exception {
        var desk = new GymController(db);
        desk.login("admin", "pass12345");
        desk.save(new Trainer(0, "Hà", "0905000001", "Yoga", "Sáng", 8000000, true));
        desk.save(new Trainer(0, "Long", "0905000002", "Thể hình", "Chiều", 9000000, true));
        Trainer a = desk.trainers().getFirst(), b = desk.trainers().getLast();
        desk.save(new Member("Trang", "0905000003", a.getId()));
        Member m = desk.members().getFirst();
        desk.save(new Member("Thư", "0905000004", b.getId()));
        Member other = desk.members().getFirst();
        desk.createAccount(a, "trainer", "trainer12345");
        desk.createAccount(b, "second", "second12345");
        desk.createAccount(m, "customer", "customer12345");
        assertThrows(GymException.class, () -> desk.createAccount(other, "trainer", "something"));
        assertThrows(GymException.class, () -> desk.createAccount(m, "another", "something"));
        assertEquals("customer", desk.username(m));
        desk.save(new Plan(0, "Trải nghiệm", 1, 150000));
        for (Member person : desk.members()) {
            desk.register(person.getId(), desk.plans().getFirst(), new CashPayment(150000));
            desk.checkIn(person.getId());
        }
        GymController trainer = new GymController(db), customer = new GymController(db);
        trainer.login("trainer", "trainer12345");
        customer.login("customer", "customer12345");
        assertEquals(m.getId(), customer.myMember().getId());
        assertEquals(a.getId(), customer.myTrainer().getId());
        assertEquals(1, customer.invoices().size());
        assertEquals(m.getId(), customer.invoices().getFirst().memberId());
        assertEquals(1, customer.visits().size());
        assertEquals(m.getId(), customer.visits().getFirst().memberId());
        assertThrows(GymException.class, customer::members);
        assertThrows(GymException.class, customer::roster);
        assertThrows(GymException.class, () -> customer.save(m));
        assertThrows(GymException.class, () -> customer.checkIn(other.getId()));
        assertThrows(GymException.class, () -> customer.workouts(other.getId()));
        assertThrows(GymException.class, trainer::invoices);
        assertThrows(GymException.class, () -> trainer.fitness(other.getId()));
        assertThrows(GymException.class, () -> desk.fitness(m.getId()));
        assertEquals(1, trainer.roster().size());
        var profile = new FitnessProfile("Sức bền", "Mới", "Ưu tiên buổi ngắn");
        customer.updateFitness(profile);
        assertEquals(profile, trainer.fitness(m.getId()));
        LocalDateTime today = LocalDateTime.now().withNano(0);
        Workout w = new Workout(0, m.getId(), a.getId(), today, "Đi bộ", "5 phút", "Ghi chú", false, null);
        assertThrows(GymException.class, () -> customer.assign(w));
        assertThrows(GymException.class, () -> trainer.assign(new Workout(0, other.getId(), a.getId(),
                today, "Đi bộ", "5 phút", "", false, null)));
        trainer.assign(w);
        int id = customer.workouts(m.getId()).getFirst().id();
        Workout edit = new Workout(id, m.getId(), a.getId(), today, "Đi bộ", "8 phút", "Sửa", false, null);
        trainer.assign(edit);
        assertEquals("8 phút", customer.workouts(m.getId()).getFirst().volume());
        customer.complete(id, "Vừa sức");
        assertEquals("Vừa sức", trainer.workouts(m.getId()).getFirst().feedback());
        assertThrows(GymException.class, () -> customer.complete(id, "Ghi đè"));
        assertThrows(GymException.class, () -> trainer.cancel(edit));
        assertThrows(GymException.class, () -> trainer.assign(edit));
        trainer.assign(new Workout(0, m.getId(), a.getId(), today.plusDays(1), "Bài sau", "5 phút", "", false, null));
        Workout future = trainer.workouts(m.getId()).getFirst();
        assertThrows(GymException.class, () -> customer.complete(future.id(), ""));
        trainer.cancel(future);
        assertEquals(1, customer.workouts(m.getId()).size());
        trainer.assign(w);
        desk.save(new Member(m.getId(), m.getName(), m.getPhone(), b.getId(), null));
        assertTrue(trainer.roster().isEmpty());
        assertThrows(GymException.class, () -> trainer.workouts(m.getId()));
        assertThrows(GymException.class, () -> trainer.assign(w));
        assertEquals(1, customer.workouts(m.getId()).size());
        trainer.login("second", "second12345");
        assertEquals(profile, trainer.fitness(m.getId()));
        assertTrue(trainer.workouts(m.getId()).isEmpty());
        trainer.assign(new Workout(0, other.getId(), b.getId(), today, "Riêng", "1 lần", "", false, null));
        int otherId = trainer.workouts(other.getId()).getFirst().id();
        assertThrows(GymException.class, () -> customer.complete(otherId, "Sai người"));
        desk.save(new Trainer(b.getId(), b.getName(), b.getPhone(), "Gym", "Chiều", 1, false));
        assertThrows(GymException.class, trainer::roster);
        assertThrows(GymException.class, () -> trainer.login("second", "second12345"));
        desk.checkOut(customer.visits().getFirst().id());
        desk.remove(m);
        assertThrows(GymException.class, customer::myMember);
        assertThrows(GymException.class, () -> customer.login("customer", "customer12345"));
    }
}
