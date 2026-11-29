package com.emojipet.model;

public class Stat {
    private final StatType type;
    private double value;

    public Stat(StatType type, double startValue) {
        this.type = type;
        setValue(startValue);
    }

    private void clamp() {
        this.value = Math.max(0.0, Math.min(GameConfig.STAT_MAX, this.value));
    }

    public StatType getType() { return type; }
    public double getValue() { return value; }
    public int getDisplayValue() { return (int) Math.round(value); }

    public void setValue(double v) {
        this.value = v;
        clamp();
    }

    public void increase(double amount) {
        this.value += amount;
        clamp();
    }

    public void decrease(double amount) {
        this.value -= amount;
        clamp();
    }

    public boolean isEmpty() { return value <= 0.0; }
    public boolean isLow() { return value < GameConfig.STAT_LOW; }
    public boolean isCritical() { return value < GameConfig.STAT_CRITICAL; }
}