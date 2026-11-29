// src/com/emojipet/gui/MainFrame.java
package com.emojipet.gui;

import com.emojipet.engine.GameController;
import com.emojipet.model.Pet;
import com.emojipet.model.SaveSlot;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;

// The single window of the game. It shows one screen (JPanel) at a time
// and owns the menu bar.
public class MainFrame extends JFrame {
    JMenuBar menuBar = new JMenuBar();
    JMenu gameMenu = new JMenu("Game");
    JMenu helpMenu = new JMenu("Help");
    JMenuItem saveItem = new JMenuItem("Save");
    JMenuItem backItem = new JMenuItem("Back to Save Slots");
    JMenuItem exitItem = new JMenuItem("Exit");
    JMenuItem howItem = new JMenuItem("How to Play");
    JMenuItem aboutItem = new JMenuItem("About");
    EventHandler listener = new EventHandler();

    private GameController controller; // null while no pet is being played

    public MainFrame() {
        super(Theme.GAME_TITLE);
        setIconImage(ImageLoader.ui("app_icon"));

        //menu bar
        saveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        gameMenu.add(saveItem);
        gameMenu.add(backItem);
        gameMenu.addSeparator();
        gameMenu.add(exitItem);
        helpMenu.add(howItem);
        helpMenu.add(aboutItem);
        menuBar.add(gameMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);

        saveItem.addActionListener(listener);
        backItem.addActionListener(listener);
        exitItem.addActionListener(listener);
        howItem.addActionListener(listener);
        aboutItem.addActionListener(listener);

        // closing the window always saves first (adapter class)
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitGame();
            }
        });

        showSlots();
    }

    public class EventHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == saveItem) {
                if (controller != null) {
                    controller.save();
                    JOptionPane.showMessageDialog(rootPane, "Game saved!", "Save",
                            JOptionPane.INFORMATION_MESSAGE);
                }
            } else if (e.getSource() == backItem) {
                showSlots();
            } else if (e.getSource() == exitItem) {
                exitGame();
            } else if (e.getSource() == howItem) {
                showHowToPlay();
            } else if (e.getSource() == aboutItem) {
                JOptionPane.showMessageDialog(rootPane,
                        Theme.GAME_TITLE + "\nA real-time virtual pet game.\n\n"
                        + "CS310 Object Oriented Programming II\nKing Faisal University, 2026-2027",
                        "About", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    // ---------------- screens ----------------
    public void showSlots() {
        endCurrentGame();
        switchTo(new SaveSlotPanel(this));
    }

    public void showAdopt(int slotNumber) {
        endCurrentGame();
        switchTo(new AdoptPanel(this, slotNumber));
    }

    public void showGame(SaveSlot slot) {
        endCurrentGame();
        controller = new GameController(slot);
        GamePanel panel = new GamePanel(this, controller);
        controller.setListener(panel);
        switchTo(panel);
        saveItem.setEnabled(true);
        // last: this applies the time away and may report that the pet died
        controller.startSession();
    }

    public void showDeath(Pet pet, int slotNumber) {
        endCurrentGame();
        switchTo(new DeathPanel(this, pet, slotNumber));
    }

    private void switchTo(JPanel panel) {
        setContentPane(panel);
        revalidate();
        repaint();
    }

    private void endCurrentGame() {
        if (controller != null) {
            controller.endSession();
            controller = null;
        }
        saveItem.setEnabled(false);
    }

    private void exitGame() {
        endCurrentGame();
        dispose();
        System.exit(0);
    }

    private void showHowToPlay() {
        JTextArea text = new JTextArea(
                "Your pet lives in REAL time. Its needs keep dropping every second,\n"
                + "even while the game is closed, so check on it often!\n\n"
                + "STATS (100 is always good)\n"
                + "  Hunger, Hygiene, Energy, Fun, Bladder and Health.\n"
                + "  When Hunger, Hygiene, Energy or Fun reach 0, Health starts to drop.\n"
                + "  Below 30 Health your pet gets sick: only Medicine cures it.\n"
                + "  At 0 Health your pet dies.\n"
                + "  If Bladder reaches 0 your pet has an accident and gets dirty.\n\n"
                + "ACTIONS\n"
                + "  Snack  - free food, once every 30 minutes\n"
                + "  Bathe  - washes your pet\n"
                + "  Play   - more fun, but uses energy\n"
                + "  Toilet - empties the bladder\n"
                + "  Sleep  - your pet recovers energy and wakes up at 100\n"
                + "  Special - each species has its own ability\n"
                + "  Click your pet to stroke it, right-click for more options.\n\n"
                + "COINS AND SHOP\n"
                + "  Earn coins while the game is open and your pet is doing well,\n"
                + "  when you care for a need that was low, and when your pet grows up.\n"
                + "  Spend them in the Shop, then click items in your inventory to use them.\n\n"
                + "GROWING UP\n"
                + "  Baby (first day) -> Child (days 1-4) -> Adult.\n\n"
                + "The game saves by itself every minute and when you close it.");
        text.setEditable(false);
        text.setFont(Theme.BODY_FONT);
        JScrollPane scroll = new JScrollPane(text);
        scroll.setPreferredSize(new Dimension(560, 400));
        JOptionPane.showMessageDialog(rootPane, scroll, "How to Play", JOptionPane.PLAIN_MESSAGE);
    }
}
