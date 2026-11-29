package com.emojipet.model;

public class Wallet {
    private int coins;

    public Wallet(int initialCoins) {
        this.coins = Math.max(0, initialCoins);
    }

    public int getCoins() { return coins; }

    public void setCoins(int coins) {
        this.coins = Math.max(0, coins);
    }

    public void earn(int amount) {
        if (amount > 0) {
            this.coins += amount;
        }
    }

    public void spend(int amount) throws NotEnoughCoinsException {
        if (coins < amount) {
            int missing = amount - coins;
            throw new NotEnoughCoinsException("You need " + missing + " more coins.");
        }
        this.coins -= amount;
    }
}