package gym.dao;

import gym.model.*;
import java.sql.*;
import java.time.*;
import java.util.*;

public class ActivityDao {
    private final Database db;
    public ActivityDao(Database db) { this.db = db; }

    public void addInvoice(Member m, Plan p, LocalDate start, String method, String ref, LocalDateTime time)
            throws SQLException {
        db.update("""
                INSERT INTO invoices(member_id,plan_id,member_name,plan_name,start_date,end_date,
                                     amount,method,transfer_ref,paid_at) VALUES(?,?,?,?,?,?,?,?,?,?)
                """, m.getId(), p.getId(), m.getName(), p.getName(), start, p.endDate(start),
                p.getPrice(), method, ref, time);
    }

    public List<Invoice> invoices(int memberId) throws SQLException {
        List<Invoice> result = new ArrayList<>();
        try (var ps = db.prepare("SELECT * FROM invoices WHERE (?=0 OR member_id=?) ORDER BY paid_at DESC,id DESC", memberId, memberId); var rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new Invoice(rs.getInt("id"), rs.getInt("member_id"), rs.getString("member_name"),
                        rs.getString("plan_name"), rs.getObject("start_date", LocalDate.class),
                        rs.getObject("end_date", LocalDate.class), rs.getLong("amount"), rs.getString("method"),
                        rs.getString("transfer_ref"), rs.getObject("paid_at", LocalDateTime.class)));
            }
        }
        return result;
    }

    public List<Visit> visits(int memberId) throws SQLException {
        List<Visit> result = new ArrayList<>();
        try (var ps = db.prepare("""
                SELECT v.*,m.full_name FROM visits v JOIN members m ON m.id=v.member_id
                WHERE (?=0 OR v.member_id=?) ORDER BY v.entered DESC,v.id DESC
                """, memberId, memberId); var rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new Visit(rs.getInt("id"), rs.getInt("member_id"), rs.getString("full_name"),
                        rs.getObject("entered", LocalDateTime.class), rs.getObject("exited", LocalDateTime.class)));
            }
        }
        return result;
    }

    public void requireOutside(int id) throws SQLException {
        try (var ps = db.prepare("SELECT id FROM visits WHERE active_member=?", id); var rs = ps.executeQuery()) {
            if (rs.next()) throw new GymException("Hội viên đang ở trong phòng. Hãy ghi nhận giờ ra trước.");
        }
    }

    // UNIQUE cho phép nhiều NULL nhưng chỉ một lượt đang mở trên mỗi hội viên.
    public void enter(int id, LocalDateTime time) throws SQLException {
        db.update("INSERT INTO visits(member_id,entered,active_member) VALUES(?,?,?)", id, time, id);
    }

    public void leave(int visitId) throws SQLException {
        db.update("UPDATE visits SET exited=?,active_member=NULL WHERE id=? AND exited IS NULL",
                LocalDateTime.now(), visitId);
    }
}
