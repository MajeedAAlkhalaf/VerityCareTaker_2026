package com.emojipet.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class Inventory {
    private final Map<String, Integer> counts = new LinkedHashMap<>();

    public void add(String itemId, int qty) {
        if (qty <= 0) return;
        counts.put(itemId, getCount(itemId) + qty);
    }

    public int getCount(String itemId) {
        return counts.getOrDefault(itemId, 0);
    }

    public void useItem(Item item, Pet pet) throws InvalidActionException {
        int current = getCount(item.getId());
        if (current <= 0) {
            throw new InvalidActionException("You have none.");
        }
        item.use(pet); // If this throws, the item is NOT consumed
        if (current == 1) {
            counts.remove(item.getId());
        } else {
            counts.put(item.getId(), current - 1);
        }
    }

    public Map<String, Integer> getAll() {
        return counts;
    }
}