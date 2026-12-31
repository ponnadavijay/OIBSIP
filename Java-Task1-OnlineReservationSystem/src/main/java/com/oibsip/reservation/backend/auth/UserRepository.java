package com.oibsip.reservation.backend.auth;

import com.oibsip.reservation.backend.shared.Database;
import java.util.Optional;

public class UserRepository {
    record User(Account account, String passwordHash) {}

    private final Database database;

    public UserRepository(Database database) {
        this.database = database;
    }

    Optional<User> find(String username) {
        return database.query("SELECT * FROM users WHERE username = ?",
                row -> new User(new Account(row.getString("username"), row.getString("full_name"),
                        row.getString("role").equals("ADMIN")), row.getString("password_hash")),
                username).stream().findFirst();
    }

    boolean hasRole(String role) {
        return !database.query("SELECT 1 FROM users WHERE role = ? LIMIT 1", row -> true, role).isEmpty();
    }

    /** Leaves an existing user with this name as it is. */
    void insert(String username, String passwordHash, String role) {
        database.update("INSERT OR IGNORE INTO users (username, password_hash, role) VALUES (?, ?, ?)",
                username, passwordHash, role);
    }

    void setFullName(String username, String fullName) {
        database.update("UPDATE users SET full_name = ? WHERE username = ?", fullName, username);
    }

    void setPasswordHash(String username, String passwordHash) {
        database.update("UPDATE users SET password_hash = ? WHERE username = ?", passwordHash, username);
    }
}
