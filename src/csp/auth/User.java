package csp.auth;

/** A registered user as stored in the database. */
public record User(int id, String username, String email, String passwordHash) { }
