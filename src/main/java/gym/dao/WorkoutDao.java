package gym.dao;

import gym.model.*;
import java.sql.SQLException;
import java.time.*;
import java.util.*;

public class WorkoutDao {
    private final Database db;
    public WorkoutDao(Database db) { this.db = db; }

    public FitnessProfile profile(int memberId) throws SQLException {
        try (var ps = db.prepare("SELECT * FROM fitness_profiles WHERE member_id=?", memberId);
             var rs = ps.executeQuery()) {
            if (!rs.next()) return null;
            return new FitnessProfile(rs.getString("goal"), rs.getString("experience"), rs.getString("preferences"));
        }
    }

    public void saveProfile(int id, FitnessProfile p) throws SQLException {
        if (profile(id) == null)
            db.update("INSERT INTO fitness_profiles(member_id,goal,experience,preferences) VALUES(?,?,?,?)",
                    id, p.goal(), p.experience(), p.preferences());
        else
            db.update("UPDATE fitness_profiles SET goal=?,experience=?,preferences=? WHERE member_id=?",
                    p.goal(), p.experience(), p.preferences(), id);
    }

    public List<Workout> list(int memberId, int trainerId, boolean customer) throws SQLException {
        List<Workout> result = new ArrayList<>();
        try (var ps = db.prepare("""
                SELECT * FROM workouts WHERE member_id=? AND cancelled=FALSE
                AND (trainer_id=? OR (?=TRUE AND completed=TRUE))
                ORDER BY completed,scheduled_at,id
                """, memberId, trainerId, customer); var rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new Workout(rs.getInt("id"), memberId, rs.getInt("trainer_id"),
                        rs.getObject("scheduled_at", LocalDateTime.class), rs.getString("exercise"),
                        rs.getString("volume_text"), rs.getString("guidance"), rs.getBoolean("completed"),
                        rs.getString("feedback")));
            }
        }
        return result;
    }

    public void save(Workout w) throws SQLException {
        if (w.id() == 0)
            db.update("""
                    INSERT INTO workouts(member_id,trainer_id,scheduled_at,exercise,volume_text,guidance)
                    VALUES(?,?,?,?,?,?)
                    """, w.memberId(), w.trainerId(), w.scheduled(), w.exercise(), w.volume(), w.guidance());
        else
            db.update("""
                    UPDATE workouts SET scheduled_at=?,exercise=?,volume_text=?,guidance=?
                    WHERE id=? AND member_id=? AND trainer_id=? AND completed=FALSE AND cancelled=FALSE
                    """, w.scheduled(), w.exercise(), w.volume(), w.guidance(), w.id(), w.memberId(), w.trainerId());
    }

    public void closePending(int memberId) throws SQLException {
        try (var ps = db.prepare("UPDATE workouts SET cancelled=TRUE WHERE member_id=? AND completed=FALSE", memberId)) {
            ps.executeUpdate();
        }
    }

    public void cancel(int id, int memberId, int trainerId) throws SQLException {
        db.update("""
                UPDATE workouts SET cancelled=TRUE
                WHERE id=? AND member_id=? AND trainer_id=? AND completed=FALSE AND cancelled=FALSE
                """, id, memberId, trainerId);
    }

    public void complete(int id, int memberId, int trainerId, String feedback) throws SQLException {
        db.update("""
                UPDATE workouts SET completed=TRUE,feedback=?
                WHERE id=? AND member_id=? AND trainer_id=? AND completed=FALSE AND cancelled=FALSE AND scheduled_at<?
                """, feedback, id, memberId, trainerId, LocalDate.now().plusDays(1).atStartOfDay());
    }
}
