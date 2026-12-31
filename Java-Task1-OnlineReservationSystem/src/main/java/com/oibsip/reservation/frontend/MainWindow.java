package com.oibsip.reservation.frontend;

import com.oibsip.reservation.backend.auth.AuthService;
import com.oibsip.reservation.backend.booking.BookingService;
import com.oibsip.reservation.backend.trains.TrainRepository;
import com.oibsip.reservation.frontend.pages.CancellationPage;
import com.oibsip.reservation.frontend.pages.LoginPage;
import com.oibsip.reservation.frontend.pages.ReservationPage;
import com.oibsip.reservation.frontend.shared.Form;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

/** Switches between the login page and the pages for a logged-in user. */
public class MainWindow extends JFrame {
    private final AuthService auth;
    private final TrainRepository trains;
    private final BookingService bookings;

    public MainWindow(AuthService auth, TrainRepository trains, BookingService bookings) {
        super("Online Reservation System");
        this.auth = auth;
        this.trains = trains;
        this.bookings = bookings;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(640, 620));
        setSize(760, 660);
        setLocationRelativeTo(null);
        showLogin();
    }

    private void showLogin() {
        LoginPage page = new LoginPage(auth, this::showHome);
        setPage(page);
        getRootPane().setDefaultButton(page.defaultButton());
    }

    private void showHome(String username) {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Book", new ReservationPage(username, trains, bookings));
        tabs.addTab("Cancel", new CancellationPage(username, bookings));
        JButton logout = new JButton("Log out " + username);
        logout.addActionListener(event -> showLogin());
        JPanel corner = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 3));
        corner.setOpaque(false);
        corner.add(logout);
        tabs.putClientProperty("JTabbedPane.trailingComponent", corner);
        tabs.addChangeListener(event -> useDefaultButton(tabs));
        setPage(tabs);
        useDefaultButton(tabs);
    }

    private void useDefaultButton(JTabbedPane tabs) {
        getRootPane().setDefaultButton(((Form) tabs.getSelectedComponent()).defaultButton());
    }

    private void setPage(java.awt.Container page) {
        setContentPane(page);
        revalidate();
    }
}
