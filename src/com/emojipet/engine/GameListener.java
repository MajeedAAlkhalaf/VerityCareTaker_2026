// src/com/emojipet/engine/GameListener.java
package com.emojipet.engine;

import com.emojipet.model.Pet;

public interface GameListener {
    void onRefresh();
    void onMessage(String text);
    void onPetDied(Pet pet);
}