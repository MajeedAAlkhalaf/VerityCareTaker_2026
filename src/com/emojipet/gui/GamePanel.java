// src/com/emojipet/gui/GamePanel.java
package com.emojipet.gui;

import com.emojipet.engine.GameController;
import com.emojipet.engine.GameListener;
import com.emojipet.model.Pet;
import java.awt.BorderLayout;
import java.awt.Image;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// The care screen where the whole game is played.
// GameController calls the three GameListener methods; this panel never changes the pet itself.
public class GamePanel extends JPanel implements GameListener {
    JLabel nameLbl = new JLabel();
    JLabel infoLbl = new JLabel("", SwingConstants.CENTER);
    JLabel coinLbl = new JLabel();
    JLabel statusLbl = new JLabel(" ", SwingConstants.CENTER);
    JPanel topPanel = new JPanel(new BorderLayout());
    JPanel bottomPanel = new JPanel(new BorderLayout());

    private final MainFrame frame;
    private final GameController controller;
    private final PetView petView;
    private final StatsPanel statsPanel;
    private final ActionPanel actionPanel;
    private final InventoryPanel inventoryPanel;

    public GamePanel(MainFrame frame, GameController controller) {
        this.frame = frame;
        this.controller = controller;
        petView = new PetView(controller);
        statsPanel = new StatsPanel();
        actionPanel = new ActionPanel(frame, controller);
        inventoryPanel = new InventoryPanel(controller);

        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);

        //top bar: name, info, coins
        nameLbl.setFont(Theme.HEADER_FONT);
        nameLbl.setForeground(Theme.TEXT);
        infoLbl.setFont(Theme.BODY_FONT);
        infoLbl.setForeground(Theme.TEXT_LIGHT);
        coinLbl.setFont(Theme.HEADER_FONT);
        coinLbl.setForeground(Theme.TEXT);
        coinLbl.setIcon(new ImageIcon(ImageLoader.coin().getScaledInstance(26, 26, Image.SCALE_SMOOTH)));
        topPanel.setBackground(Theme.BUTTON);
        topPanel.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        topPanel.add(nameLbl, BorderLayout.WEST);
        topPanel.add(infoLbl, BorderLayout.CENTER);
        topPanel.add(coinLbl, BorderLayout.EAST);

        //bottom: buttons and the status line
        statusLbl.setFont(Theme.BOLD_FONT);
        statusLbl.setForeground(Theme.TEXT);
        statusLbl.setBorder(BorderFactory.createEmptyBorder(6, 10, 8, 10));
        bottomPanel.setOpaque(false);
        bottomPanel.add(actionPanel, BorderLayout.CENTER);
        bottomPanel.add(statusLbl, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(statsPanel, BorderLayout.WEST);
        add(petView, BorderLayout.CENTER);
        add(inventoryPanel, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        Pet pet = controller.getSlot().getPet();
        if (pet.getAgeMillis() < 60_000L) {
            onMessage("Say hello to " + pet.getName() + "! Take good care of it.");
        } else {
            onMessage("Welcome back! Take good care of " + pet.getName() + ".");
        }
        onRefresh();
    }

    @Override
    public void onRefresh() {
        Pet pet = controller.getSlot().getPet();
        nameLbl.setText(pet.getName() + " the " + pet.getSpeciesName());
        String stage = pet.getStage().name().charAt(0) + pet.getStage().name().substring(1).toLowerCase();
        infoLbl.setText(stage + "  |  " + Theme.formatAge(pet.getAgeDays()) + " old"
                + (pet.isSick() ? "  |  SICK" : ""));
        coinLbl.setText(" " + controller.getSlot().getWallet().getCoins());
        statsPanel.refresh(pet);
        actionPanel.refresh(pet);
        inventoryPanel.refresh();
        petView.repaint();
    }

    @Override
    public void onMessage(String text) {
        statusLbl.setText(text);
    }

    @Override
    public void onPetDied(Pet pet) {
        frame.showDeath(pet, controller.getSlot().getSlotNumber());
    }
}
