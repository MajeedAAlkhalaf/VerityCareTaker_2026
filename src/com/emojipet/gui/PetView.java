// src/com/emojipet/gui/PetView.java
package com.emojipet.gui;

import com.emojipet.engine.GameController;
import com.emojipet.model.Pet;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;

// Draws the room and the pet (Java 2D). Left-click the pet to stroke it,
// right-click it for a popup menu.
public class PetView extends JPanel {
    JPopupMenu popup = new JPopupMenu();
    JMenuItem specialItem = new JMenuItem("Special");
    JMenuItem sleepItem = new JMenuItem("Put to bed");
    JMenuItem renameItem = new JMenuItem("Rename...");

    private final GameController controller;
    private long heartUntil;           // show the heart until this time (real ms)
    private Rectangle petArea = new Rectangle();

    public PetView(GameController controller) {
        this.controller = controller;
        setBackground(Theme.BACKGROUND);
        setToolTipText("Click to stroke your pet, right-click for more");

        popup.add(specialItem);
        popup.add(sleepItem);
        popup.addSeparator();
        popup.add(renameItem);

        specialItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                PetView.this.controller.doSpecial();
            }
        });
        sleepItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                PetView.this.controller.doSleepToggle();
            }
        });
        renameItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                rename();
            }
        });

        // adapter class: we only need two of the mouse methods
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    showPopup(e);
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    showPopup(e);
                } else if (e.getButton() == MouseEvent.BUTTON1 && petArea.contains(e.getPoint())) {
                    strokePet();
                }
            }
        });
    }

    private void strokePet() {
        Pet pet = this.controller.getSlot().getPet();
        long before = pet.getPetCooldownMs();
        controller.doPet();
        // the cooldown only starts when stroking worked, so that is when we show the heart
        if (before == 0 && pet.getPetCooldownMs() > 0) {
            heartUntil = System.currentTimeMillis() + 1500;
            repaint();
        }
    }

    private void showPopup(MouseEvent e) {
        Pet pet = controller.getSlot().getPet();
        specialItem.setText(pet.getSpecialName());
        sleepItem.setText(pet.isSleeping() ? "Wake up" : "Put to bed");
        popup.show(this, e.getX(), e.getY());
    }

    private void rename() {
        Pet pet = controller.getSlot().getPet();
        String newName = JOptionPane.showInputDialog(this, "New name for " + pet.getName() + ":", pet.getName());
        if (newName == null) {
            return; // cancelled
        }
        newName = newName.trim();
        if (!AdoptPanel.isValidName(newName)) {
            JOptionPane.showMessageDialog(this, "Name must be 1-12 letters, digits or spaces.", "Rename",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        pet.setName(newName);
        controller.save();
        repaint(); // the top bar shows the new name on the next clock tick
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Pet pet = controller.getSlot().getPet();

        //room
        String bg = pet.isSleeping() ? "room_night" : "room_day";
        g2.drawImage(ImageLoader.background(bg), 0, 0, getWidth(), getHeight(), this);

        //pet (smaller when it is a baby or child)
        int size = (int) (300 * pet.getStage().getImageScale());
        int x = (getWidth() - size) / 2;
        int y = getHeight() - size - 30;
        petArea = new Rectangle(x, y, size, size);

        g2.setColor(new Color(0, 0, 0, 40));
        g2.fillOval(x + size / 5, y + size * 88 / 100 - 10, size * 3 / 5, 22); //shadow
        g2.drawImage(ImageLoader.pet(pet.getSpeciesId(), pet.getMood()), x, y, size, size, this);

        //heart after stroking
        if (System.currentTimeMillis() < heartUntil) {
            g2.drawImage(ImageLoader.ui("heart"), x + size - 40, y - 30, 70, 70, this);
        }

        //speech bubble with the mood
        String text = pet.getMood().getMessage(pet.getName());
        g2.setFont(Theme.BOLD_FONT);
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(text) + 30;
        int bx = (getWidth() - w) / 2;
        int by = 16;
        g2.setColor(new Color(255, 255, 255, 230));
        g2.fillRoundRect(bx, by, w, 34, 20, 20);
        g2.setColor(Theme.PANEL_BORDER);
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(bx, by, w, 34, 20, 20);
        g2.setColor(pet.isSick() ? Theme.BAD : Theme.TEXT);
        g2.drawString(text, bx + 15, by + 22);
    }
}
