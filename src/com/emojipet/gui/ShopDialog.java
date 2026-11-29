// src/com/emojipet/gui/ShopDialog.java
package com.emojipet.gui;

import com.emojipet.engine.GameController;
import com.emojipet.model.Item;
import com.emojipet.model.Wallet;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;

// A modal shop window with one tab per category.
public class ShopDialog extends JDialog {
    JLabel coinLbl = new JLabel();
    JLabel messageLbl = new JLabel("Pick something nice!", SwingConstants.CENTER);
    JTabbedPane tabs = new JTabbedPane();
    JButton closeBtn = new JButton("Close");

    private final GameController controller;

    public ShopDialog(JFrame owner, GameController controller) {
        super(owner, "Shop", true);
        this.controller = controller;
        setLayout(new BorderLayout());

        //top: coins
        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 8));
        top.setBackground(Theme.BUTTON);
        coinLbl.setFont(Theme.HEADER_FONT);
        coinLbl.setForeground(Theme.TEXT);
        coinLbl.setIcon(new ImageIcon(ImageLoader.coin().getScaledInstance(24, 24, Image.SCALE_SMOOTH)));
        top.add(coinLbl);

        //centre: one tab per category
        String[] categories = {"Food", "Care", "Toys", "Health"};
        for (String cat : categories) {
            JPanel list = new JPanel(new GridLayout(0, 1, 0, 8));
            list.setBackground(Theme.PANEL);
            list.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            for (Item item : controller.getShop().getByCategory(cat)) {
                list.add(makeRow(item));
            }
            JPanel holder = new JPanel(new BorderLayout());
            holder.setBackground(Theme.PANEL);
            holder.add(list, BorderLayout.NORTH);
            tabs.addTab(cat, holder);
        }
        tabs.setFont(Theme.BOLD_FONT);

        //bottom: message + close
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(BorderFactory.createEmptyBorder(8, 12, 10, 12));
        bottom.setBackground(Theme.BACKGROUND);
        messageLbl.setFont(Theme.BOLD_FONT);
        messageLbl.setForeground(Theme.TEXT);
        Theme.styleButton(closeBtn, Theme.PANEL);
        closeBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        bottom.add(messageLbl, BorderLayout.CENTER);
        bottom.add(closeBtn, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        updateCoins();
        setSize(540, 440);
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private JPanel makeRow(final Item item) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setBackground(Theme.BACKGROUND);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.PANEL_BORDER, 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        JLabel iconLbl = new JLabel(ImageLoader.itemIcon(item, 40));
        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false);
        JLabel nameLbl = new JLabel(item.getName());
        nameLbl.setFont(Theme.BOLD_FONT);
        nameLbl.setForeground(Theme.TEXT);
        JLabel effectLbl = new JLabel(item.getEffectText());
        effectLbl.setFont(Theme.SMALL_FONT);
        effectLbl.setForeground(Theme.TEXT_LIGHT);
        textPanel.add(nameLbl);
        textPanel.add(effectLbl);

        JPanel buyPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buyPanel.setOpaque(false);
        JLabel priceLbl = new JLabel(item.getPrice() + "");
        priceLbl.setFont(Theme.BOLD_FONT);
        priceLbl.setIcon(new ImageIcon(ImageLoader.coin().getScaledInstance(18, 18, Image.SCALE_SMOOTH)));
        JButton buyBtn = new JButton("Buy");
        Theme.styleButton(buyBtn, Theme.ACCENT);
        buyBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                buy(item);
            }
        });
        buyPanel.add(priceLbl);
        buyPanel.add(buyBtn);

        if (iconLbl.getIcon() != null) {
            row.add(iconLbl, BorderLayout.WEST);
        }
        row.add(textPanel, BorderLayout.CENTER);
        row.add(buyPanel, BorderLayout.EAST);
        return row;
    }

    private void buy(Item item) {
        Wallet wallet = controller.getSlot().getWallet();
        int before = wallet.getCoins();
        controller.buy(item);
        if (wallet.getCoins() < before) {
            messageLbl.setForeground(Theme.GOOD);
            messageLbl.setText("Bought " + item.getName() + "! It is in your inventory.");
        } else {
            messageLbl.setForeground(Theme.BAD);
            messageLbl.setText("Not enough coins: you need " + (item.getPrice() - before) + " more.");
        }
        updateCoins();
    }

    private void updateCoins() {
        coinLbl.setText(" " + controller.getSlot().getWallet().getCoins() + " coins");
    }
}
