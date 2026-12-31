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
        return id == -1 ? null : new User(id, name, normalise(email));
    }

    /** Returns null if the email or the password is wrong. */
    public User login(String email, String password) {
        String sql = "SELECT id, name, email, password_hash FROM users WHERE email = ?";
        try (Cursor row = database.getReadableDatabase().rawQuery(sql, new String[] {normalise(email)})) {
            if (!row.moveToFirst() || !PasswordHasher.matches(password, row.getString(3))) return null;
            return new User(row.getLong(0), row.getString(1), row.getString(2));
        }
    }

    public User find(long id) {
        String sql = "SELECT id, name, email FROM users WHERE id = ?";
        try (Cursor row = database.getReadableDatabase().rawQuery(sql, new String[] {String.valueOf(id)})) {
            return row.moveToFirst() ? new User(row.getLong(0), row.getString(1), row.getString(2)) : null;
        }
    }

    public void rename(long id, String name) {
        ContentValues values = new ContentValues();
        values.put("name", name);
        update(id, values);
    }

    /** Returns false, and changes nothing, if the current password is wrong. */
    public boolean changePassword(User user, String current, String replacement) {
        if (login(user.email, current) == null) return false;
        ContentValues values = new ContentValues();
        values.put("password_hash", PasswordHasher.hash(replacement));
        update(user.id, values);
        return true;
    }

    private void update(long id, ContentValues values) {
        database.getWritableDatabase().update("users", values, "id = ?", new String[] {String.valueOf(id)});
    }

    private static String normalise(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
