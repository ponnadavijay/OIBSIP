package com.oibsip.reservation;

import com.oibsip.reservation.backend.auth.AuthService;
import com.oibsip.reservation.backend.auth.UserRepository;
import com.oibsip.reservation.backend.booking.BookingRepository;
import com.oibsip.reservation.backend.booking.BookingService;
import com.oibsip.reservation.backend.shared.Database;
import com.oibsip.reservation.backend.trains.TrainRepository;
import com.oibsip.reservation.frontend.MainWindow;
import com.oibsip.reservation.frontend.styles.Theme;
import java.time.Clock;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public final class Main {
    private Main() {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.install();
            try {
                createWindow(new Database("jdbc:sqlite:reservations.db")).setVisible(true);
            } catch (RuntimeException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "The database could not be opened.\n" + e.getMessage(),
                        "Cannot start", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    static MainWindow createWindow(Database database) {
        AuthService auth = new AuthService(new UserRepository(database));
        auth.createDemoUserIfEmpty();
        TrainRepository trains = new TrainRepository(database);
        BookingService bookings =
                new BookingService(new BookingRepository(database), trains, Clock.systemDefaultZone());
        return new MainWindow(auth, trains, bookings);
    }
}
