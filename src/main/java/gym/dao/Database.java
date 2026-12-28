package gym.dao;

import gym.model.GymException;
import java.sql.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class Database implements AutoCloseable {
    private final Connection connection;

    public Database(String url, String user, String password) throws SQLException, IOException {
        connection = DriverManager.getConnection(url, user, password);
        try (var input = Database.class.getResourceAsStream("/schema.sql");
             Statement statement = connection.createStatement()) {
            String schema = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            for (String sql : schema.split(";")) {
                if (!sql.isBlank()) statement.execute(sql);
            }
        }
    }

    public static Database open(boolean mysql) throws Exception {
        if (!mysql) return new Database("jdbc:h2:file:./data/student;MODE=MySQL;DATABASE_TO_LOWER=TRUE", "sa", "");
        var env = System.getenv();
        return new Database(env.getOrDefault("GYM_DB_URL", "jdbc:mysql://localhost:3306/gym_student"),
                env.getOrDefault("GYM_DB_USER", "gym_student"), env.getOrDefault("GYM_DB_PASSWORD", ""));
    }

    // Gán các dấu ? từ trái sang phải. DAO luôn đóng câu lệnh sau khi dùng.
    PreparedStatement prepare(String sql, Object... values) throws SQLException {
        PreparedStatement ps = connection.prepareStatement(sql);
        for (int i = 0; i < values.length; i++) ps.setObject(i + 1, values[i]);
        return ps;
    }

    PreparedStatement prepareInsert(String sql) throws SQLException {
        return connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
    }

    void update(String sql, Object... values) throws SQLException {
        try (PreparedStatement ps = prepare(sql, values)) {
            if (ps.executeUpdate() == 0) throw new GymException("Dữ liệu đã thay đổi. Hãy mở lại trang.");
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new GymException("Trùng số điện thoại, tên gói, mã chuyển khoản hoặc lượt vào. Kiểm tra cả dữ liệu đã lưu trữ.");
        }
    }

    public interface Action { void run() throws SQLException; }

    public void transaction(Action changes) throws SQLException {
        connection.setAutoCommit(false);
        try {
            changes.run();
            connection.commit();
        } catch (SQLException | RuntimeException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    @Override
    public void close() throws SQLException { connection.close(); }
}
