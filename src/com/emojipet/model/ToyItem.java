// src/com/emojipet/model/ToyItem.java
package com.emojipet.model;

public class ToyItem extends Item {
    private final double funGain;
    private final double energyCost;

    public ToyItem(String id, String name, String iconFile, int price, double funGain, double energyCost) {
        super(id, name, iconFile, price);
        this.funGain = funGain;
        this.energyCost = energyCost;
    }

    @Override
    public void use(Pet p) throws InvalidActionException {
        p.requireAwakeAndAlive();
        if (p.getStat(StatType.ENERGY).getValue() < energyCost) {
            throw new InvalidActionException(p.getName() + " is too tired to play!");
        }
        p.getStat(StatType.FUN).increase(funGain);
        p.getStat(StatType.ENERGY).decrease(energyCost);
    }

    @Override
    public String getEffectText() {
        return String.format("+%.0f Fun, -%.0f Energy", funGain, energyCost);
    }
}