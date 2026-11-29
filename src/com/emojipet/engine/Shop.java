package com.emojipet.engine;

import com.emojipet.model.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Shop {
    private final Map<String, List<Item>> categories = new LinkedHashMap<>();
    private final List<Item> catalogue = new ArrayList<>();

    public Shop() {
        addItem("Food", new FoodItem("apple", "Apple", "apple.png", 5, 15, 0));
        addItem("Food", new FoodItem("sandwich", "Sandwich", "sandwich.png", 12, 35, 0));
        addItem("Food", new FoodItem("cake", "Cake", "cake.png", 20, 25, 15));

        addItem("Care", new HygieneItem("soap", "Soap", "soap.png", 8, 60, 0));
        addItem("Care", new HygieneItem("bubble_bath", "Bubble Bath", "bubble_bath.png", 15, 100, 10));

        addItem("Toys", new ToyItem("ball", "Ball", "ball.png", 10, 30, 10));
        addItem("Toys", new ToyItem("video_game", "Video Game", "video_game.png", 25, 50, 15));

        addItem("Health", new HealthItem("medicine", "Medicine", "medicine.png", 30, 25, 0, true));
        addItem("Health", new HealthItem("energy_drink", "Energy Drink", "energy_drink.png", 15, -5, 40, false));
    }

    private void addItem(String category, Item item) {
        categories.computeIfAbsent(category, k -> new ArrayList<>()).add(item);
        catalogue.add(item);
    }

    public List<Item> getCatalogue() {
        return catalogue;
    }

    public List<Item> getByCategory(String cat) {
        return categories.getOrDefault(cat, new ArrayList<>());
    }

    public Item findById(String id) {
        for (Item item : catalogue) {
            if (item.getId().equals(id)) {
                return item;
            }
        }
        return null;
    }

    public void buy(Item item, Wallet w, Inventory inv) throws NotEnoughCoinsException {
        w.spend(item.getPrice());
        inv.add(item.getId(), 1);
    }
}