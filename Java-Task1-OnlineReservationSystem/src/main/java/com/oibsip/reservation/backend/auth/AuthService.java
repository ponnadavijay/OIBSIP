package com.oibsip.reservation.backend.auth;

import com.oibsip.reservation.backend.shared.ValidationException;

public class AuthService {
    public static final String DEMO_USER = "demo";
    public static final String DEMO_PASSWORD = "demo1234";

    private final UserRepository users;

    public AuthService(UserRepository users) {
        this.users = users;
    }

    public void createDemoUserIfEmpty() {
        if (users.isEmpty()) users.insert(DEMO_USER, PasswordHasher.hash(DEMO_PASSWORD.toCharArray()));
    }

    /** Returns the username as stored, or fails without saying which field was wrong. */
    public String login(String username, char[] password) {
        if (username.isBlank() || password.length == 0) {
            throw new ValidationException("Enter your username and password.");
        }
        return users.find(username.strip())
                .filter(user -> PasswordHasher.matches(password, user.passwordHash()))
                .map(UserRepository.User::username)
                .orElseThrow(() -> new ValidationException("Access denied. Username or password is incorrect."));
    }
}
