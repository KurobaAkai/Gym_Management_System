package gym.dao;

import gym.model.*;
import gym.util.Passwords;
import java.sql.SQLException;

public class AccountDao {
    private final Database db;
    public AccountDao(Database db) { this.db = db; }

    public boolean empty() throws SQLException {
        try (var ps = db.prepare("SELECT username FROM accounts"); var rs = ps.executeQuery()) {
            return !rs.next();
        }
    }

    public void create(String username, String password, String name, String role) throws SQLException {
        db.update("INSERT INTO accounts VALUES (?, ?, ?, ?)", username, Passwords.hash(password), name, role);
    }

    public String username(Person person) throws SQLException {
        String column = person instanceof Trainer ? "trainer_id" : "member_id";
        try (var ps = db.prepare("SELECT username FROM account_links WHERE " + column + "=?", person.getId());
             var rs = ps.executeQuery()) {
            return rs.next() ? rs.getString(1) : null;
        }
    }

    public void link(Person person, String user, String password) throws SQLException {
        if (username(person) != null) throw new GymException("Hồ sơ đã được cấp tài khoản.");
        if (!user.matches("[A-Za-z0-9_.-]{3,40}") || password.isBlank() || password.length() < 8)
            throw new GymException("Tên đăng nhập gồm 3–40 chữ không dấu, số hoặc . _ - và mật khẩu từ 8 ký tự.");
        try (var ps = db.prepare("SELECT username FROM accounts WHERE username=?", user); var rs = ps.executeQuery()) {
            if (rs.next()) throw new GymException("Tên đăng nhập đã được sử dụng.");
        }
        boolean trainer = person instanceof Trainer;
        create(user, password, person.getName(), trainer ? "TRAINER" : "CUSTOMER");
        db.update("INSERT INTO account_links(username,member_id,trainer_id) VALUES(?,?,?)",
                user, trainer ? null : person.getId(), trainer ? person.getId() : null);
    }

    public Account login(String username, String password) throws SQLException {
        try (var ps = db.prepare("""
                SELECT a.*, m.id AS mid, m.full_name AS member_name, t.id AS tid, t.full_name AS trainer_name
                FROM accounts a LEFT JOIN account_links l ON a.username=l.username
                LEFT JOIN members m ON l.member_id=m.id AND m.archived=FALSE
                LEFT JOIN trainers t ON l.trainer_id=t.id AND t.archived=FALSE AND t.working=TRUE
                WHERE a.username=?
                """, username.strip()); var rs = ps.executeQuery()) {
            if (rs.next() && Passwords.matches(password, rs.getString("password_hash"))) {
                String role = rs.getString("user_role");
                if (role.equals("CUSTOMER") && rs.getInt("mid") > 0)
                    return new Account(rs.getString("member_name"), role, rs.getInt("mid"));
                if (role.equals("TRAINER") && rs.getInt("tid") > 0)
                    return new Account(rs.getString("trainer_name"), role, rs.getInt("tid"));
                if (role.equals("ADMIN") || role.equals("STAFF"))
                    return new Account(rs.getString("full_name"), role, 0);
                throw new GymException("Hồ sơ đã lưu trữ hoặc đang tạm nghỉ.");
            }
            throw new GymException("Tên đăng nhập hoặc mật khẩu chưa đúng.");
        }
    }
}
