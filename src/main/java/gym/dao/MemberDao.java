package gym.dao;

import gym.model.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class MemberDao {
    private final Database db;
    public MemberDao(Database db) { this.db = db; }

    private Member read(ResultSet rs) throws SQLException {
        return new Member(rs.getInt("id"), rs.getString("full_name"), rs.getString("phone"),
                rs.getInt("trainer_id"), rs.getObject("expiry", LocalDate.class));
    }

    public List<Member> all() throws SQLException {
        List<Member> result = new ArrayList<>();
        try (var ps = db.prepare("SELECT * FROM members WHERE archived=FALSE ORDER BY id DESC");
             var rs = ps.executeQuery()) {
            while (rs.next()) result.add(read(rs));
        }
        return result;
    }

    public List<Member> assigned(int trainerId) throws SQLException {
        List<Member> result = new ArrayList<>();
        try (var ps = db.prepare("SELECT * FROM members WHERE archived=FALSE AND trainer_id=? ORDER BY id DESC", trainerId);
             var rs = ps.executeQuery()) {
            while (rs.next()) result.add(read(rs));
        }
        return result;
    }

    public Member lock(int id) throws SQLException {
        try (var ps = db.prepare("SELECT * FROM members WHERE id=? AND archived=FALSE FOR UPDATE", id);
             var rs = ps.executeQuery()) {
            if (!rs.next()) throw new GymException("Không tìm thấy hội viên.");
            return read(rs);
        }
    }

    public void save(Member m) throws SQLException {
        Integer trainer = m.getTrainerId() == 0 ? null : m.getTrainerId();
        if (m.getId() == 0) {
            db.update("INSERT INTO members(full_name,phone,trainer_id) VALUES(?,?,?)",
                    m.getName(), m.getPhone(), trainer);
        } else {
            db.update("UPDATE members SET full_name=?,phone=?,trainer_id=? WHERE id=? AND archived=FALSE",
                    m.getName(), m.getPhone(), trainer, m.getId());
        }
    }

    public void setExpiry(int id, LocalDate date) throws SQLException {
        db.update("UPDATE members SET expiry=? WHERE id=?", date, id);
    }

    public void archive(int id) throws SQLException {
        db.update("UPDATE members SET archived=TRUE,trainer_id=NULL WHERE id=? AND archived=FALSE", id);
    }
}
