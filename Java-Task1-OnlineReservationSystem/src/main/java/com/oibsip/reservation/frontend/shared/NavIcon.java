package com.oibsip.reservation.frontend.shared;

import com.oibsip.reservation.frontend.styles.Theme;
import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.Icon;

/** Line icons for the sidebar, drawn in the colour of the button they sit on. */
public enum NavIcon implements Icon {
    TRAIN {
        @Override void draw(Graphics2D g) {
            g.drawRoundRect(4, 1, 12, 14, 5, 5);
            g.drawLine(4, 9, 16, 9);
            g.drawLine(7, 12, 7, 12);
            g.drawLine(13, 12, 13, 12);
            g.drawLine(6, 15, 3, 19);
            g.drawLine(14, 15, 17, 19);
        }
    },
    TICKET {
        @Override void draw(Graphics2D g) {
            g.drawRoundRect(1, 4, 18, 12, 4, 4);
            g.drawLine(13, 7, 13, 7);
            g.drawLine(13, 10, 13, 10);
            g.drawLine(13, 13, 13, 13);
        }
    },
    CANCEL {
        @Override void draw(Graphics2D g) {
            g.drawOval(2, 2, 16, 16);
            g.drawLine(7, 7, 13, 13);
            g.drawLine(13, 7, 7, 13);
        }
    },
    PROFILE {
        @Override void draw(Graphics2D g) {
            g.drawOval(6, 1, 8, 8);
            g.drawArc(2, 12, 16, 14, 0, 180);
        }
    },
    LOGOUT {
        @Override void draw(Graphics2D g) {
            g.drawPolyline(new int[] {9, 3, 3, 9}, new int[] {2, 2, 18, 18}, 4);
            g.drawLine(8, 10, 18, 10);
            g.drawPolyline(new int[] {14, 18, 14}, new int[] {6, 10, 14}, 3);
        }
    };

    abstract void draw(Graphics2D g);

    @Override
    public void paintIcon(Component c, Graphics graphics, int x, int y) {
        Graphics2D g = Theme.smooth(graphics);
        g.translate(x, y);
        g.setColor(c.getForeground());
        g.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        draw(g);
        g.dispose();
    }

    @Override public int getIconWidth() { return 20; }
    @Override public int getIconHeight() { return 20; }
}
