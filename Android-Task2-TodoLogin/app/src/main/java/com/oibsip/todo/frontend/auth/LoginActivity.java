package com.oibsip.todo.frontend.auth;

import static com.oibsip.todo.frontend.shared.Forms.require;
import static com.oibsip.todo.frontend.shared.Forms.text;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.oibsip.todo.R;
import com.oibsip.todo.backend.auth.Session;
import com.oibsip.todo.backend.auth.User;
import com.oibsip.todo.backend.auth.UserRepository;
import com.oibsip.todo.backend.shared.Background;
import com.oibsip.todo.frontend.shared.Forms;
import com.oibsip.todo.frontend.tasks.TaskListActivity;

public class LoginActivity extends Activity {
    private EditText emailView;
    private EditText passwordView;
    private Button loginButton;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (new Session(this).user() != null) {
            openTasks();
            return;
        }
        setContentView(R.layout.activity_login);
        emailView = findViewById(R.id.email);
        passwordView = findViewById(R.id.password);
        loginButton = findViewById(R.id.log_in);
        loginButton.setOnClickListener(view -> login());
        findViewById(R.id.go_sign_up).setOnClickListener(view ->
                startActivity(new Intent(this, SignUpActivity.class)));
    }

    private void login() {
        String email = text(emailView);
        String password = passwordView.getText().toString();
        if (!require(Forms.isEmail(email), emailView, R.string.error_email)) return;
        if (!require(!password.isEmpty(), passwordView, R.string.error_password_empty)) return;

        loginButton.setEnabled(false);
        UserRepository users = new UserRepository(this);
        Background.run(() -> users.login(email, password), this::onLoggedIn);
    }

    private void onLoggedIn(User user) {
        if (isDestroyed()) return;
        loginButton.setEnabled(true);
        if (user == null) {
            passwordView.setText("");
            Toast.makeText(this, R.string.error_login, Toast.LENGTH_LONG).show();
            return;
        }
        new Session(this).start(user);
        openTasks();
    }

    private void openTasks() {
        startActivity(new Intent(this, TaskListActivity.class));
        finish();
    }
}
