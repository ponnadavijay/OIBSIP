package com.oibsip.reservation.frontend.shared;

import com.oibsip.reservation.backend.booking.Booking;
import com.oibsip.reservation.backend.booking.BookingService;
import com.oibsip.reservation.frontend.styles.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Shows a booking as a printed ticket. */
public class TicketView extends JPanel {
    public TicketView(Booking booking) {
        super(new BorderLayout());
        setBorder(BorderFactory.createLineBorder(Theme.RAIL_BLUE));

        JLabel pnr = new JLabel("PNR " + booking.pnr());
        pnr.setFont(new Font("Consolas", Font.BOLD, 22));
        pnr.setForeground(Color.WHITE);
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.RAIL_BLUE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 4, 0, Theme.SIGNAL),
                BorderFactory.createEmptyBorder(10, 18, 10, 18)));
        header.add(pnr);
        add(header, BorderLayout.NORTH);

        JPanel details = new JPanel(new GridLayout(0, 2, 24, 8));
        details.setBackground(Color.WHITE);
        details.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        row(details, "Passenger", booking.passenger());
        row(details, "Train", booking.trainNumber() + " " + booking.trainName());
        row(details, "Class", booking.travelClass().toString());
        row(details, "Date", booking.journeyDate().format(BookingService.DATE));
        row(details, "From", booking.source());
        row(details, "To", booking.destination());
        add(details);
    }

    private static void row(JPanel panel, String name, String value) {
        JLabel label = new JLabel(name);
        label.setForeground(Theme.MUTED);
        panel.add(label);
        JLabel text = new JLabel(value);
        // Swing would otherwise render a name such as "<html>..." as markup.
        text.putClientProperty("html.disable", true);
        text.setText(value);
        panel.add(text);
    }
}
