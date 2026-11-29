// src/com/emojipet/data/SaveManager.java
package com.emojipet.data;

import com.emojipet.model.GameConfig;
import com.emojipet.model.Inventory;
import com.emojipet.model.Pet;
import com.emojipet.model.PetFactory;
import com.emojipet.model.SaveSlot;
import com.emojipet.model.StatType;
import com.emojipet.model.Wallet;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

// Saves every slot as a small text file (slot1.txt, slot2.txt, slot3.txt)
// with one "key=value" per line, inside the folder EmojiPetSaves in the user's home folder.
public class SaveManager {
    private static final File SAVE_DIR = new File(System.getProperty("user.home"), "EmojiPetSaves");

    public static void save(SaveSlot s) throws IOException {
        if (!SAVE_DIR.exists() && !SAVE_DIR.mkdirs()) {
            throw new IOException("Could not create the folder " + SAVE_DIR.getPath());
        }
        Pet pet = s.getPet();
        File target = fileFor(s.getSlotNumber());
        File temp = new File(SAVE_DIR, "slot" + s.getSlotNumber() + ".tmp");

        // write to a temporary file first so a crash can never leave a half-written save
        try (PrintWriter out = new PrintWriter(new FileWriter(temp))) {
            out.println("slot=" + s.getSlotNumber());
            out.println("species=" + pet.getSpeciesId());
            out.println("name=" + pet.getName());
            out.println("ageMillis=" + pet.getAgeMillis());
            for (StatType t : StatType.values()) {
                out.println(keyFor(t) + "=" + pet.getStat(t).getValue());
            }
            out.println("sleeping=" + pet.isSleeping());
            out.println("sick=" + pet.isSick());
            out.println("alive=" + pet.isAlive());
            out.println("causeOfDeath=" + (pet.getCauseOfDeath() == null ? "" : pet.getCauseOfDeath()));
            out.println("snackCooldown=" + pet.getSnackCooldownMs());
            out.println("specialCooldown=" + pet.getSpecialCooldownMs());
            out.println("petCooldown=" + pet.getPetCooldownMs());

            double[] dmg = pet.getDamageTaken();
            String damage = "";
            for (int i = 0; i < dmg.length; i++) {
                damage += (i == 0 ? "" : ",") + dmg[i];
            }
            out.println("damage=" + damage);

            out.println("coins=" + s.getWallet().getCoins());
            out.println("lastUpdate=" + s.getLastUpdateRealMillis());
            for (Map.Entry<String, Integer> e : s.getInventory().getAll().entrySet()) {
                out.println("item." + e.getKey() + "=" + e.getValue());
            }
            if (out.checkError()) {
                throw new IOException("Could not write " + temp.getPath());
            }
        }

        // replace the old save with the new one
        if (target.exists() && !target.delete()) {
            throw new IOException("Could not replace " + target.getPath());
        }
        if (!temp.renameTo(target)) {
            throw new IOException("Could not rename " + temp.getPath());
        }
    }

    // returns null when the slot is empty, throws IOException when the file is damaged
    public static SaveSlot load(int slot) throws IOException {
        File f = fileFor(slot);
        if (!f.exists()) {
            return null;
        }

        Map<String, String> data = new HashMap<String, String>();
        try (Scanner in = new Scanner(f)) {
            while (in.hasNextLine()) {
                String line = in.nextLine().trim();
                if (line.isEmpty() || !line.contains("=")) {
                    continue;
                }
                String[] parts = line.split("=", 2);
                data.put(parts[0].trim(), parts[1].trim());
            }
        }

        try {
            Pet pet = PetFactory.create(data.get("species"), data.getOrDefault("name", "Pet"));
            pet.setAgeMillis(getLong(data, "ageMillis", 0L));
            for (StatType t : StatType.values()) {
                pet.getStat(t).setValue(getDouble(data, keyFor(t), pet.getStat(t).getValue()));
            }
            pet.setSleeping(Boolean.parseBoolean(data.getOrDefault("sleeping", "false")));
            pet.setSick(Boolean.parseBoolean(data.getOrDefault("sick", "false")));
            pet.setAlive(Boolean.parseBoolean(data.getOrDefault("alive", "true")));
            String cause = data.getOrDefault("causeOfDeath", "");
            pet.setCauseOfDeath(cause.isEmpty() ? null : cause);
            pet.setCooldowns(getLong(data, "snackCooldown", 0L),
                    getLong(data, "specialCooldown", 0L),
                    getLong(data, "petCooldown", 0L));

            String damage = data.getOrDefault("damage", "");
            if (!damage.isEmpty()) {
                String[] parts = damage.split(",");
                double[] dmg = new double[parts.length];
                for (int i = 0; i < parts.length; i++) {
                    dmg[i] = Double.parseDouble(parts[i].trim());
                }
                pet.setDamageTaken(dmg);
            }

            Inventory inv = new Inventory();
            for (Map.Entry<String, String> e : data.entrySet()) {
                if (e.getKey().startsWith("item.")) {
                    inv.add(e.getKey().substring(5), Integer.parseInt(e.getValue()));
                }
            }

            Wallet wallet = new Wallet((int) getLong(data, "coins", GameConfig.START_COINS));
            long lastUpdate = getLong(data, "lastUpdate", System.currentTimeMillis());
            return new SaveSlot(slot, pet, inv, wallet, lastUpdate);
        } catch (IllegalArgumentException e) {
            // NumberFormatException is an IllegalArgumentException too, so this catches bad numbers
            // and unknown species
            throw new IOException("Save file " + f.getName() + " is damaged.");
        }
    }

    public static boolean exists(int slot) {
        return fileFor(slot).exists();
    }

    public static void delete(int slot) {
        File f = fileFor(slot);
        if (f.exists()) {
            f.delete();
        }
    }

    public static File getSaveFolder() {
        return SAVE_DIR;
    }

    private static File fileFor(int slot) {
        return new File(SAVE_DIR, "slot" + slot + ".txt");
    }

    private static String keyFor(StatType t) {
        return t.name().toLowerCase();
    }

    private static long getLong(Map<String, String> data, String key, long def) {
        String v = data.get(key);
        return (v == null || v.isEmpty()) ? def : Long.parseLong(v);
    }

    private static double getDouble(Map<String, String> data, String key, double def) {
        String v = data.get(key);
        return (v == null || v.isEmpty()) ? def : Double.parseDouble(v);
    }
}
