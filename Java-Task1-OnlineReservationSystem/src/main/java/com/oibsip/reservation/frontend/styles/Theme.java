package com.oibsip.reservation.frontend.styles;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;
import javax.swing.UIManager;

/** Colours, fonts and component defaults for the whole application. */
public final class Theme {
    public static final Color RAIL_BLUE = new Color(0x14306B);
    public static final Color SIGNAL = new Color(0xF2A900);
    public static final Color PAGE = new Color(0xF1F4FA);
    public static final Color MUTED = new Color(0x4E5B78);
    public static final Color ERROR = new Color(0xB3261E);

    private Theme() {}

    public static void install() {
        FlatLightLaf.setup();
        UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 14));
        UIManager.put("Panel.background", PAGE);
        UIManager.put("OptionPane.background", PAGE);
        UIManager.put("Component.arc", 8);
        UIManager.put("Button.arc", 8);
        UIManager.put("Component.focusWidth", 2);
        UIManager.put("Button.margin", new Insets(7, 18, 7, 18));
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("TextField.margin", new Insets(6, 9, 6, 9));
        UIManager.put("PasswordField.margin", new Insets(6, 9, 6, 9));
        UIManager.put("ComboBox.padding", new Insets(6, 9, 6, 9));
        UIManager.put("Button.default.background", RAIL_BLUE);
        UIManager.put("Button.default.foreground", Color.WHITE);
        UIManager.put("TabbedPane.background", PAGE);
        UIManager.put("TabbedPane.selectedForeground", RAIL_BLUE);
        UIManager.put("TabbedPane.underlineColor", SIGNAL);
        UIManager.put("TabbedPane.tabHeight", 44);
    }

    public static Font title() {
        return new Font("Segoe UI Semibold", Font.PLAIN, 26);
    }
}
