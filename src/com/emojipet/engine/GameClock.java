package com.emojipet.engine;

import com.emojipet.model.GameConfig;
import javax.swing.SwingUtilities;

public class GameClock implements Runnable {
    private final GameController controller;
    private Thread thread;
    private volatile boolean running;

    public GameClock(GameController controller) {
        this.controller = controller;
    }

    public void start() {
        if (running) return;
        running = true;
        thread = new Thread(this, "EmojiPet-GameClock");
        thread.setDaemon(true);
        thread.start();
    }

    public void stop() {
        running = false;
        if (thread != null) {
            thread.interrupt();
        }
    }

    @Override
    public void run() {
        while (running) {
            SwingUtilities.invokeLater(() -> controller.tick());
            try {
                Thread.sleep(GameConfig.TICK_MILLIS);
            } catch (InterruptedException e) {
                return;
            }
        }
    }
}