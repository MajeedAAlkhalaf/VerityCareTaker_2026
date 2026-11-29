// src/com/emojipet/gui/Main.java
package com.emojipet.gui;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Swing screens must be created on Swing's own thread
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                MainFrame frm = new MainFrame();
                frm.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
                frm.setSize(980, 700);
                frm.setResizable(false);
                frm.setLocationRelativeTo(null);
                frm.setVisible(true);
            }
        });
    }
}
