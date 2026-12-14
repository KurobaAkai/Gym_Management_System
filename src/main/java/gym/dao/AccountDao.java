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

    public Account login(String username, String password) throws SQLException {
        try (var ps = db.prepare("SELECT * FROM accounts WHERE username=?", username.strip());
             var rs = ps.executeQuery()) {
            if (rs.next() && Passwords.matches(password, rs.getString("password_hash"))) {
                return new Account(rs.getString("full_name"), rs.getString("user_role"));
            }
            throw new GymException("Tên đăng nhập hoặc mật khẩu chưa đúng.");
        }
    }
}
