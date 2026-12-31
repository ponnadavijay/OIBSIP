package com.oibsip.reservation.frontend.pages;

import com.oibsip.reservation.backend.auth.AuthService;
import com.oibsip.reservation.frontend.shared.Form;
import java.awt.GridBagLayout;
import java.util.Arrays;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class LoginPage extends JPanel {
    private final JTextField username = new JTextField(18);
    private final JPasswordField password = new JPasswordField(18);
    private final JButton login = new JButton("Log in");

    public LoginPage(AuthService auth, Consumer<String> onLogin) {
        super(new GridBagLayout());
        Form form = new Form("Rail reservations");
        form.addField("Username", username);
        form.addField("Password", password);
        form.finish(login);
        add(form);

        login.addActionListener(event -> form.attempt(() -> {
            char[] typed = password.getPassword();
            try {
                String user = auth.login(username.getText(), typed);
                username.setText("");
                onLogin.accept(user);
            } finally {
                Arrays.fill(typed, '\0');
                password.setText("");
            }
        }));
    }

    public JButton defaultButton() {
        return login;
    }
}
