package com.oibsip.reservation.frontend.shared;

import com.oibsip.reservation.backend.shared.DatabaseException;
import com.oibsip.reservation.backend.shared.ValidationException;
import com.oibsip.reservation.frontend.styles.Theme;
import javax.swing.JLabel;

/** One line for problems. Keeps its height when empty, so the page does not jump. */
public class ErrorLabel extends JLabel {
    public ErrorLabel() {
        super(" ");
        setForeground(Theme.ERROR);
    }

    /** Runs an action and shows any validation problem here. */
    public void attempt(Runnable action) {
        setText(" ");
        try {
            action.run();
        } catch (ValidationException e) {
            setText(e.getMessage());
        } catch (DatabaseException e) {
            e.printStackTrace();
            setText("The database could not complete this. Please try again.");
        }
    }
}
