package gym.dao;

import gym.model.*;
import java.sql.*;
import java.util.*;

public class TrainerDao {
    private final Database db;
    public TrainerDao(Database db) { this.db = db; }

    public List<Trainer> all(boolean admin) throws SQLException {
        List<Trainer> result = new ArrayList<>();
        try (var ps = db.prepare("SELECT * FROM trainers WHERE archived=FALSE ORDER BY id");
             var rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new Trainer(rs.getInt("id"), rs.getString("full_name"), rs.getString("phone"),
                        rs.getString("specialty"), rs.getString("work_schedule"),
                        admin ? rs.getLong("salary") : 0, rs.getBoolean("working")));
            }
        }
        return result;
    }

    public Trainer find(int id) throws SQLException {
        try (var ps = db.prepare("SELECT * FROM trainers WHERE id=? AND archived=FALSE", id);
             var rs = ps.executeQuery()) {
            if (!rs.next()) throw new GymException("Không tìm thấy huấn luyện viên.");
            return new Trainer(id, rs.getString("full_name"), rs.getString("phone"), rs.getString("specialty"),
                    rs.getString("work_schedule"), 0, rs.getBoolean("working"));
        }
    }

    public void save(Trainer t) throws SQLException {
        if (t.getId() == 0) {
            db.update("INSERT INTO trainers(full_name,phone,specialty,work_schedule,salary,working) VALUES(?,?,?,?,?,?)",
                    t.getName(), t.getPhone(), t.getSpecialty(), t.getSchedule(), t.getSalary(), t.isWorking());
        } else {
            db.update("UPDATE trainers SET full_name=?,phone=?,specialty=?,work_schedule=?,salary=?,working=? WHERE id=? AND archived=FALSE",
                    t.getName(), t.getPhone(), t.getSpecialty(), t.getSchedule(), t.getSalary(), t.isWorking(), t.getId());
        }
    }

    public void lock(int id, boolean requireWorking) throws SQLException {
        try (var ps = db.prepare("SELECT working FROM trainers WHERE id=? AND archived=FALSE FOR UPDATE", id);
             var rs = ps.executeQuery()) {
            if (!rs.next() || (requireWorking && !rs.getBoolean(1)))
                throw new GymException("HLV không còn làm việc.");
        }
    }

    public void archive(int id) throws SQLException {
        lock(id, false);
        try (var ps = db.prepare("SELECT id FROM members WHERE trainer_id=?", id); var rs = ps.executeQuery()) {
            if (rs.next()) throw new GymException("Hãy chuyển các hội viên sang HLV khác trước.");
        }
        db.update("UPDATE trainers SET archived=TRUE WHERE id=?", id);
    }
}
