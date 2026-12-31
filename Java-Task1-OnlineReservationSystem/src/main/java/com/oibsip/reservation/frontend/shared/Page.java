package com.oibsip.reservation.frontend.shared;

import com.oibsip.reservation.frontend.styles.Theme;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.Scrollable;

/** A page of rows, stacked from the top. It fills the width and scrolls when it is tall. */
public class Page extends JPanel implements Scrollable {
    private final Component filler = Box.createGlue();
    private JButton defaultButton;
    private int rows;

    public Page(String title) {
        super(new GridBagLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(22, 28, 28, 28));
        addRow(Theme.label(title, Theme.bold(28), Color.WHITE), 16);
    }

    public final void addRow(Component component, int gapBelow) {
        remove(filler);
        add(component, new GridBagConstraints(0, rows++, 1, 1, 1, 0, GridBagConstraints.LINE_START,
                GridBagConstraints.HORIZONTAL, new Insets(0, 0, gapBelow, 0), 0, 0));
        add(filler, new GridBagConstraints(0, 1000, 1, 1, 1, 1, GridBagConstraints.CENTER,
                GridBagConstraints.BOTH, new Insets(0, 0, 0, 0), 0, 0));
    }

    /** A short note written straight on the photo. */
    public final void addNote(String text) {
        addRow(Theme.label(text, Theme.plain(16), Color.WHITE), 14);
    }

    protected final void setDefaultButton(JButton button) {
        defaultButton = button;
    }

    /** The button that Enter presses, if the page has one. */
    public JButton defaultButton() {
        return defaultButton;
    }

    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) { return 24; }
    @Override public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) { return visible.height; }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() { return getParent().getHeight() > getPreferredSize().height; }
}
