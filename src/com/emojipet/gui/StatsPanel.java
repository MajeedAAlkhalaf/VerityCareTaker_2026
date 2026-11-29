// src/com/emojipet/gui/StatsPanel.java
package com.emojipet.gui;

import com.emojipet.model.Pet;
import com.emojipet.model.StatType;
import java.awt.Component;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

// The six stat bars stacked on top of each other.
public class StatsPanel extends JPanel {
    JLabel titleLbl = new JLabel("Stats");
    StatBar[] bars = new StatBar[StatType.values().length];

    public StatsPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Theme.PANEL);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 2, Theme.PANEL_BORDER),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        setPreferredSize(new Dimension(240, 400));

        titleLbl.setFont(Theme.HEADER_FONT);
        titleLbl.setForeground(Theme.TEXT);
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(titleLbl);
        add(Box.createVerticalStrut(8));

        for (StatType t : StatType.values()) {
            bars[t.ordinal()] = new StatBar(t);
            bars[t.ordinal()].setAlignmentX(Component.LEFT_ALIGNMENT);
            add(bars[t.ordinal()]);
            add(Box.createVerticalStrut(6));
        }
    }

    public void refresh(Pet pet) {
        for (StatType t : StatType.values()) {
            bars[t.ordinal()].setValue(pet.getStat(t).getValue());
        }
    }
}
