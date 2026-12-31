package com.oibsip.reservation.frontend.pages;

import com.oibsip.reservation.backend.auth.Account;
import com.oibsip.reservation.backend.booking.Booking;
import com.oibsip.reservation.backend.booking.BookingService;
import com.oibsip.reservation.frontend.shared.Card;
import com.oibsip.reservation.frontend.shared.ErrorLabel;
import com.oibsip.reservation.frontend.shared.Page;
import com.oibsip.reservation.frontend.shared.TicketView;
import com.oibsip.reservation.frontend.styles.Theme;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/** A passenger's own bookings, or everyone's for an admin. */
public class BookingsPage extends Page {
    private final Account account;
    private final BookingService bookings;
    private final Runnable refresh;

    public BookingsPage(Account account, BookingService bookings, Runnable refresh) {
        super(account.isAdmin() ? "All bookings" : "My bookings");
        this.account = account;
        this.bookings = bookings;
        this.refresh = refresh;
        List<Booking> all = bookings.list(account);
        List<Booking> upcoming = all.stream().filter(bookings::isUpcoming).toList();
        List<Booking> past = all.stream().filter(b -> !bookings.isUpcoming(b)).toList();

        JPanel figures = new JPanel(new GridLayout(1, 0, 14, 0));
        figures.setOpaque(false);
        figures.add(figure(all.size(), "Bookings"));
        figures.add(figure(upcoming.size(), "Upcoming"));
        figures.add(figure((int) all.stream().filter(b -> b.journeyDate().equals(bookings.today())).count(), "Travelling today"));
        addRow(figures, 18);

        if (all.isEmpty()) {
            addNote(account.isAdmin() ? "Nobody has booked a ticket yet." : "No bookings yet. Choose Book tickets to find a train.");
        }
        upcoming.forEach(this::addBooking);
        if (!past.isEmpty()) {
            addNote("Past journeys");
            past.forEach(this::addBooking);
        }
    }

    private void addBooking(Booking booking) {
        ErrorLabel message = new ErrorLabel();
        JPanel text = new JPanel(new GridLayout(0, 1, 0, 3));
        text.setOpaque(false);
        text.add(Theme.label(booking.source() + "  →  " + booking.destination(), Theme.bold(18), Theme.NAVY));
        text.add(Theme.label(booking.trainNumber() + " " + booking.trainName() + ", "
                + booking.journeyDate().format(BookingService.DATE) + ", " + booking.travelClass(), Theme.plain(15), Theme.INK));
        String owner = account.isAdmin() ? ", booked by " + booking.username() : "";
        text.add(Theme.label("PNR " + booking.pnr() + ", " + booking.passenger() + owner, Theme.plain(14), Theme.MUTED));

        JButton view = new JButton("View ticket");
        view.addActionListener(event -> JOptionPane.showMessageDialog(this, new TicketView(booking), "Your ticket",
                JOptionPane.PLAIN_MESSAGE));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 14));
        actions.setOpaque(false);
        actions.add(view);
        if (bookings.isUpcoming(booking)) {
            JButton cancel = new JButton("Cancel");
            cancel.setForeground(Theme.ERROR);
            cancel.getAccessibleContext().setAccessibleName("Cancel booking " + booking.pnr());
            cancel.addActionListener(event -> message.attempt(() -> {
                if (CancellationPage.cancelAfterAsking(this, booking, bookings)) refresh.run();
            }));
            actions.add(cancel);
        }

        Card card = new Card(new BorderLayout(16, 0));
        card.add(text);
        card.add(actions, BorderLayout.EAST);
        card.add(message, BorderLayout.SOUTH);
        addRow(card, 12);
    }

    private static Card figure(int value, String name) {
        Card card = new Card(new BorderLayout());
        card.add(Theme.label(String.valueOf(value), Theme.bold(28), Theme.ORANGE));
        card.add(Theme.label(name, Theme.plain(15), Theme.MUTED), BorderLayout.SOUTH);
        return card;
    }
}
