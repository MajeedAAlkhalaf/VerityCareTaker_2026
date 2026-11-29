// src/com/emojipet/gui/SaveSlotPanel.java
package com.emojipet.gui;

import com.emojipet.model.GameConfig;
import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Image;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// First screen: the three save slots side by side.
public class SaveSlotPanel extends JPanel {
    JLabel titleLbl = new JLabel(Theme.GAME_TITLE, SwingConstants.CENTER);
    JLabel hintLbl = new JLabel("Your pets keep living in real time, even while the game is closed.",
            SwingConstants.CENTER);
    JPanel cardsPanel = new JPanel(new GridLayout(1, GameConfig.SLOT_COUNT, 24, 24));

    public SaveSlotPanel(MainFrame frame) {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        //title: the logo picture if it has been drawn, otherwise text
        Image logo = ImageLoader.find("/images/ui/logo.png");
        if (logo != null) {
            titleLbl.setIcon(new ImageIcon(logo.getScaledInstance(450, 150, Image.SCALE_SMOOTH)));
            titleLbl.setText("");
        }
        titleLbl.setFont(Theme.TITLE_FONT);
        titleLbl.setForeground(Theme.TEXT);
        titleLbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        hintLbl.setFont(Theme.BODY_FONT);
        hintLbl.setForeground(Theme.TEXT_LIGHT);
        hintLbl.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));

        cardsPanel.setOpaque(false);
        for (int i = 1; i <= GameConfig.SLOT_COUNT; i++) {
            cardsPanel.add(new SlotCard(frame, i));
        }

        add(titleLbl, BorderLayout.NORTH);
        add(cardsPanel, BorderLayout.CENTER);
        add(hintLbl, BorderLayout.SOUTH);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(ImageLoader.background("menu_bg"), 0, 0, getWidth(), getHeight(), this);
    }
}
