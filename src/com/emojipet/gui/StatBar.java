// src/com/emojipet/gui/StatBar.java
package com.emojipet.gui;

import com.emojipet.model.StatType;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

// One custom-drawn bar: icon, name, number and a coloured bar.
public class StatBar extends JPanel {
    private final StatType type;
    private final ImageIcon icon;   // null until the icon picture is drawn
    private double value;

    public StatBar(StatType type) {
        this.type = type;
        this.icon = ImageLoader.statIcon(type, 24);
        setOpaque(false);
        setPreferredSize(new Dimension(214, 50));
        setMaximumSize(new Dimension(214, 50));
    }

    public void setValue(double v) {
        setToolTipText(type.getDisplayName() + ": " + Math.round(v) + "/100");
        value = v;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int textX = 0;
        if (icon != null) {
            icon.paintIcon(this, g2, 0, 0);
            textX = 30;
        }

        //name and number
        g2.setFont(Theme.BOLD_FONT);
        g2.setColor(Theme.TEXT);
        g2.drawString(type.getDisplayName(), textX, 17);
        String number = Math.round(value) + "";
        g2.drawString(number, getWidth() - g2.getFontMetrics().stringWidth(number) - 2, 17);

        //bar
        int barY = 26;
        int barW = getWidth() - 2;
        int barH = 16;
        g2.setColor(new Color(235, 235, 235));
        g2.fillRoundRect(0, barY, barW, barH, barH, barH);
        int fillW = (int) (barW * value / 100.0);
        if (fillW > 0) {
            g2.setColor(Theme.barColor(value));
            g2.fillRoundRect(0, barY, Math.max(fillW, barH), barH, barH, barH);
        }
    }
}
