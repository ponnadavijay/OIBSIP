package com.oibsip.reservation.frontend.shared;

import com.oibsip.reservation.backend.shared.DatabaseException;
import com.oibsip.reservation.backend.shared.ValidationException;
import com.oibsip.reservation.frontend.styles.Theme;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** A titled form with labelled rows and one message line for errors. */
public class Form extends JPanel {
    private final JLabel message = new JLabel(" ");
    private JButton defaultButton;
    private int row;

    public Form(String title) {
        super(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));
        JLabel heading = new JLabel(title);
        heading.setFont(Theme.title());
        heading.setForeground(Theme.RAIL_BLUE);
        addWide(heading, 18);
        message.setForeground(Theme.ERROR);
    }

    public void addField(String text, JComponent field) {
        JLabel label = new JLabel(text);
        label.setLabelFor(field);
        GridBagConstraints c = at(0, 10);
        c.insets.right = 20;
        add(label, c);
        c = at(1, 10);
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        add(field, c);
        row++;
    }

    public void addWide(JComponent component, int gapBelow) {
        GridBagConstraints c = at(0, gapBelow);
        c.gridwidth = 2;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        add(component, c);
        row++;
    }

    /** Ends the form with the message line, the button, and space that pushes rows to the top. */
    public void finish(JButton button) {
        addWide(message, 8);
        defaultButton = button;
        if (button != null) {
            GridBagConstraints c = at(1, 0);
            add(button, c);
            row++;
        }
        GridBagConstraints filler = at(0, 0);
        filler.weighty = 1;
        add(new JLabel(), filler);
    }

    /** The button that Enter presses, drawn as the main action of the page. */
    public JButton defaultButton() {
        return defaultButton;
    }

    /** Runs an action and shows validation problems inside the form. */
    public void attempt(Runnable action) {
        showError(null);
        try {
            action.run();
        } catch (ValidationException e) {
            showError(e.getMessage());
        } catch (DatabaseException e) {
            e.printStackTrace();
            showError("The database could not complete this. Please try again.");
        }
    }

    public void showError(String text) {
        message.setText(text == null ? " " : text);
    }

    private GridBagConstraints at(int column, int gapBelow) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = column;
        c.gridy = row;
        c.anchor = GridBagConstraints.LINE_START;
        c.insets = new Insets(0, 0, gapBelow, 0);
        return c;
    }
}
