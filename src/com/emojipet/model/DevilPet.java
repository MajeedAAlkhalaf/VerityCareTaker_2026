// src/com/emojipet/model/DevilPet.java
package com.emojipet.model;

public class DevilPet extends Pet {
    public DevilPet(String name) {
        super(name);
    }

    @Override public String getSpeciesId() { return "devil"; }
    @Override public String getSpeciesName() { return "Devil"; }
    @Override public String getSpecialName() { return "Mischief"; }
    @Override public String getDescription() {
        return "Greedy and messy, entertains itself (Hunger x1.3, Hygiene x1.2, Fun x0.7). Special: Mischief (+15 coins, -20 Hygiene).";
    }

    @Override
    public double getSpeciesMultiplier(StatType t) {
        switch (t) {
            case HUNGER: return 1.3;
            case HYGIENE: return 1.2;
            case FUN: return 0.7;
            default: return 1.0;
        }
    }

    @Override
    protected long getSpecialCooldownDurationMs() {
        return GameConfig.hoursToMillis(2.0);
    }

    @Override
    protected String doSpecial(Wallet w) {
        w.earn(15);
        getStat(StatType.HYGIENE).decrease(20.0);
        return name + " caused Mischief! (+15 coins, -20 Hygiene)";
    }
}