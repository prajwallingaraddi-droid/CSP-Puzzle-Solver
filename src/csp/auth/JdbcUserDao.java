package csp.auth;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

/** MySQL implementation of {@link UserDao}. Uses PreparedStatement, so SQL injection is not possible. */
public final class JdbcUserDao implements UserDao {

    private final Database db;

    public JdbcUserDao(Database db) {
        this.db = db;
    }

    @Override
    public boolean insert(String username, String email, String passwordHash) throws SQLException {
        String sql = "INSERT INTO users (username, email, password_hash) VALUES (?, ?, ?)";
        try (Connection c = db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, email);
            ps.setString(3, passwordHash);
            ps.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException duplicate) {
            return false;
        }
    }

    @Override
    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, email, password_hash FROM users WHERE username = ?";
        try (Connection c = db.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new User(rs.getInt("id"), rs.getString("username"),
                        rs.getString("email"), rs.getString("password_hash"));
            }
        }
    }
}
