package com.oibsip.reservation.backend.auth;

import com.oibsip.reservation.backend.shared.ValidationException;

public class AuthService {
    private static final int MIN_PASSWORD = 8;

    private final UserRepository users;

    public AuthService(UserRepository users) {
        this.users = users;
    }

    /** Adds a passenger and an admin to a new database, so the application can be tried at once. */
    public void createSampleAccounts() {
        if (!users.hasRole("USER")) users.insert("demo", PasswordHasher.hash("demo1234".toCharArray()), "USER");
        if (!users.hasRole("ADMIN")) users.insert("admin", PasswordHasher.hash("admin1234".toCharArray()), "ADMIN");
    }

    /** Fails without saying which of the two fields was wrong. */
    public Account login(String username, char[] password) {
        if (username.isBlank() || password.length == 0) {
            throw new ValidationException("Enter your username and password.");
        }
        return users.find(username.strip())
                .filter(user -> PasswordHasher.matches(password, user.passwordHash()))
                .map(UserRepository.User::account)
                .orElseThrow(() -> new ValidationException("Access denied. Username or password is incorrect."));
    }

    public Account rename(String username, String fullName) {
        if (fullName.isBlank()) throw new ValidationException("Enter your name.");
        users.setFullName(username, fullName.strip());
        return users.find(username).orElseThrow().account();
    }

    public void changePassword(String username, char[] current, char[] next) {
        UserRepository.User user = users.find(username).orElseThrow();
        if (current.length == 0 || !PasswordHasher.matches(current, user.passwordHash())) {
            throw new ValidationException("Your current password is incorrect.");
        }
        if (next.length < MIN_PASSWORD) {
            throw new ValidationException("The new password needs at least " + MIN_PASSWORD + " characters.");
        }
        users.setPasswordHash(username, PasswordHasher.hash(next));
    }
}
