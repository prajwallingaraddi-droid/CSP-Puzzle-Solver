package csp.auth;

import java.sql.SQLException;

/** Signup and login rules. Independent of Swing, so it can be tested without a database. */
public final class AuthService {

    /** Outcome of a signup or login attempt. */
    public record Result(boolean ok, String message) { }

    private final UserDao dao;

    public AuthService(UserDao dao) {
        this.dao = dao;
    }

    public Result signup(String username, String email, String password, String confirm) {
        username = username.trim();
        email = email.trim();
        if (!username.matches("[A-Za-z0-9_]{3,30}")) {
            return new Result(false, "Username must be 3-30 letters, digits or underscores.");
        }
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            return new Result(false, "Enter a valid email address.");
        }
        if (password.length() < 6) {
            return new Result(false, "Password must be at least 6 characters.");
        }
        if (!password.equals(confirm)) {
            return new Result(false, "Passwords do not match.");
        }
        try {
            if (!dao.insert(username, email, PasswordHasher.hash(password))) {
                return new Result(false, "That username or email is already registered.");
            }
            return new Result(true, "Account created. You can log in now.");
        } catch (SQLException e) {
            return new Result(false, "Database error: " + e.getMessage());
        }
    }

    public Result login(String username, String password) {
        username = username.trim();
        if (username.isEmpty() || password.isEmpty()) {
            return new Result(false, "Enter username and password.");
        }
        try {
            User u = dao.findByUsername(username);
            if (u == null || !PasswordHasher.verify(password, u.passwordHash())) {
                return new Result(false, "Wrong username or password.");
            }
            return new Result(true, u.username());
        } catch (SQLException e) {
            return new Result(false, "Database error: " + e.getMessage());
        }
    }
}
