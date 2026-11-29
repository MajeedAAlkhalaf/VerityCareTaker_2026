package com.emojipet.engine;

import com.emojipet.model.GameConfig;
import com.emojipet.model.Pet;

public class TimeSimulator {
    public static long toGameMillis(long realMs) {
        long safeReal = Math.max(0L, realMs);
        long maxGameMs = GameConfig.MAX_OFFLINE_DAYS * 86_400_000L;
        long scaled = safeReal * (long) GameConfig.TIME_SCALE;
        return Math.min(scaled, maxGameMs);
    }

    public static void simulate(Pet pet, long realElapsedMs) {
        long gameMs = toGameMillis(realElapsedMs);
        while (gameMs > 0 && pet.isAlive()) {
            long step = Math.min(GameConfig.SIM_STEP_MS, gameMs);
            pet.update(step);
            gameMs -= step;
        }
    }
}