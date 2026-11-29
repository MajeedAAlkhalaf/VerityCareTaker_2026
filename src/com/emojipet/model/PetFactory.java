// src/com/emojipet/model/PetFactory.java
package com.emojipet.model;

public class PetFactory {
    public static Pet create(String speciesId, String name) {
        if (speciesId == null) {
            throw new IllegalArgumentException("Species ID cannot be null");
        }
        switch (speciesId.toLowerCase()) {
            case "smiley": return new SmileyPet(name);
            case "cat": return new CatPet(name);
            case "devil": return new DevilPet(name);
            default: throw new IllegalArgumentException("Unknown species: " + speciesId);
        }
    }

    public static String[] getSpeciesIds() {
        return new String[] { "smiley", "cat", "devil" };
    }
}