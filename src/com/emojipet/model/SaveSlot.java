package com.emojipet.model;

public class SaveSlot {
    private final int slotNumber;
    private Pet pet;
    private Inventory inventory;
    private Wallet wallet;
    private long lastUpdateRealMillis;

    public SaveSlot(int slotNumber, Pet pet, Inventory inventory, Wallet wallet, long lastUpdateRealMillis) {
        this.slotNumber = slotNumber;
        this.pet = pet;
        this.inventory = inventory;
        this.wallet = wallet;
        this.lastUpdateRealMillis = lastUpdateRealMillis;
    }

    public static SaveSlot newGame(int slot, Pet pet) {
        Inventory inv = new Inventory();
        inv.add("apple", GameConfig.START_APPLES);
        Wallet w = new Wallet(GameConfig.START_COINS);
        return new SaveSlot(slot, pet, inv, w, System.currentTimeMillis());
    }

    public int getSlotNumber() { return slotNumber; }
    public Pet getPet() { return pet; }
    public void setPet(Pet pet) { this.pet = pet; }
    public Inventory getInventory() { return inventory; }
    public void setInventory(Inventory inventory) { this.inventory = inventory; }
    public Wallet getWallet() { return wallet; }
    public void setWallet(Wallet wallet) { this.wallet = wallet; }
    public long getLastUpdateRealMillis() { return lastUpdateRealMillis; }
    public void setLastUpdateRealMillis(long lastUpdateRealMillis) { this.lastUpdateRealMillis = lastUpdateRealMillis; }
}