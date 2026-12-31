package com.oibsip.reservation.frontend;

import com.oibsip.reservation.backend.auth.Account;
import com.oibsip.reservation.backend.auth.AuthService;
import com.oibsip.reservation.backend.booking.BookingRequest;
import com.oibsip.reservation.backend.booking.BookingService;
import com.oibsip.reservation.backend.trains.TrainRepository;
import com.oibsip.reservation.frontend.pages.BookingPage;
import com.oibsip.reservation.frontend.pages.BookingsPage;
import com.oibsip.reservation.frontend.pages.CancellationPage;
import com.oibsip.reservation.frontend.pages.LoginPage;
import com.oibsip.reservation.frontend.pages.ProfilePage;
import com.oibsip.reservation.frontend.pages.SearchPage;
import com.oibsip.reservation.frontend.pages.TrainsPage;
import com.oibsip.reservation.frontend.shared.NavIcon;
import com.oibsip.reservation.frontend.shared.Shell;
import com.oibsip.reservation.frontend.shared.Shell.Link;
import java.awt.Container;
import java.awt.Dimension;
import java.util.List;
import javax.swing.JFrame;

/** Shows the login page, then the pages for a passenger or an admin. */
public class MainWindow extends JFrame {
    private static final String BOOK = "Book tickets";
    private static final String MY_BOOKINGS = "My bookings";
    private static final String CANCEL = "Cancel ticket";
    private static final String ALL_BOOKINGS = "All bookings";
    private static final String TRAINS = "Trains";
    private static final String PROFILE = "Profile";

    private final AuthService auth;
    private final TrainRepository trains;
    private final BookingService bookings;
    private Account account;
    private Shell shell;

    public MainWindow(AuthService auth, TrainRepository trains, BookingService bookings) {
        super("Rail Reserve: Online Reservation System");
        this.auth = auth;
        this.trains = trains;
        this.bookings = bookings;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1040, 700));
        setSize(1160, 780);
        setLocationRelativeTo(null);
        showLogin();
    }

    private void showLogin() {
        LoginPage page = new LoginPage(auth, this::showHome);
        setPage(page);
        getRootPane().setDefaultButton(page.defaultButton());
    }

    private void showHome(Account loggedIn) {
        account = loggedIn;
        Link profile = new Link(PROFILE, NavIcon.PROFILE, () -> new ProfilePage(account, auth, this::updateAccount));
        if (account.isAdmin()) {
            shell = new Shell(account, List.of(
                    new Link(ALL_BOOKINGS, NavIcon.TICKET, () -> bookingsPage(ALL_BOOKINGS)),
                    new Link(TRAINS, NavIcon.TRAIN, () -> new TrainsPage(trains)),
                    profile), null, this::showLogin);
        } else {
            shell = new Shell(account, List.of(
                    new Link(BOOK, NavIcon.TRAIN, () -> new SearchPage(trains, bookings, this::showBooking)),
                    new Link(MY_BOOKINGS, NavIcon.TICKET, () -> bookingsPage(MY_BOOKINGS)),
                    new Link(CANCEL, NavIcon.CANCEL, () -> cancellationPage("")),
                    profile), this::findPnr, this::showLogin);
        }
        setPage(shell);
        shell.open(account.isAdmin() ? ALL_BOOKINGS : BOOK);
    }

    private void showBooking(BookingRequest start) {
        shell.show(new BookingPage(account.username(), start, trains, bookings, () -> shell.open(MY_BOOKINGS)));
    }

    private BookingsPage bookingsPage(String link) {
        return new BookingsPage(account, bookings, () -> shell.open(link));
    }

    private CancellationPage cancellationPage(String pnr) {
        return new CancellationPage(account.username(), bookings, pnr);
    }

    private void findPnr(String pnr) {
        shell.open(CANCEL);
        shell.show(cancellationPage(pnr));
    }

    private void updateAccount(Account changed) {
        account = changed;
        shell.showAccount(changed);
    }

    private void setPage(Container page) {
        setContentPane(page);
        revalidate();
    }
}
