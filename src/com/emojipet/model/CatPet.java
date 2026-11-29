// src/com/emojipet/model/CatPet.java
package com.emojipet.model;

public class CatPet extends Pet {
    public CatPet(String name) {
        super(name);
    }

    @Override public String getSpeciesId() { return "cat"; }
    @Override public String getSpeciesName() { return "Cat"; }
    @Override public String getSpecialName() { return "Self-Groom"; }
    @Override public String getDescription() {
        return "Clean but easily bored (Hygiene x0.6, Fun x1.3). Special: Self-Groom (+35 Hygiene).";
    }

    @Override
    public double getSpeciesMultiplier(StatType t) {
        switch (t) {
            case HYGIENE: return 0.6;
            case FUN: return 1.3;
            default: return 1.0;
        }
    }

    @Override
    protected long getSpecialCooldownDurationMs() {
        return GameConfig.hoursToMillis(3.0);
    }

    @Override
    protected String doSpecial(Wallet w) {
        getStat(StatType.HYGIENE).increase(35.0);
        return name + " groomed itself clean! (+35 Hygiene)";
    }
}