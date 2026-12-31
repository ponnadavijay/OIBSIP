package com.oibsip.todo.frontend.tasks;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.oibsip.todo.R;
import com.oibsip.todo.backend.auth.Session;
import com.oibsip.todo.backend.auth.User;
import com.oibsip.todo.backend.tasks.Task;
import com.oibsip.todo.backend.tasks.TaskRepository;
import com.oibsip.todo.frontend.auth.LoginActivity;
import com.oibsip.todo.frontend.profile.ProfileActivity;
import com.oibsip.todo.frontend.shared.Forms;
import java.util.List;

public class TaskListActivity extends Activity implements TaskAdapter.Listener {
    private TaskRepository tasks;
    private TaskAdapter adapter;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        User user = new Session(this).user();
        if (user == null) {
            openLogin();
            return;
        }
        setContentView(R.layout.activity_task_list);
        tasks = new TaskRepository(this, user.id);
        adapter = new TaskAdapter(this, this);

        ListView list = findViewById(R.id.tasks);
        list.setAdapter(adapter);
        list.setEmptyView(findViewById(R.id.empty));
        findViewById(R.id.add_task).setOnClickListener(view -> showAddDialog());
        findViewById(R.id.profile).setOnClickListener(view -> startActivity(new Intent(this, ProfileActivity.class)));
        refresh();
    }

    /** Shows a new name straight after it is changed on the profile screen. */
    @Override
    protected void onStart() {
        super.onStart();
        User user = new Session(this).user();
        if (user != null) ((TextView) findViewById(R.id.title)).setText(getString(R.string.tasks_title, user.name));
    }

    @Override
    public void onDoneChanged(Task task, boolean done) {
        tasks.setDone(task.id, done);
        refresh();
    }

    @Override
    public void onDelete(Task task) {
        new AlertDialog.Builder(this)
                .setMessage(getString(R.string.delete_question, task.name))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    tasks.delete(task.id);
                    refresh();
                })
                .show();
    }

    private void showAddDialog() {
        View form = getLayoutInflater().inflate(R.layout.dialog_task, null);
        EditText name = form.findViewById(R.id.task_name);
        EditText notes = form.findViewById(R.id.task_notes);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.add_task)
                .setView(form)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.add_task, null)
                .show();
        // Set here so that an empty name keeps the dialog open.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            if (!Forms.require(!Forms.text(name).isEmpty(), name, R.string.error_task_name)) return;
            tasks.add(Forms.text(name), Forms.text(notes));
            dialog.dismiss();
            refresh();
        });
    }

    private void refresh() {
        List<Task> all = tasks.findAll();
        adapter.clear();
        adapter.addAll(all);

        int done = 0;
        for (Task task : all) if (task.done) done++;
        int visibility = all.isEmpty() ? View.GONE : View.VISIBLE;
        TextView text = findViewById(R.id.progress_text);
        text.setText(getString(R.string.progress, done, all.size()));
        text.setVisibility(visibility);
        ProgressBar bar = findViewById(R.id.progress);
        bar.setMax(Math.max(1, all.size()));
        bar.setProgress(done);
        bar.setVisibility(visibility);
    }

    private void openLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
