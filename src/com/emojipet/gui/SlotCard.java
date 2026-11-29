// src/com/emojipet/gui/SlotCard.java
package com.emojipet.gui;

import com.emojipet.data.SaveManager;
import com.emojipet.engine.TimeSimulator;
import com.emojipet.model.Pet;
import com.emojipet.model.SaveSlot;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// One save slot on the first screen: empty, a living pet, a dead pet or a damaged file.
public class SlotCard extends JPanel implements ActionListener {
    JLabel slotLbl = new JLabel("", SwingConstants.CENTER);
    JLabel pictureLbl = new JLabel("", SwingConstants.CENTER);
    JLabel line1Lbl = new JLabel(" ", SwingConstants.CENTER);
    JLabel line2Lbl = new JLabel(" ", SwingConstants.CENTER);
    JLabel line3Lbl = new JLabel(" ", SwingConstants.CENTER);
    JButton mainBtn = new JButton();
    JButton otherBtn = new JButton();
    JPanel infoPanel = new JPanel(new GridLayout(3, 1));
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
    JPanel southPanel = new JPanel(new BorderLayout(0, 12));

    private final MainFrame frame;
    private final int slotNumber;
    private SaveSlot data;      // null when the slot is empty
    private boolean damaged;

    public SlotCard(MainFrame frame, int slotNumber) {
        this.frame = frame;
        this.slotNumber = slotNumber;

        setLayout(new BorderLayout(0, 10));
        setBackground(Theme.PANEL);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.PANEL_BORDER, 3, true),
                BorderFactory.createEmptyBorder(14, 14, 16, 14)));

        slotLbl.setText("Slot " + slotNumber);
        slotLbl.setFont(Theme.HEADER_FONT);
        slotLbl.setForeground(Theme.TEXT_LIGHT);

        line1Lbl.setFont(Theme.HEADER_FONT);
        line1Lbl.setForeground(Theme.TEXT);
        line2Lbl.setFont(Theme.BODY_FONT);
        line2Lbl.setForeground(Theme.TEXT_LIGHT);
        line3Lbl.setFont(Theme.BODY_FONT);
        line3Lbl.setForeground(Theme.TEXT_LIGHT);

        loadSlot();
        fillCard();

        infoPanel.setOpaque(false);
        infoPanel.add(line1Lbl);
        infoPanel.add(line2Lbl);
        infoPanel.add(line3Lbl);

        Theme.styleButton(mainBtn, Theme.BUTTON);
        Theme.styleButton(otherBtn, Theme.PANEL);
        mainBtn.addActionListener(this);
        otherBtn.addActionListener(this);
        buttonPanel.setOpaque(false);
        buttonPanel.add(mainBtn);
        if (!otherBtn.getText().isEmpty()) {
            buttonPanel.add(otherBtn);
        }

        southPanel.setOpaque(false);
        southPanel.add(infoPanel, BorderLayout.CENTER);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(slotLbl, BorderLayout.NORTH);
        add(pictureLbl, BorderLayout.CENTER);
        add(southPanel, BorderLayout.SOUTH);
    }

    // reads the save and moves its pet forward to "now" (only for showing it, nothing is saved)
    private void loadSlot() {
        try {
            data = SaveManager.load(slotNumber);
            if (data != null) {
                long away = System.currentTimeMillis() - data.getLastUpdateRealMillis();
                TimeSimulator.simulate(data.getPet(), away);
            }
        } catch (IOException e) {
            damaged = true;
        }
    }

    private void fillCard() {
        if (damaged) {
            setPicture(ImageLoader.ui("empty_slot"));
            line1Lbl.setText("Damaged save");
            line1Lbl.setForeground(Theme.BAD);
            line2Lbl.setText("This save file could not be read.");
            mainBtn.setText("Delete");
        } else if (data == null) {
            setPicture(ImageLoader.ui("empty_slot"));
            line1Lbl.setText("Empty slot");
            line2Lbl.setText("Adopt a new pet here!");
            mainBtn.setText("Adopt");
        } else if (data.getPet().isAlive()) {
            Pet pet = data.getPet();
            setPicture(ImageLoader.thumb(pet.getSpeciesId()));
            line1Lbl.setText(pet.getName());
            line2Lbl.setText(pet.getSpeciesName() + " - " + capitalize(pet.getStage().name())
                    + ", " + Theme.formatAge(pet.getAgeDays()) + " old");
            line3Lbl.setText(pet.getMood().getMessage(pet.getName()));
            if (pet.isSick()) {
                line3Lbl.setForeground(Theme.BAD);
            }
            mainBtn.setText("Play");
            otherBtn.setText("Release");
        } else {
            Pet pet = data.getPet();
            setPicture(ImageLoader.ui("gravestone"));
            line1Lbl.setText("RIP " + pet.getName());
            line2Lbl.setText("The " + pet.getSpeciesName() + " lived " + Theme.formatAge(pet.getAgeDays()) + ".");
            line3Lbl.setText("It died while you were away.");
            line3Lbl.setForeground(Theme.BAD);
            mainBtn.setText("Say goodbye");
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String action = ((JButton) e.getSource()).getText();

        if (action.equals("Adopt")) {
            frame.showAdopt(slotNumber);
        } else if (action.equals("Play") || action.equals("Say goodbye")) {
            // load again so the controller applies the time away itself, then plays or shows the death screen
            try {
                SaveSlot fresh = SaveManager.load(slotNumber);
                if (fresh != null) {
                    frame.showGame(fresh);
                } else {
                    frame.showSlots();
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(frame, ex.getMessage(), "Load", JOptionPane.ERROR_MESSAGE);
                frame.showSlots();
            }
        } else if (action.equals("Release")) {
            int answer = JOptionPane.showConfirmDialog(frame,
                    "Release " + data.getPet().getName() + " forever? This cannot be undone.",
                    "Release pet", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer == JOptionPane.YES_OPTION) {
                SaveManager.delete(slotNumber);
                frame.showSlots();
            }
        } else if (action.equals("Delete")) {
            int answer = JOptionPane.showConfirmDialog(frame, "Delete the damaged save in slot " + slotNumber + "?",
                    "Delete save", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer == JOptionPane.YES_OPTION) {
                SaveManager.delete(slotNumber);
                frame.showSlots();
            }
        }
    }

    private void setPicture(Image img) {
        pictureLbl.setIcon(new ImageIcon(img.getScaledInstance(170, 170, Image.SCALE_SMOOTH)));
    }

    private static String capitalize(String s) {
        return s.charAt(0) + s.substring(1).toLowerCase();
    }
}
