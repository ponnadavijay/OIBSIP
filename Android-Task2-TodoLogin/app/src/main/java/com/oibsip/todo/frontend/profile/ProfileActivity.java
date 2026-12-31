package com.oibsip.todo.frontend.profile;

import static com.oibsip.todo.frontend.shared.Forms.require;
import static com.oibsip.todo.frontend.shared.Forms.text;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import com.oibsip.todo.R;
import com.oibsip.todo.backend.auth.Session;
import com.oibsip.todo.backend.auth.User;
import com.oibsip.todo.backend.auth.UserRepository;
import com.oibsip.todo.backend.shared.Background;
import com.oibsip.todo.frontend.auth.LoginActivity;
import com.oibsip.todo.frontend.shared.Forms;

public class ProfileActivity extends Activity {
    private UserRepository users;
    private User user;
    private EditText currentView;
    private EditText newView;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        user = new Session(this).user();
        if (user == null) {
            openLogin();
            return;
        }
        setContentView(R.layout.activity_profile);
        users = new UserRepository(this);
        EditText name = findViewById(R.id.name);
        name.setText(user.name);
        ((TextView) findViewById(R.id.email)).setText(user.email);
        currentView = findViewById(R.id.current_password);
        newView = findViewById(R.id.new_password);

        findViewById(R.id.save_name).setOnClickListener(view -> {
            if (!require(!text(name).isEmpty(), name, R.string.error_name)) return;
            users.rename(user.id, text(name));
            Toast.makeText(this, R.string.name_saved, Toast.LENGTH_SHORT).show();
        });
        findViewById(R.id.change_password).setOnClickListener(view -> changePassword());
        findViewById(R.id.log_out).setOnClickListener(view -> {
            new Session(this).end();
            openLogin();
        });
    }

    private void changePassword() {
        String current = currentView.getText().toString();
        String replacement = newView.getText().toString();
        if (!require(!current.isEmpty(), currentView, R.string.error_password_empty)) return;
        if (!require(Forms.isStrongPassword(replacement), newView, R.string.error_password)) return;
        Background.run(() -> users.changePassword(user, current, replacement), this::onPasswordChecked);
    }

    private void onPasswordChecked(boolean changed) {
        if (isDestroyed() || !require(changed, currentView, R.string.error_password_current)) return;
        currentView.setText("");
        newView.setText("");
        Toast.makeText(this, R.string.password_changed, Toast.LENGTH_SHORT).show();
    }

    /** Clears the task list underneath, so Back leaves the app. */
    private void openLogin() {
        startActivity(new Intent(this, LoginActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
    }
}
