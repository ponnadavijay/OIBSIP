package com.oibsip.reservation.frontend.pages;

import com.oibsip.reservation.backend.auth.Account;
import com.oibsip.reservation.backend.auth.AuthService;
import com.oibsip.reservation.frontend.shared.Form;
import com.oibsip.reservation.frontend.shared.PhotoPanel;
import com.oibsip.reservation.frontend.styles.Theme;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.Arrays;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class LoginPage extends PhotoPanel {
    private final JTextField username = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final JButton login = new JButton("Log in");

    public LoginPage(AuthService auth, Consumer<Account> onLogin) {
        super(new GridBagLayout());
        JPanel welcome = new JPanel(new GridLayout(0, 1, 0, 4));
        welcome.setOpaque(false);
        welcome.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 80));
        welcome.add(Theme.label("Rail Reserve", Theme.bold(20), Theme.SUN));
        welcome.add(Theme.label("Your seat on", Theme.bold(46), Color.WHITE));
        welcome.add(Theme.label("the next train.", Theme.bold(46), Color.WHITE));
        welcome.add(Theme.label("Search trains, book tickets and manage your PNRs.", Theme.plain(17), Color.WHITE));
        add(welcome);

        Form form = new Form("Log in to book");
        form.addField("Username", username);
        form.addField("Password", password);
        form.finish(login);
        form.setBorder(BorderFactory.createEmptyBorder(28, 32, 32, 32));
        form.setPreferredSize(new Dimension(370, form.getPreferredSize().height));
        add(form, new GridBagConstraints());

        login.addActionListener(event -> form.attempt(() -> {
            char[] typed = password.getPassword();
            try {
                Account account = auth.login(username.getText(), typed);
                username.setText("");
                onLogin.accept(account);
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
