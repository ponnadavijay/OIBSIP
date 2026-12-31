package com.oibsip.reservation.frontend.shared;

import com.oibsip.reservation.backend.auth.Account;
import com.oibsip.reservation.frontend.styles.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.JViewport;
import javax.swing.SwingConstants;

/** The frame around every page after login: sidebar, toolbar and the page itself. */
public class Shell extends PhotoPanel {
    /** One link in the sidebar. The page is built again on each visit, so its data is fresh. */
    public record Link(String label, Icon icon, Supplier<Page> page) {}

    private final Map<String, JToggleButton> buttons = new LinkedHashMap<>();
    private final JScrollPane content = new JScrollPane();
    private final JButton accountButton = new JButton();
    private final Runnable onLogout;

    public Shell(Account account, List<Link> links, Consumer<String> onPnrSearch, Runnable onLogout) {
        super(new BorderLayout());
        this.onLogout = onLogout;
        content.setOpaque(false);
        content.getViewport().setOpaque(false);
        content.getVerticalScrollBar().setOpaque(false);
        content.setBorder(null);
        // The photo stays still while the page moves, so moved pixels cannot be reused.
        content.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        content.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        JPanel main = new JPanel(new BorderLayout());
        main.setOpaque(false);
        main.add(toolbar(links, onPnrSearch), BorderLayout.NORTH);
        main.add(content);
        add(sidebar(account, links), BorderLayout.WEST);
        add(main);
        showAccount(account);
    }

    /** Opens a page from the sidebar by its label. */
    public void open(String label) {
        buttons.get(label).doClick();
    }

    public void show(Page page) {
        content.setViewportView(page);
        getRootPane().setDefaultButton(page.defaultButton());
    }

    public final void showAccount(Account account) {
        accountButton.setText(account.displayName());
    }

    private JPanel sidebar(Account account, List<Link> links) {
        JPanel brand = new JPanel(new GridLayout(2, 1));
        brand.setOpaque(false);
        brand.setBorder(BorderFactory.createEmptyBorder(0, 14, 20, 0));
        brand.add(Theme.label("Rail Reserve", Theme.bold(21), Color.WHITE));
        brand.add(Theme.label(account.isAdmin() ? "Admin" : "Passenger", Theme.plain(14), Theme.SUN));

        JPanel nav = new JPanel(new GridLayout(0, 1, 0, 4));
        nav.setOpaque(false);
        ButtonGroup group = new ButtonGroup();
        for (Link link : links) {
            JToggleButton button = navButton(new JToggleButton(link.label(), link.icon()));
            button.addActionListener(event -> show(link.page().get()));
            group.add(button);
            buttons.put(link.label(), button);
            nav.add(button);
        }
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(brand, BorderLayout.NORTH);
        top.add(nav);

        JButton logout = navButton(new JButton("Log out", NavIcon.LOGOUT));
        logout.addActionListener(event -> onLogout.run());

        JPanel bar = new Shade(new BorderLayout());
        bar.setPreferredSize(new Dimension(216, 0));
        bar.setBorder(BorderFactory.createEmptyBorder(20, 12, 16, 12));
        bar.add(top, BorderLayout.NORTH);
        bar.add(logout, BorderLayout.SOUTH);
        return bar;
    }

    private JPanel toolbar(List<Link> links, Consumer<String> onPnrSearch) {
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        if (onPnrSearch != null) {
            JTextField pnr = new JTextField(20);
            pnr.putClientProperty("JTextField.placeholderText", "Find a booking by PNR");
            pnr.getAccessibleContext().setAccessibleName("PNR number");
            JButton search = new JButton("Search");
            search.addActionListener(event -> onPnrSearch.accept(pnr.getText()));
            pnr.addActionListener(event -> search.doClick());
            left.add(pnr);
            left.add(search);
        }

        JPopupMenu menu = new JPopupMenu();
        for (Link link : links) {
            JMenuItem item = new JMenuItem(link.label());
            item.addActionListener(event -> open(link.label()));
            menu.add(item);
        }
        menu.addSeparator();
        JMenuItem logout = new JMenuItem("Log out");
        logout.addActionListener(event -> onLogout.run());
        menu.add(logout);
        accountButton.putClientProperty("html.disable", true);
        accountButton.setIcon(NavIcon.PROFILE);
        accountButton.addActionListener(event ->
                menu.show(accountButton, accountButton.getWidth() - menu.getPreferredSize().width, accountButton.getHeight()));

        JPanel bar = new Shade(new BorderLayout());
        bar.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 28));
        bar.add(left, BorderLayout.WEST);
        bar.add(accountButton, BorderLayout.EAST);
        return bar;
    }

    private static <T extends AbstractButton> T navButton(T button) {
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setIconTextGap(12);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.putClientProperty("JButton.buttonType", "borderless");
        String colours = "foreground: #FFFFFF; hoverForeground: #FFFFFF; pressedForeground: #FFFFFF; "
                + "hoverBackground: #FFFFFF22; pressedBackground: #FFFFFF33; margin: 9,14,9,14";
        if (button instanceof JToggleButton) {
            colours += "; selectedBackground: #C94A05; selectedForeground: #FFFFFF; toolbar.selectedBackground: #C94A05";
        }
        button.putClientProperty("FlatLaf.style", colours);
        button.setFont(Theme.bold(15));
        return button;
    }

    /** A see-through dark strip. */
    private static class Shade extends JPanel {
        Shade(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics;
            g.setColor(Theme.SHADE);
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }
}
