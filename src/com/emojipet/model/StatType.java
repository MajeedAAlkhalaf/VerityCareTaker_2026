// src/com/emojipet/model/StatType.java
package com.emojipet.model;

public enum StatType {
    HUNGER("Hunger", "hunger.png", GameConfig.DECAY_HUNGER),
    HYGIENE("Hygiene", "hygiene.png", GameConfig.DECAY_HYGIENE),
    ENERGY("Energy", "energy.png", GameConfig.DECAY_ENERGY),
    FUN("Fun", "fun.png", GameConfig.DECAY_FUN),
    BLADDER("Bladder", "bladder.png", GameConfig.DECAY_BLADDER),
    HEALTH("Health", "health.png", 0.0);

    private final String displayName;
    private final String iconFile;
    private final double baseDecayPerHour;

    StatType(String displayName, String iconFile, double baseDecayPerHour) {
        this.displayName = displayName;
        this.iconFile = iconFile;
        this.baseDecayPerHour = baseDecayPerHour;
    }

    public String getDisplayName() { return displayName; }
    public String getIconFile() { return iconFile; }
    public double getBaseDecayPerHour() { return baseDecayPerHour; }
}