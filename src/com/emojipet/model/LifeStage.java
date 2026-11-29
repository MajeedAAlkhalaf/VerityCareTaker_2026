// src/com/emojipet/model/LifeStage.java
package com.emojipet.model;

public enum LifeStage {
    BABY(0.0, 0.60, 1.25),
    CHILD(GameConfig.BABY_DAYS, 0.80, 1.00),
    ADULT(GameConfig.CHILD_DAYS, 1.00, 0.85);

    private final double startDay;
    private final double imageScale;
    private final double decayMultiplier;

    LifeStage(double startDay, double imageScale, double decayMultiplier) {
        this.startDay = startDay;
        this.imageScale = imageScale;
        this.decayMultiplier = decayMultiplier;
    }

    public static LifeStage forAgeDays(double days) {
        LifeStage[] values = values();
        for (int i = values.length - 1; i >= 0; i--) {
            if (values[i].startDay <= days) {
                return values[i];
            }
        }
        return BABY;
    }

    public double getStartDay() { return startDay; }
    public double getImageScale() { return imageScale; }
    public double getDecayMultiplier() { return decayMultiplier; }
}