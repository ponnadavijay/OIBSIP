package com.oibsip.todo.frontend.auth;

import static com.oibsip.todo.frontend.shared.Forms.require;
import static com.oibsip.todo.frontend.shared.Forms.text;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import com.oibsip.todo.R;
import com.oibsip.todo.backend.auth.Session;
import com.oibsip.todo.backend.auth.User;
import com.oibsip.todo.backend.auth.UserRepository;
import com.oibsip.todo.backend.shared.Background;
import com.oibsip.todo.frontend.shared.Forms;
import com.oibsip.todo.frontend.tasks.TaskListActivity;

public class SignUpActivity extends Activity {
    private EditText nameView;
    private EditText emailView;
    private EditText passwordView;
    private Button registerButton;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_sign_up);
        nameView = findViewById(R.id.name);
        emailView = findViewById(R.id.email);
        passwordView = findViewById(R.id.password);
        registerButton = findViewById(R.id.register);
        registerButton.setOnClickListener(view -> register());
        findViewById(R.id.go_login).setOnClickListener(view -> finish());
    }

    private void register() {
        String name = text(nameView);
        String email = text(emailView);
        String password = passwordView.getText().toString();
        if (!require(!name.isEmpty(), nameView, R.string.error_name)) return;
        if (!require(Forms.isEmail(email), emailView, R.string.error_email)) return;
        if (!require(Forms.isStrongPassword(password), passwordView, R.string.error_password)) return;

        registerButton.setEnabled(false);
        UserRepository users = new UserRepository(this);
        Background.run(() -> users.register(name, email, password), this::onRegistered);
    }

    private void onRegistered(User user) {
        if (isDestroyed()) return;
        registerButton.setEnabled(true);
        if (!require(user != null, emailView, R.string.error_exists)) return;
        new Session(this).start(user);
        // Clears the login screen underneath, so Back leaves the app.
        startActivity(new Intent(this, TaskListActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
    }
}
