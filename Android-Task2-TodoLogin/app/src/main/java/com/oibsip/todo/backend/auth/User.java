package com.oibsip.todo.backend.auth;

public final class User {
    public final long id;
    public final String name;
    public final String email;

    User(long id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }
}
