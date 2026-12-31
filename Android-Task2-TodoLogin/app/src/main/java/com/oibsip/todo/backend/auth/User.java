package com.oibsip.todo.backend.auth;

public final class User {
    public final long id;
    public final String name;

    User(long id, String name) {
        this.id = id;
        this.name = name;
    }
}
