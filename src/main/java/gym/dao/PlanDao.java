package gym.dao;

import gym.model.*;
import java.sql.*;
import java.util.*;

public class PlanDao {
    private final Database db;
    public PlanDao(Database db) { this.db = db; }
    
    //ResultSet là interface trong JDBC dùng để truy cập kết quả trả về của câu truy vấn SQL.
    private Plan read(ResultSet rs) throws SQLException {
        return new Plan(rs.getInt("id"), rs.getString("plan_name"), rs.getInt("months_count"), rs.getLong("price"));
    }

    public List<Plan> all() throws SQLException {
        List<Plan> result = new ArrayList<>();
        try (var ps = db.prepare("SELECT * FROM plans WHERE archived=FALSE ORDER BY price"); var rs = ps.executeQuery()) {
            while (rs.next()) result.add(read(rs));
        }
        return result;
    }
    
    public Plan lock(int id) throws SQLException {
        try (var ps = db.prepare("SELECT * FROM plans WHERE id=? AND archived=FALSE FOR UPDATE", id);
             var rs = ps.executeQuery()) {
            if (!rs.next()) throw new GymException("Gói tập không còn mở bán.");
            return read(rs);
        }
    }
    
    public void save(Plan p) throws SQLException {
        if (p.getId() == 0) {
            db.update("INSERT INTO plans(plan_name,months_count,price) VALUES(?,?,?)", p.getName(), p.getMonths(), p.getPrice());
        } else {
            db.update("UPDATE plans SET plan_name=?,months_count=?,price=? WHERE id=? AND archived=FALSE",
                    p.getName(), p.getMonths(), p.getPrice(), p.getId());
        }
    }

    public void archive(int id) throws SQLException {
        db.update("UPDATE plans SET archived=TRUE WHERE id=? AND archived=FALSE", id);
    }
}
