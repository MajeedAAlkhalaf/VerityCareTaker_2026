package com.emojipet.data;

import com.emojipet.model.SaveSlot;
import java.io.IOException;

public class SaveManager {
    public static void save(SaveSlot s) throws IOException {
        // Stub: Member 2 implements plain-text file saving
    }

    public static SaveSlot load(int slot) throws IOException {
        return null;
    }

    public static boolean exists(int slot) {
        return false;
    }

    public static void delete(int slot) {
    }
}