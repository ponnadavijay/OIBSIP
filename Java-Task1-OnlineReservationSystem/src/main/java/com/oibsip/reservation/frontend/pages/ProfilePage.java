package com.oibsip.reservation.frontend.pages;

import com.oibsip.reservation.backend.auth.Account;
import com.oibsip.reservation.backend.auth.AuthService;
import com.oibsip.reservation.frontend.shared.Form;
import com.oibsip.reservation.frontend.shared.Page;
import com.oibsip.reservation.frontend.styles.Theme;
import java.awt.GridLayout;
import java.util.Arrays;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class ProfilePage extends Page {
    public ProfilePage(Account account, AuthService auth, Consumer<Account> onChange) {
        super("Profile");
        JTextField username = new JTextField(account.username());
        username.setEditable(false);
        JTextField name = new JTextField(account.fullName());
        JButton save = Theme.primary("Save profile");
        Form details = new Form("Your details");
        details.addField("Username", username);
        details.addField("Full name", name);
        details.finish(save);
        save.addActionListener(event -> details.attempt(() -> {
            onChange.accept(auth.rename(account.username(), name.getText()));
            JOptionPane.showMessageDialog(this, "Profile saved.");
        }));

        JPasswordField current = new JPasswordField();
        JPasswordField next = new JPasswordField();
        JButton change = Theme.primary("Change password");
        Form password = new Form("Change password");
        password.addField("Current password", current);
        password.addField("New password (8 or more characters)", next);
        password.finish(change);
        change.addActionListener(event -> password.attempt(() -> {
            char[] old = current.getPassword();
            char[] chosen = next.getPassword();
            try {
                auth.changePassword(account.username(), old, chosen);
            } finally {
                Arrays.fill(old, '\0');
                Arrays.fill(chosen, '\0');
            }
            current.setText("");
            next.setText("");
            JOptionPane.showMessageDialog(this, "Password changed.");
        }));

        JPanel forms = new JPanel(new GridLayout(1, 2, 18, 0));
        forms.setOpaque(false);
        forms.add(details);
        forms.add(password);
        addRow(forms, 0);
    }
}
