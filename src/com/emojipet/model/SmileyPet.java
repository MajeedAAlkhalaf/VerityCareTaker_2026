// src/com/emojipet/model/SmileyPet.java
package com.emojipet.model;

public class SmileyPet extends Pet {
    public SmileyPet(String name) {
        super(name);
    }

    @Override public String getSpeciesId() { return "smiley"; }
    @Override public String getSpeciesName() { return "Smiley"; }
    @Override public String getSpecialName() { return "Big Smile"; }
    @Override public String getDescription() {
        return "Balanced and cheerful. All needs decay at normal speed. Special: Big Smile (+25 Fun).";
    }

    @Override
    public double getSpeciesMultiplier(StatType t) {
        return 1.0;
    }

    @Override
    protected long getSpecialCooldownDurationMs() {
        return GameConfig.hoursToMillis(2.0);
    }

    @Override
    protected String doSpecial(Wallet w) {
        getStat(StatType.FUN).increase(25.0);
        return name + " flashed a Big Smile! (+25 Fun)";
    }
}