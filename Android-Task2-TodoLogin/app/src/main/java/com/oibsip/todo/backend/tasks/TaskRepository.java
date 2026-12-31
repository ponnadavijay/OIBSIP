package com.oibsip.todo.backend.tasks;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import com.oibsip.todo.backend.shared.AppDatabase;
import java.util.ArrayList;
import java.util.List;

/** Tasks of one user. Every query includes the user id, so accounts stay separate. */
public final class TaskRepository {
    private static final String OWN_TASK = "id = ? AND user_id = ?";

    private final AppDatabase database;
    private final long userId;

    public TaskRepository(Context context, long userId) {
        database = AppDatabase.get(context);
        this.userId = userId;
    }

    /** Open tasks first, newest at the top. */
    public List<Task> findAll() {
        String sql = "SELECT id, name, notes, done FROM tasks WHERE user_id = ? ORDER BY done, id DESC";
        List<Task> tasks = new ArrayList<>();
        try (Cursor row = database.getReadableDatabase().rawQuery(sql, new String[] {String.valueOf(userId)})) {
            while (row.moveToNext()) {
                tasks.add(new Task(row.getLong(0), row.getString(1), row.getString(2), row.getInt(3) == 1));
            }
        }
        return tasks;
    }

    public void add(String name, String notes) {
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("name", name);
        values.put("notes", notes);
        database.getWritableDatabase().insertOrThrow("tasks", null, values);
    }

    public void setDone(long id, boolean done) {
        ContentValues values = new ContentValues();
        values.put("done", done ? 1 : 0);
        database.getWritableDatabase().update("tasks", values, OWN_TASK, own(id));
    }

    public void delete(long id) {
        database.getWritableDatabase().delete("tasks", OWN_TASK, own(id));
    }

    private String[] own(long id) {
        return new String[] {String.valueOf(id), String.valueOf(userId)};
    }
}
