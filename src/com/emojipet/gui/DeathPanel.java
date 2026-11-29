// src/com/emojipet/gui/DeathPanel.java
package com.emojipet.gui;

import com.emojipet.data.SaveManager;
import com.emojipet.model.Mood;
import com.emojipet.model.Pet;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// Shown when the pet dies, while playing or found dead when the save is opened.
public class DeathPanel extends JPanel implements ActionListener {
    JLabel titleLbl = new JLabel("", SwingConstants.CENTER);
    JLabel pictureLbl = new JLabel("", SwingConstants.CENTER);
    JLabel livedLbl = new JLabel("", SwingConstants.CENTER);
    JLabel causeLbl = new JLabel("", SwingConstants.CENTER);
    JButton goodbyeBtn = new JButton("Say goodbye");
    JButton backBtn = new JButton("Back to slots");

    private final MainFrame frame;
    private final int slotNumber;

    public DeathPanel(MainFrame frame, Pet pet, int slotNumber) {
        this.frame = frame;
        this.slotNumber = slotNumber;
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        titleLbl.setText(pet.getName() + " the " + pet.getSpeciesName());
        titleLbl.setFont(Theme.TITLE_FONT);
        titleLbl.setForeground(Color.WHITE);

        pictureLbl.setIcon(new ImageIcon(ImageLoader.pet(pet.getSpeciesId(), Mood.DEAD)
                .getScaledInstance(230, 230, Image.SCALE_SMOOTH)));

        livedLbl.setText("Lived " + Theme.formatAge(pet.getAgeDays()) + " as a "
                + pet.getStage().name().toLowerCase() + ".");
        livedLbl.setFont(Theme.HEADER_FONT);
        livedLbl.setForeground(new Color(220, 220, 230));
        String cause = pet.getCauseOfDeath() == null ? "passed away" : pet.getCauseOfDeath();
        causeLbl.setText(pet.getName() + " " + cause + ".");
        causeLbl.setFont(Theme.HEADER_FONT);
        causeLbl.setForeground(new Color(255, 170, 170));

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 6));
        textPanel.setOpaque(false);
        textPanel.add(livedLbl);
        textPanel.add(causeLbl);

        Theme.styleButton(goodbyeBtn, Theme.BUTTON);
        Theme.styleButton(backBtn, Theme.PANEL);
        goodbyeBtn.setPreferredSize(new Dimension(160, 40));
        backBtn.setPreferredSize(new Dimension(160, 40));
        goodbyeBtn.setToolTipText("Frees this slot so you can adopt a new pet");
        goodbyeBtn.addActionListener(this);
        backBtn.addActionListener(this);
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setOpaque(false);
        buttonPanel.add(backBtn);
        buttonPanel.add(goodbyeBtn);

        JPanel southPanel = new JPanel(new BorderLayout(0, 16));
        southPanel.setOpaque(false);
        southPanel.add(textPanel, BorderLayout.CENTER);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(titleLbl, BorderLayout.NORTH);
        add(pictureLbl, BorderLayout.CENTER);
        add(southPanel, BorderLayout.SOUTH);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == goodbyeBtn) {
            SaveManager.delete(slotNumber);
        }
        frame.showSlots();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(ImageLoader.background("death_bg"), 0, 0, getWidth(), getHeight(), this);
    }
}
