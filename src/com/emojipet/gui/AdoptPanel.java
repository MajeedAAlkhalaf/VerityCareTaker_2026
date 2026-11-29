// src/com/emojipet/gui/AdoptPanel.java
package com.emojipet.gui;

import com.emojipet.data.SaveManager;
import com.emojipet.model.Mood;
import com.emojipet.model.Pet;
import com.emojipet.model.PetFactory;
import com.emojipet.model.SaveSlot;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

// Choose one of the three emoji pets and give it a name.
public class AdoptPanel extends JPanel implements ItemListener, ActionListener {
    JLabel titleLbl = new JLabel("", SwingConstants.CENTER);
    JRadioButton smileyRbtn = new JRadioButton("Smiley");
    JRadioButton catRbtn = new JRadioButton("Cat");
    JRadioButton devilRbtn = new JRadioButton("Devil");
    ButtonGroup speciesGrp = new ButtonGroup();
    JLabel previewLbl = new JLabel("", SwingConstants.CENTER);
    JLabel speciesLbl = new JLabel("", SwingConstants.CENTER);
    JTextArea descriptionTxt = new JTextArea(3, 30);
    JLabel nameLbl = new JLabel("Name: ");
    JTextField nameTxt = new JTextField(14);
    JLabel errorLbl = new JLabel(" ");
    JButton backBtn = new JButton("Back");
    JButton adoptBtn = new JButton("Adopt!");

    private final MainFrame frame;
    private final int slotNumber;
    private String selectedSpecies = "smiley";

    public AdoptPanel(MainFrame frame, int slotNumber) {
        this.frame = frame;
        this.slotNumber = slotNumber;
        setLayout(new BorderLayout(20, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        titleLbl.setText("Adopt a pet for slot " + slotNumber);
        titleLbl.setFont(Theme.TITLE_FONT);
        titleLbl.setForeground(Theme.TEXT);

        //left: the three species as radio buttons with their pictures
        JPanel choicePanel = new JPanel(new GridLayout(3, 1, 0, 12));
        choicePanel.setOpaque(false);
        setupChoice(smileyRbtn, "smiley");
        setupChoice(catRbtn, "cat");
        setupChoice(devilRbtn, "devil");
        speciesGrp.add(smileyRbtn);
        speciesGrp.add(catRbtn);
        speciesGrp.add(devilRbtn);
        choicePanel.add(smileyRbtn);
        choicePanel.add(catRbtn);
        choicePanel.add(devilRbtn);

        //right: big preview and description
        JPanel previewPanel = new JPanel(new BorderLayout(0, 8));
        previewPanel.setBackground(Theme.PANEL);
        previewPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.PANEL_BORDER, 3, true),
                BorderFactory.createEmptyBorder(10, 20, 14, 20)));
        speciesLbl.setFont(Theme.HEADER_FONT);
        speciesLbl.setForeground(Theme.TEXT);
        descriptionTxt.setFont(Theme.BODY_FONT);
        descriptionTxt.setForeground(Theme.TEXT);
        descriptionTxt.setLineWrap(true);
        descriptionTxt.setWrapStyleWord(true);
        descriptionTxt.setEditable(false);
        descriptionTxt.setFocusable(false);
        descriptionTxt.setOpaque(false);
        previewPanel.add(speciesLbl, BorderLayout.NORTH);
        previewPanel.add(previewLbl, BorderLayout.CENTER);
        previewPanel.add(descriptionTxt, BorderLayout.SOUTH);

        //bottom: name + buttons
        JPanel bottomPanel = new JPanel(new GridLayout(2, 1));
        bottomPanel.setOpaque(false);
        JPanel namePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        namePanel.setOpaque(false);
        nameLbl.setFont(Theme.HEADER_FONT);
        nameLbl.setForeground(Theme.TEXT);
        nameTxt.setFont(Theme.HEADER_FONT);
        errorLbl.setFont(Theme.BOLD_FONT);
        errorLbl.setForeground(Theme.BAD);
        Theme.styleButton(backBtn, Theme.PANEL);
        Theme.styleButton(adoptBtn, Theme.ACCENT);
        adoptBtn.setPreferredSize(new Dimension(120, 36));
        backBtn.setPreferredSize(new Dimension(100, 36));
        namePanel.add(backBtn);
        namePanel.add(nameLbl);
        namePanel.add(nameTxt);
        namePanel.add(adoptBtn);
        JPanel errorPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        errorPanel.setOpaque(false);
        errorPanel.add(errorLbl);
        bottomPanel.add(namePanel);
        bottomPanel.add(errorPanel);

        add(titleLbl, BorderLayout.NORTH);
        add(choicePanel, BorderLayout.WEST);
        add(previewPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        smileyRbtn.addItemListener(this);
        catRbtn.addItemListener(this);
        devilRbtn.addItemListener(this);
        backBtn.addActionListener(this);
        adoptBtn.addActionListener(this);
        nameTxt.addActionListener(this); // pressing Enter in the name box also adopts

        smileyRbtn.setSelected(true);
        showSpecies("smiley");
    }

    private void setupChoice(JRadioButton rbtn, String species) {
        rbtn.setIcon(ImageLoader.scaled(ImageLoader.thumb(species), 70));
        rbtn.setSelectedIcon(ImageLoader.scaled(ImageLoader.pet(species, Mood.HAPPY), 90));
        rbtn.setFont(Theme.HEADER_FONT);
        rbtn.setForeground(Theme.TEXT);
        rbtn.setOpaque(false);
        rbtn.setFocusPainted(false);
        rbtn.setIconTextGap(14);
    }

    @Override
    public void itemStateChanged(ItemEvent e) {
        if (e.getStateChange() != ItemEvent.SELECTED) {
            return;
        }
        if (e.getSource() == smileyRbtn) {
            showSpecies("smiley");
        } else if (e.getSource() == catRbtn) {
            showSpecies("cat");
        } else if (e.getSource() == devilRbtn) {
            showSpecies("devil");
        }
    }

    private void showSpecies(String species) {
        selectedSpecies = species;
        Pet sample = PetFactory.create(species, "sample");
        speciesLbl.setText(sample.getSpeciesName() + "  -  special: " + sample.getSpecialName());
        descriptionTxt.setText(sample.getDescription());
        previewLbl.setIcon(new ImageIcon(ImageLoader.pet(species, Mood.HAPPY)
                .getScaledInstance(260, 260, Image.SCALE_SMOOTH)));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == backBtn) {
            frame.showSlots();
            return;
        }
        // adopt button or Enter
        String name = nameTxt.getText().trim();
        if (!isValidName(name)) {
            errorLbl.setText("Name must be 1-12 letters, digits or spaces.");
            return;
        }
        SaveSlot slot = SaveSlot.newGame(slotNumber, PetFactory.create(selectedSpecies, name));
        try {
            SaveManager.save(slot);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(frame, "Could not save: " + ex.getMessage(), "Save",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        frame.showGame(slot);
    }

    public static boolean isValidName(String name) {
        return name != null && name.matches("[A-Za-z0-9 ]{1,12}") && !name.trim().isEmpty();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(ImageLoader.background("menu_bg"), 0, 0, getWidth(), getHeight(), this);
    }
}
