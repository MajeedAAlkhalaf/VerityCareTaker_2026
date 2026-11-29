// src/com/emojipet/model/HealthItem.java
package com.emojipet.model;

public class HealthItem extends Item {
    private final double healthGain;
    private final double energyGain;
    private final boolean cures;

    public HealthItem(String id, String name, String iconFile, int price, double healthGain, double energyGain, boolean cures) {
        super(id, name, iconFile, price);
        this.healthGain = healthGain;
        this.energyGain = energyGain;
        this.cures = cures;
    }

    @Override
    public void use(Pet p) throws InvalidActionException {
        p.requireAwakeAndAlive();
        if (cures) {
            p.setSick(false);
        }
        if (healthGain > 0) {
            p.getStat(StatType.HEALTH).increase(healthGain);
        } else if (healthGain < 0) {
            p.getStat(StatType.HEALTH).decrease(-healthGain);
        }
        if (energyGain > 0) {
            p.getStat(StatType.ENERGY).increase(energyGain);
        }
    }

    @Override
    public String getEffectText() {
        if (cures) {
            return String.format("Cures sickness, +%.0f Health", healthGain);
        }
        return String.format("+%.0f Energy, %.0f Health", energyGain, healthGain);
    }
}