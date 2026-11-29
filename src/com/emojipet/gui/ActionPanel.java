// src/com/emojipet/gui/ActionPanel.java
package com.emojipet.gui;

import com.emojipet.engine.GameController;
import com.emojipet.model.Pet;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// The row of care buttons under the pet.
public class ActionPanel extends JPanel implements ActionListener {
    JButton snackBtn = new JButton("Snack");
    JButton batheBtn = new JButton("Bathe");
    JButton playBtn = new JButton("Play");
    JButton toiletBtn = new JButton("Toilet");
    JButton sleepBtn = new JButton("Sleep");
    JButton specialBtn = new JButton("Special");
    JButton shopBtn = new JButton("Shop");
    JButton[] all = {snackBtn, batheBtn, playBtn, toiletBtn, sleepBtn, specialBtn, shopBtn};

    private final MainFrame frame;
    private final GameController controller;
    private final ImageIcon sleepIcon = ImageLoader.actionIcon("sleep", 36);
    private final ImageIcon wakeIcon = ImageLoader.actionIcon("wake", 36);

    public ActionPanel(MainFrame frame, GameController controller) {
        this.frame = frame;
        this.controller = controller;
        setLayout(new GridLayout(1, all.length, 8, 0));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(10, 12, 0, 12));

        String species = controller.getSlot().getPet().getSpeciesId();
        String[] iconNames = {"snack", "bathe", "play", "toilet", "sleep", "special_" + species, "shop"};
        for (int i = 0; i < all.length; i++) {
            JButton b = all[i];
            Theme.styleButton(b, i == all.length - 1 ? Theme.ACCENT : Theme.BUTTON);
            b.setIcon(ImageLoader.actionIcon(iconNames[i], 36));
            b.setVerticalTextPosition(SwingConstants.BOTTOM);
            b.setHorizontalTextPosition(SwingConstants.CENTER);
            b.setPreferredSize(new Dimension(110, 72));
            b.addActionListener(this);
            add(b);
        }
        snackBtn.setToolTipText("Free snack: +15 Hunger (once every 30 minutes)");
        batheBtn.setToolTipText("+40 Hygiene");
        playBtn.setToolTipText("+20 Fun, -8 Energy, -3 Hunger");
        toiletBtn.setToolTipText("Empties the bladder");
        shopBtn.setToolTipText("Buy food, soap, toys and medicine");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == snackBtn) {
            controller.doSnack();
        } else if (e.getSource() == batheBtn) {
            controller.doBathe();
        } else if (e.getSource() == playBtn) {
            controller.doPlay();
        } else if (e.getSource() == toiletBtn) {
            controller.doToilet();
        } else if (e.getSource() == sleepBtn) {
            controller.doSleepToggle();
        } else if (e.getSource() == specialBtn) {
            controller.doSpecial();
        } else if (e.getSource() == shopBtn) {
            ShopDialog shop = new ShopDialog(frame, controller);
            shop.setVisible(true);
        }
    }

    // called every second: updates texts and which buttons can be pressed
    public void refresh(Pet pet) {
        boolean awake = pet.isAlive() && !pet.isSleeping();
        snackBtn.setEnabled(awake);
        batheBtn.setEnabled(awake);
        playBtn.setEnabled(awake);
        toiletBtn.setEnabled(awake);
        specialBtn.setEnabled(awake);
        sleepBtn.setEnabled(pet.isAlive());

        //sleep button becomes "Wake up" while sleeping
        if (pet.isSleeping()) {
            setTextIfChanged(sleepBtn, "Wake up");
            sleepBtn.setIcon(wakeIcon);
        } else {
            setTextIfChanged(sleepBtn, "Sleep");
            sleepBtn.setIcon(sleepIcon);
        }

        //cooldowns
        if (pet.getSnackCooldownMs() > 0) {
            // stays clickable: pressing it early shows "Next snack in X min."
            setTextIfChanged(snackBtn, twoLines("Snack", Theme.formatCooldown(pet.getSnackCooldownMs())));
        } else {
            setTextIfChanged(snackBtn, "Snack");
        }
        if (pet.getSpecialCooldownMs() > 0) {
            setTextIfChanged(specialBtn, twoLines(pet.getSpecialName(), Theme.formatCooldown(pet.getSpecialCooldownMs())));
        } else {
            setTextIfChanged(specialBtn, pet.getSpecialName());
        }
        specialBtn.setToolTipText(pet.getDescription());
    }

    // button text on two lines, e.g. "Snack" over "12m" (time left)
    private String twoLines(String top, String bottom) {
        return "<html><center>" + top + "<br><font color='#B4643C'>" + bottom + "</font></center></html>";
    }

    private void setTextIfChanged(JButton b, String text) {
        if (!text.equals(b.getText())) {
            b.setText(text);
        }
    }
}
