// src/com/emojipet/gui/InventoryPanel.java
package com.emojipet.gui;

import com.emojipet.engine.GameController;
import com.emojipet.model.Inventory;
import com.emojipet.model.Item;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// Shows the items the player owns. Click an item to use it on the pet.
public class InventoryPanel extends JPanel {
    JLabel titleLbl = new JLabel("Inventory");
    JLabel emptyLbl = new JLabel("<html><center>Empty<br>visit the shop!</center></html>", SwingConstants.CENTER);
    JPanel itemsPanel = new JPanel(new GridLayout(0, 1, 0, 6));
    JPanel listHolder = new JPanel(new BorderLayout()); // keeps the list at the top instead of stretching it

    private final GameController controller;
    private String shownCounts = null; // what is on screen now, so we only rebuild when it changes

    public InventoryPanel(GameController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 10));
        setBackground(Theme.PANEL);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 2, 0, 0, Theme.PANEL_BORDER),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        setPreferredSize(new Dimension(200, 400));

        titleLbl.setFont(Theme.HEADER_FONT);
        titleLbl.setForeground(Theme.TEXT);
        emptyLbl.setFont(Theme.BODY_FONT);
        emptyLbl.setForeground(Theme.TEXT_LIGHT);
        itemsPanel.setOpaque(false);
        listHolder.setOpaque(false);
        listHolder.add(itemsPanel, BorderLayout.NORTH);

        add(titleLbl, BorderLayout.NORTH);
        refresh();
    }

    // called every second; rebuilds the buttons only when the counts changed
    public void refresh() {
        Inventory inv = controller.getSlot().getInventory();
        String counts = "";
        for (Item item : controller.getShop().getCatalogue()) {
            counts += item.getId() + inv.getCount(item.getId()) + ";";
        }
        if (counts.equals(shownCounts)) {
            return;
        }
        shownCounts = counts;

        itemsPanel.removeAll();
        boolean any = false;
        // shop order, so the list never jumps around
        for (Item item : controller.getShop().getCatalogue()) {
            int count = inv.getCount(item.getId());
            if (count > 0) {
                itemsPanel.add(makeItemButton(item, count));
                any = true;
            }
        }
        remove(listHolder);
        remove(emptyLbl);
        if (any) {
            add(listHolder, BorderLayout.CENTER);
        } else {
            add(emptyLbl, BorderLayout.CENTER);
        }
        revalidate();
        repaint();
    }

    private JButton makeItemButton(final Item item, int count) {
        JButton btn = new JButton(item.getName() + "  x" + count);
        Theme.styleButton(btn, Theme.BUTTON);
        btn.setFont(Theme.BODY_FONT);
        btn.setIcon(ImageLoader.itemIcon(item, 28));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setPreferredSize(new Dimension(170, 38));
        btn.setToolTipText("Use: " + item.getEffectText());
        btn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                controller.useItem(item);
            }
        });
        return btn;
    }
}
