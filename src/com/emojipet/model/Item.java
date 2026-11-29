// src/com/emojipet/model/Item.java
package com.emojipet.model;

public abstract class Item {
    protected final String id;
    protected final String name;
    protected final String iconFile;
    protected final int price;

    protected Item(String id, String name, String iconFile, int price) {
        this.id = id;
        this.name = name;
        this.iconFile = iconFile;
        this.price = price;
    }

    public abstract void use(Pet p) throws InvalidActionException;
    public abstract String getEffectText();

    public String getId() { return id; }
    public String getName() { return name; }
    public String getIconFile() { return iconFile; }
    public int getPrice() { return price; }
}