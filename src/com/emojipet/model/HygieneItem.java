// src/com/emojipet/model/HygieneItem.java
package com.emojipet.model;

public class HygieneItem extends Item {
    private final double hygieneGain;
    private final double funGain;

    public HygieneItem(String id, String name, String iconFile, int price, double hygieneGain, double funGain) {
        super(id, name, iconFile, price);
        this.hygieneGain = hygieneGain;
        this.funGain = funGain;
    }

    @Override
    public void use(Pet p) throws InvalidActionException {
        p.requireAwakeAndAlive();
        if (p.getStat(StatType.HYGIENE).getValue() >= 95.0) {
            throw new InvalidActionException(p.getName() + " is already clean!");
        }
        p.getStat(StatType.HYGIENE).increase(hygieneGain);
        if (funGain > 0) {
            p.getStat(StatType.FUN).increase(funGain);
        }
    }

    @Override
    public String getEffectText() {
        String hText = hygieneGain >= 100.0 ? "Hygiene to 100" : String.format("+%.0f Hygiene", hygieneGain);
        return funGain > 0 ? hText + String.format(", +%.0f Fun", funGain) : hText;
    }
}