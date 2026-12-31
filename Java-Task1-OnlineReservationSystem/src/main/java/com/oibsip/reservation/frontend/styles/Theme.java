package com.oibsip.reservation.frontend.styles;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.UIManager;

/** Colours, fonts and component defaults. */
public final class Theme {
    public static final Color NAVY = new Color(0x14305E);
    public static final Color ORANGE = new Color(0xC94A05);
    public static final Color SUN = new Color(0xFFB45C);
    public static final Color INK = new Color(0x182033);
    public static final Color MUTED = new Color(0x596275);
    public static final Color LINE = new Color(0xDDE2EC);
    public static final Color ERROR = new Color(0xB3261E);
    /** Laid over the photo behind the sidebar and toolbar. */
    public static final Color SHADE = new Color(6, 14, 30, 190);

    private Theme() {}

    public static void install() {
        FlatLightLaf.setup();
        UIManager.put("defaultFont", plain(15));
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("Component.arc", 10);
        UIManager.put("Button.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("Component.focusWidth", 2);
        UIManager.put("Component.focusColor", new Color(0xF6C9A8));
        UIManager.put("Component.focusedBorderColor", ORANGE);
        UIManager.put("Button.margin", new Insets(8, 18, 8, 18));
        UIManager.put("TextField.margin", new Insets(7, 10, 7, 10));
        UIManager.put("PasswordField.margin", new Insets(7, 10, 7, 10));
        UIManager.put("PasswordField.showRevealButton", true);
        UIManager.put("ComboBox.padding", new Insets(7, 10, 7, 10));
        UIManager.put("Button.default.background", ORANGE);
        UIManager.put("Button.default.hoverBackground", new Color(0xA93D03));
        UIManager.put("Button.default.foreground", Color.WHITE);
        UIManager.put("Button.default.borderColor", ORANGE);
        UIManager.put("Button.default.boldText", true);
        UIManager.put("Table.rowHeight", 42);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.gridColor", LINE);
        UIManager.put("Table.selectionBackground", new Color(0xFCE9DC));
        UIManager.put("Table.selectionForeground", INK);
        UIManager.put("TableHeader.font", bold(14));
        UIManager.put("TableHeader.height", 42);
        UIManager.put("TableHeader.background", Color.WHITE);
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("ScrollBar.track", new Color(0, 0, 0, 0));
    }

    public static Font plain(int size) {
        return new Font("Segoe UI", Font.PLAIN, size);
    }

    public static Font bold(int size) {
        return new Font("Segoe UI", Font.BOLD, size);
    }

    /** A label that always shows its text as typed. Swing would otherwise render "<html>..." as markup. */
    public static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel();
        label.putClientProperty("html.disable", true);
        label.setText(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    /** An orange button for the main action, wherever it appears. */
    public static JButton primary(String text) {
        JButton button = new JButton(text);
        button.setBackground(ORANGE);
        button.setForeground(Color.WHITE);
        button.setFont(bold(15));
        button.putClientProperty("JButton.buttonType", "borderless");
        button.putClientProperty("FlatLaf.style",
                "background: #C94A05; hoverBackground: #A93D03; pressedBackground: #8C3202; foreground: #FFFFFF; "
                        + "hoverForeground: #FFFFFF; pressedForeground: #FFFFFF");
        return button;
    }

    /** A copy of the graphics with smooth edges and text. The caller disposes it. */
    public static Graphics2D smooth(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g;
    }
}
