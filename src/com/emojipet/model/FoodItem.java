// src/com/emojipet/model/FoodItem.java
package com.emojipet.model;

public class FoodItem extends Item {
    private final double hungerGain;
    private final double funGain;

    public FoodItem(String id, String name, String iconFile, int price, double hungerGain, double funGain) {
        super(id, name, iconFile, price);
        this.hungerGain = hungerGain;
        this.funGain = funGain;
    }

    @Override
    public void use(Pet p) throws InvalidActionException {
        p.requireAwakeAndAlive();
        if (p.getStat(StatType.HUNGER).getValue() >= 95.0) {
            throw new InvalidActionException(p.getName() + " is not hungry!");
        }
        p.getStat(StatType.HUNGER).increase(hungerGain);
        if (funGain > 0) {
            p.getStat(StatType.FUN).increase(funGain);
        }
        p.getStat(StatType.BLADDER).decrease(GameConfig.SNACK_BLADDER_LOSS);
    }

    @Override
    public String getEffectText() {
        return funGain > 0
                ? String.format("+%.0f Hunger, +%.0f Fun", hungerGain, funGain)
                : String.format("+%.0f Hunger", hungerGain);
    }
}