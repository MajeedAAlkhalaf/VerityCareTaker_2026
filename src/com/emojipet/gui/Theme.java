// src/com/emojipet/gui/Theme.java
package com.emojipet.gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.JButton;

// Colours, fonts and small text helpers used by every screen,
// so the whole game has one consistent look.
public final class Theme {
    public static final String GAME_TITLE = "Emoji Pet";

    public static final Color BACKGROUND = new Color(255, 248, 231);
    public static final Color PANEL = new Color(255, 255, 255);
    public static final Color PANEL_BORDER = new Color(230, 214, 186);
    public static final Color TEXT = new Color(62, 50, 74);
    public static final Color TEXT_LIGHT = new Color(120, 110, 130);
    public static final Color ACCENT = new Color(255, 152, 0);
    public static final Color BUTTON = new Color(255, 224, 178);
    public static final Color GOOD = new Color(76, 175, 80);
    public static final Color WARN = new Color(255, 179, 0);
    public static final Color BAD = new Color(229, 57, 53);

    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 34);
    public static final Font HEADER_FONT = new Font("SansSerif", Font.BOLD, 20);
    public static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font BOLD_FONT = new Font("SansSerif", Font.BOLD, 14);
    public static final Font SMALL_FONT = new Font("SansSerif", Font.PLAIN, 12);

    private Theme() {
    }

    public static Color barColor(double value) {
        if (value >= 60) {
            return GOOD;
        } else if (value >= 30) {
            return WARN;
        }
        return BAD;
    }

    // gives every button in the game the same look
    public static void styleButton(JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(TEXT);
        btn.setFont(BOLD_FONT);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // "5 hours" / "1 day" / "3 days"
    public static String formatAge(double days) {
        if (days * 24 < 1) {
            return "less than 1 hour";
        }
        if (days < 1) {
            int hours = (int) (days * 24);
            return hours == 1 ? "1 hour" : hours + " hours";
        }
        int d = (int) days;
        return d == 1 ? "1 day" : d + " days";
    }

    // game milliseconds left on a cooldown -> "45m" / "1h 20m"
    public static String formatCooldown(long ms) {
        long mins = (long) Math.ceil(ms / 60_000.0);
        if (mins < 60) {
            return mins + "m";
        }
        return (mins / 60) + "h " + (mins % 60) + "m";
    }
}
