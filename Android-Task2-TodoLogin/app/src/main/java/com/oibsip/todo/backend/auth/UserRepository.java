package com.oibsip.todo.backend.auth;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.oibsip.todo.backend.shared.AppDatabase;
import java.util.Locale;

public final class UserRepository {
    private final AppDatabase database;

    public UserRepository(Context context) {
        database = AppDatabase.get(context);
    }

    /** Returns the new user, or null if the email is already registered. */
    public User register(String name, String email, String password) {
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("email", normalise(email));
        values.put("password_hash", PasswordHasher.hash(password));
        long id = database.getWritableDatabase()
                .insertWithOnConflict("users", null, values, SQLiteDatabase.CONFLICT_IGNORE);
        return id == -1 ? null : new User(id, name);
    }

    /** Returns null if the email or the password is wrong. */
    public User login(String email, String password) {
        String sql = "SELECT id, name, password_hash FROM users WHERE email = ?";
        try (Cursor row = database.getReadableDatabase().rawQuery(sql, new String[] {normalise(email)})) {
            if (!row.moveToFirst() || !PasswordHasher.matches(password, row.getString(2))) return null;
            return new User(row.getLong(0), row.getString(1));
        }
    }

    public User find(long id) {
        String sql = "SELECT id, name FROM users WHERE id = ?";
        try (Cursor row = database.getReadableDatabase().rawQuery(sql, new String[] {String.valueOf(id)})) {
            return row.moveToFirst() ? new User(row.getLong(0), row.getString(1)) : null;
        }
    }

    private static String normalise(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
