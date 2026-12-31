package com.oibsip.todo.backend.auth;

import android.content.Context;
import android.content.SharedPreferences;

/** Remembers who is logged in. Only the user id is stored. */
public final class Session {
    private static final String USER_ID = "user_id";

    private final SharedPreferences preferences;
    private final UserRepository users;

    public Session(Context context) {
        preferences = context.getSharedPreferences("session", Context.MODE_PRIVATE);
        users = new UserRepository(context);
    }

    public void start(User user) {
        preferences.edit().putLong(USER_ID, user.id).apply();
    }

    /** Returns null when nobody is logged in. */
    public User user() {
        long id = preferences.getLong(USER_ID, -1);
        return id == -1 ? null : users.find(id);
    }

    public void end() {
        preferences.edit().clear().apply();
    }
}
