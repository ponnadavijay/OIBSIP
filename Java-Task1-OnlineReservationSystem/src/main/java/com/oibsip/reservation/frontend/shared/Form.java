package com.oibsip.reservation.frontend.shared;

import com.oibsip.reservation.frontend.styles.Theme;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** A card with a heading, labelled fields, one message line and a button. */
public class Form extends Card {
    private final ErrorLabel message = new ErrorLabel();
    private int row;

    public Form(String title) {
        super(new GridBagLayout());
        addRow(Theme.label(title, Theme.bold(20), Theme.INK), 14);
    }

    public void addField(String text, JComponent field) {
        addRow(labelled(text, field), 12);
    }

    /** A field with its label above it. */
    public static JPanel labelled(String text, JComponent field) {
        JLabel label = Theme.label(text, Theme.bold(14), Theme.INK);
        label.setLabelFor(field);
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        panel.add(label, BorderLayout.NORTH);
        panel.add(field);
        return panel;
    }

    public void finish(JButton button) {
        addRow(message, 8);
        addRow(button, 0);
    }

    public void attempt(Runnable action) {
        message.attempt(action);
    }

    public void addRow(JComponent component, int gapBelow) {
        add(component, new GridBagConstraints(0, row++, 1, 1, 1, 0, GridBagConstraints.LINE_START,
                GridBagConstraints.HORIZONTAL, new Insets(0, 0, gapBelow, 0), 0, 0));
    }
}
