package com.emojipet.model;

public final class GameConfig {
    // Time & Simulation
    public static final int TIME_SCALE = 1; // Set to 60 or 600 for testing/demo; MUST be 1 for submission
    public static final long TICK_MILLIS = 1000L;
    public static final long SIM_STEP_MS = 60_000L; // 1 game minute
    public static final int MAX_OFFLINE_DAYS = 14;

    // Stat thresholds
    public static final double STAT_MAX = 100.0;
    public static final double STAT_LOW = 30.0;
    public static final double STAT_CRITICAL = 10.0;
    public static final double HAPPY_THRESHOLD = 70.0;
    public static final double CARE_REWARD_THRESHOLD = 50.0;

    // Decay rates (points per game hour)
    public static final double DECAY_HUNGER = 5.0;
    public static final double DECAY_HYGIENE = 3.0;
    public static final double DECAY_ENERGY = 4.0;
    public static final double DECAY_FUN = 5.0;
    public static final double DECAY_BLADDER = 8.0;

    // Sleep & Health
    public static final double ENERGY_SLEEP_GAIN = 12.0;
    public static final double SLEEP_DECAY_FACTOR = 0.5;
    public static final double FUN_SLEEP_DECAY = 1.0;
    public static final double HEALTH_DRAIN_PER_EMPTY_STAT = 6.0;
    public static final double HEALTH_REGEN = 2.0;
    public static final double SICK_HEALTH = 30.0;
    public static final double ACCIDENT_HYGIENE_LOSS = 30.0;

    // Life Stages (game days)
    public static final double BABY_DAYS = 1.0;
    public static final double CHILD_DAYS = 4.0;

    // Economy & Saves
    public static final int START_COINS = 30;
    public static final int START_APPLES = 3;
    public static final int COIN_INTERVAL_MIN = 10;
    public static final int CARE_REWARD = 2;
    public static final int GROW_UP_REWARD = 20;
    public static final int AUTOSAVE_SECONDS = 60;
    public static final int SLOT_COUNT = 3;

    // Free Actions
    public static final double SNACK_GAIN = 15.0;
    public static final double SNACK_BLADDER_LOSS = 10.0;
    public static final long SNACK_COOLDOWN_MS = 30L * 60_000L;
    public static final double BATHE_GAIN = 40.0;
    public static final double PLAY_FUN = 20.0;
    public static final double PLAY_ENERGY_COST = 8.0;
    public static final double PLAY_HUNGER_COST = 3.0;
    public static final double PET_FUN = 3.0;
    public static final long PET_COOLDOWN_MS = 60_000L;

    private GameConfig() {}

    public static long hoursToMillis(double h) {
        return (long) (h * 3_600_000.0);
    }
}