package com.oibsip.reservation.frontend.pages;

import com.oibsip.reservation.backend.booking.Booking;
import com.oibsip.reservation.backend.booking.BookingService;
import com.oibsip.reservation.frontend.shared.Form;
import com.oibsip.reservation.frontend.shared.Page;
import com.oibsip.reservation.frontend.shared.TicketView;
import java.awt.BorderLayout;
import java.awt.Component;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class CancellationPage extends Page {
    private final JPanel ticket = new JPanel(new BorderLayout());
    private final JButton cancel = new JButton("Cancel this booking");
    private Booking booking;

    /** Looks up `startPnr` straight away unless it is empty. */
    public CancellationPage(String username, BookingService bookings, String startPnr) {
        super("Cancel a ticket");
        Form form = new Form("Find your booking");
        JTextField pnr = new JTextField(startPnr);
        JButton fetch = new JButton("Fetch");
        JPanel search = new JPanel(new BorderLayout(10, 0));
        search.setOpaque(false);
        search.add(pnr);
        search.add(fetch, BorderLayout.EAST);
        form.addField("PNR number", search);
        ticket.setOpaque(false);
        form.addRow(ticket, 10);
        form.finish(cancel);
        addRow(form, 0);
        // Enter looks a booking up. It must never cancel one.
        setDefaultButton(fetch);
        show(null);

        fetch.addActionListener(event -> {
            show(null);
            form.attempt(() -> show(bookings.fetch(username, pnr.getText())));
        });
        cancel.addActionListener(event -> form.attempt(() -> {
            if (!cancelAfterAsking(this, booking, bookings)) return;
            show(null);
            pnr.setText("");
        }));
        if (!startPnr.isBlank()) fetch.doClick(0);
    }

    /** Returns true if the user agreed and the booking is now cancelled. */
    static boolean cancelAfterAsking(Component parent, Booking booking, BookingService bookings) {
        int answer = JOptionPane.showConfirmDialog(parent,
                "Are you sure you want to cancel booking " + booking.pnr() + "?",
                "Cancel booking", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return false;
        bookings.cancel(booking);
        JOptionPane.showMessageDialog(parent, "The booking has been cancelled.");
        return true;
    }

    private void show(Booking next) {
        booking = next;
        ticket.removeAll();
        if (next != null) ticket.add(new TicketView(next));
        cancel.setVisible(next != null);
        revalidate();
        repaint();
    }
}
