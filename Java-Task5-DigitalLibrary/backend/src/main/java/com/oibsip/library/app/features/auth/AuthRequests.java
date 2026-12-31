package com.oibsip.library.app.features.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

final class AuthRequests {
    // bcrypt accepts at most 72 bytes, so only plain characters are allowed
    private static final String PASSWORD = "(?=.*\\d)[\\x20-\\x7E]{8,72}";
    private static final String PASSWORD_RULE = "Use 8 to 72 characters with at least one number";

    private AuthRequests() {}

    record Register(
            @NotBlank(message = "Enter your name") @Size(max = 80, message = "Name is too long") String name,
            @NotBlank(message = "Enter your email") @Email(message = "Enter a valid email") String email,
            @NotBlank(message = "Enter a password") @Pattern(regexp = PASSWORD, message = PASSWORD_RULE)
            String password) {}

    record Login(
            @NotBlank(message = "Enter your email") String email,
            @NotBlank(message = "Enter your password") @Size(max = 72, message = "Email or password is incorrect")
            String password) {}

    record Profile(
            @NotBlank(message = "Enter your name") @Size(max = 80, message = "Name is too long") String name) {}

    record ChangePassword(
            @NotBlank(message = "Enter your current password") @Size(max = 72, message = "Your current password is incorrect")
            String currentPassword,
            @NotBlank(message = "Enter a password") @Pattern(regexp = PASSWORD, message = PASSWORD_RULE)
            String password) {}
}
