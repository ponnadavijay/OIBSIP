package com.oibsip.reservation.frontend.pages;

import com.oibsip.reservation.backend.booking.Booking;
import com.oibsip.reservation.backend.booking.BookingService;
import com.oibsip.reservation.frontend.shared.Form;
import com.oibsip.reservation.frontend.shared.TicketView;
import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class CancellationPage extends Form {
    private final JPanel ticket = new JPanel(new BorderLayout());
    private final JButton cancel = new JButton("Cancel this booking");
    private final JButton fetch = new JButton("Fetch");
    private Booking booking;

    public CancellationPage(String username, BookingService bookings) {
        super("Cancel a ticket");
        JTextField pnr = new JTextField(16);
        JPanel search = new JPanel(new BorderLayout(10, 0));
        search.add(pnr);
        search.add(fetch, BorderLayout.EAST);
        addField("PNR number", search);
        addWide(ticket, 10);
        finish(cancel);
        show(null);

        fetch.addActionListener(event -> {
            show(null);
            attempt(() -> show(bookings.fetch(username, pnr.getText())));
        });
        pnr.addActionListener(event -> fetch.doClick());
        cancel.addActionListener(event -> {
            int answer = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to cancel booking " + booking.pnr() + "?",
                    "Cancel booking", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer != JOptionPane.YES_OPTION) return;
            attempt(() -> {
                bookings.cancel(booking);
                show(null);
                pnr.setText("");
                JOptionPane.showMessageDialog(this, "The booking has been cancelled.");
            });
        });
    }

    /** Enter looks a booking up. It must never cancel one. */
    @Override
    public JButton defaultButton() {
        return fetch;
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
