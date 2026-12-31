package com.oibsip.reservation.frontend.shared;

import com.oibsip.reservation.backend.booking.Booking;
import com.oibsip.reservation.backend.booking.BookingService;
import com.oibsip.reservation.frontend.styles.Theme;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/** Shows a booking as a printed ticket with a tear line under the PNR. */
public class TicketView extends JPanel {
    private static final int HEADER = 74;
    private static final int NOTCH = 11;

    public TicketView(Booking booking) {
        super(new BorderLayout());
        setOpaque(false);

        JPanel header = new JPanel(new BorderLayout(40, 0));
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(0, HEADER));
        header.setBorder(BorderFactory.createEmptyBorder(0, 26, 0, 26));
        header.add(Theme.label("PNR " + booking.pnr(), Theme.bold(24), Color.WHITE));
        add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(24, 26, 24, 26));
        body.add(Theme.label(booking.source() + "  →  " + booking.destination(),
                Theme.bold(20), Theme.NAVY), BorderLayout.NORTH);
        JPanel details = new JPanel(new GridLayout(0, 2, 36, 14));
        details.setOpaque(false);
        details.add(fact("Passenger", booking.passenger()));
        details.add(fact("Date", booking.journeyDate().format(BookingService.DATE)));
        details.add(fact("Train", booking.trainNumber() + " " + booking.trainName()));
        details.add(fact("Class", booking.travelClass().toString()));
        body.add(details);
        add(body);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = Theme.smooth(graphics);
        int w = getWidth() - 1;
        int h = getHeight() - 1;
        g.setColor(new Color(0xF3F5FB));
        g.fillRoundRect(0, 0, w, h, 22, 22);
        g.setColor(Theme.NAVY);
        g.fillRoundRect(0, 0, w, HEADER, 22, 22);
        g.fillRect(0, HEADER / 2, w, HEADER / 2);
        g.setColor(Color.WHITE);
        g.fillOval(-NOTCH, HEADER - NOTCH, 2 * NOTCH, 2 * NOTCH);
        g.fillOval(w - NOTCH + 1, HEADER - NOTCH, 2 * NOTCH, 2 * NOTCH);
        g.setColor(Theme.INK);
        g.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1, new float[] {7, 6}, 0));
        g.drawLine(NOTCH + 6, HEADER, w - NOTCH - 6, HEADER);
        g.dispose();
    }

    private static JPanel fact(String name, String value) {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setOpaque(false);
        panel.add(Theme.label(name, Theme.plain(13), Theme.MUTED));
        panel.add(Theme.label(value, Theme.bold(15), Theme.INK));
        return panel;
    }
}
