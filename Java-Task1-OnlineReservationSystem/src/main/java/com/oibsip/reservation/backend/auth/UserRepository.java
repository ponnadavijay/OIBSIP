package com.oibsip.reservation.backend.auth;

import com.oibsip.reservation.backend.shared.Database;
import java.util.Optional;

public class UserRepository {
    record User(String username, String passwordHash) {}

    private final Database database;

    public UserRepository(Database database) {
        this.database = database;
    }

    Optional<User> find(String username) {
        return database.query("SELECT username, password_hash FROM users WHERE username = ?",
                row -> new User(row.getString(1), row.getString(2)), username).stream().findFirst();
    }

    boolean isEmpty() {
        return database.query("SELECT 1 FROM users LIMIT 1", row -> true).isEmpty();
    }

    void insert(String username, String passwordHash) {
        database.update("INSERT INTO users (username, password_hash) VALUES (?, ?)", username, passwordHash);
    }
}
