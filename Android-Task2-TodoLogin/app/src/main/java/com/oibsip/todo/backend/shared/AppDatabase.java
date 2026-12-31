package com.oibsip.todo.backend.shared;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** One shared connection for the whole app. */
public final class AppDatabase extends SQLiteOpenHelper {
    private static final int VERSION = 1;
    private static AppDatabase instance;

    private AppDatabase(Context context) {
        super(context, "todo.db", null, VERSION);
    }

    public static synchronized AppDatabase get(Context context) {
        if (instance == null) instance = new AppDatabase(context.getApplicationContext());
        return instance;
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, "
                + "email TEXT NOT NULL UNIQUE, "
                + "password_hash TEXT NOT NULL)");
        db.execSQL("CREATE TABLE tasks ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE, "
                + "name TEXT NOT NULL, "
                + "notes TEXT NOT NULL, "
                + "done INTEGER NOT NULL DEFAULT 0)");
        db.execSQL("CREATE INDEX tasks_by_user ON tasks (user_id)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Add migration steps here when VERSION goes up.
    }
}
