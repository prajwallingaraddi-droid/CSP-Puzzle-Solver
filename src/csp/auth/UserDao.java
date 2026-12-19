package csp.auth;

import java.sql.SQLException;

/** Storage operations for users. The real implementation talks to MySQL via JDBC. */
public interface UserDao {
    /** Inserts a user. Returns false if the username or email is already taken. */
    boolean insert(String username, String email, String passwordHash) throws SQLException;

    /** Returns the user with this username, or null. */
    User findByUsername(String username) throws SQLException;
}
