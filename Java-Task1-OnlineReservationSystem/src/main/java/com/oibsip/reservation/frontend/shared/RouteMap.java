package com.oibsip.reservation.frontend.shared;

import com.oibsip.reservation.backend.trains.Train;
import com.oibsip.reservation.frontend.styles.Theme;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.List;

/** Draws the stops of the chosen train and highlights the journey between two of them. */
public class RouteMap extends Card {
    private static final Color UNUSED = new Color(0xB9C2D3);
    private static final int LEFT = 52;
    private static final int TOP = 150;

    private Train train;
    private String from;
    private String to;

    public RouteMap() {
        super(null);
        setPreferredSize(new Dimension(300, 0));
    }

    /** A null train shows the waiting message. */
    public void show(Train train, String from, String to) {
        this.train = train;
        this.from = from;
        this.to = to;
        getAccessibleContext().setAccessibleDescription(train == null ? "" : String.join(", ", train.route()));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = Theme.smooth(graphics);
        g.setColor(Theme.INK);
        if (train == null) {
            g.setFont(Theme.bold(22));
            g.drawString("Route", 36, 66);
            g.setFont(getFont());
            g.drawString("Enter a train number and", 36, 98);
            g.drawString("its route appears here.", 36, 120);
            drawWaitingLine(g);
        } else {
            g.setFont(Theme.bold(34));
            g.drawString(String.valueOf(train.number()), 34, 78);
            g.setFont(getFont().deriveFont(Font.BOLD, 17f));
            g.drawString(train.name(), 36, 108);
            drawRoute(g, train.route());
        }
        g.dispose();
    }

    private void drawWaitingLine(Graphics2D g) {
        g.setColor(UNUSED);
        g.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1, new float[] {1, 16}, 0));
        g.drawLine(LEFT, TOP, LEFT, getHeight() - 50);
    }

    private void drawRoute(Graphics2D g, List<String> stops) {
        int gap = Math.min(82, (getHeight() - TOP - 50) / Math.max(1, stops.size() - 1));
        int start = stops.indexOf(from);
        int end = stops.indexOf(to);
        g.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < stops.size() - 1; i++) {
            g.setColor(i >= start && i < end ? Theme.ORANGE : UNUSED);
            g.drawLine(LEFT, TOP + i * gap, LEFT, TOP + (i + 1) * gap);
        }
        for (int i = 0; i < stops.size(); i++) {
            int y = TOP + i * gap;
            boolean chosen = i == start || i == end;
            boolean onTheWay = start < end && i >= start && i <= end;
            int r = chosen ? 13 : 9;
            g.setColor(onTheWay || chosen ? Theme.ORANGE : UNUSED);
            g.fillOval(LEFT - r, y - r, 2 * r, 2 * r);
            g.setColor(chosen ? Color.WHITE : Color.WHITE);
            g.fillOval(LEFT - r / 2, y - r / 2, r, r);
            g.setColor(Theme.INK);
            g.setFont(chosen ? Theme.bold(17) : getFont().deriveFont(16f));
            g.drawString(stops.get(i), LEFT + 30, y + 6);
        }
    }
}
