package com.emojipet.engine;

import com.emojipet.data.SaveManager;
import com.emojipet.model.*;
import java.io.IOException;

public class GameController {
    private final SaveSlot slot;
    private GameListener listener;
    private final GameClock clock;
    private final Shop shop;
    private long coinTimerGameMs;
    private long autosaveTimerMs;

    public GameController(SaveSlot slot) {
        this.slot = slot;
        this.clock = new GameClock(this);
        this.shop = new Shop();
    }

    public void setListener(GameListener listener) {
        this.listener = listener;
    }

    public void startSession() {
        Pet pet = slot.getPet();
        long now = System.currentTimeMillis();
        long elapsed = now - slot.getLastUpdateRealMillis();
        TimeSimulator.simulate(pet, elapsed);
        slot.setLastUpdateRealMillis(now);

        flushPetEvents(pet);

        if (!pet.isAlive()) {
            save();
            if (listener != null) listener.onPetDied(pet);
            return;
        }

        if (listener != null) listener.onRefresh();
        clock.start();
    }

    public void tick() {
        Pet pet = slot.getPet();
        if (!pet.isAlive()) {
            clock.stop();
            return;
        }

        long now = System.currentTimeMillis();
        long realElapsed = Math.max(0L, now - slot.getLastUpdateRealMillis());
        slot.setLastUpdateRealMillis(now);

        TimeSimulator.simulate(pet, realElapsed);

        // Active play coin reward: +1 coin every 10 game minutes if awake & all 5 needs >= 30
        long gameElapsed = TimeSimulator.toGameMillis(realElapsed);
        coinTimerGameMs += gameElapsed;
        long coinIntervalMs = GameConfig.COIN_INTERVAL_MIN * 60_000L;
        while (coinTimerGameMs >= coinIntervalMs) {
            coinTimerGameMs -= coinIntervalMs;
            if (pet.isAlive() && !pet.isSleeping() && allNeedsAboveLow(pet)) {
                slot.getWallet().earn(1);
            }
        }

        flushPetEvents(pet);

        if (!pet.isAlive()) {
            clock.stop();
            save();
            if (listener != null) listener.onPetDied(pet);
            return;
        }

        // Autosave every AUTOSAVE_SECONDS real seconds
        autosaveTimerMs += realElapsed;
        if (autosaveTimerMs >= GameConfig.AUTOSAVE_SECONDS * 1000L) {
            autosaveTimerMs = 0L;
            save();
        }

        if (listener != null) listener.onRefresh();
    }

    private boolean allNeedsAboveLow(Pet pet) {
        StatType[] needs = { StatType.HUNGER, StatType.HYGIENE, StatType.ENERGY, StatType.FUN, StatType.BLADDER };
        for (StatType t : needs) {
            if (pet.getStat(t).getValue() < GameConfig.STAT_LOW) {
                return false;
            }
        }
        return true;
    }

    private void flushPetEvents(Pet pet) {
        for (String msg : pet.takeMessages()) {
            if (listener != null) listener.onMessage(msg);
        }
        if (pet.consumeStageChanged()) {
            slot.getWallet().earn(GameConfig.GROW_UP_REWARD);
        }
    }

    public void doSnack() {
        try {
            if (slot.getPet().snack()) {
                slot.getWallet().earn(GameConfig.CARE_REWARD);
            }
            notifyMessage(slot.getPet().getName() + " enjoyed a snack!");
        } catch (InvalidActionException e) {
            notifyMessage(e.getMessage());
        }
        notifyRefresh();
    }

    public void doBathe() {
        try {
            if (slot.getPet().bathe()) {
                slot.getWallet().earn(GameConfig.CARE_REWARD);
            }
            notifyMessage(slot.getPet().getName() + " is squeaky clean!");
        } catch (InvalidActionException e) {
            notifyMessage(e.getMessage());
        }
        notifyRefresh();
    }

    public void doPlay() {
        try {
            if (slot.getPet().play()) {
                slot.getWallet().earn(GameConfig.CARE_REWARD);
            }
            notifyMessage(slot.getPet().getName() + " had fun playing!");
        } catch (InvalidActionException e) {
            notifyMessage(e.getMessage());
        }
        notifyRefresh();
    }

    public void doToilet() {
        try {
            if (slot.getPet().useToilet()) {
                slot.getWallet().earn(GameConfig.CARE_REWARD);
            }
            notifyMessage(slot.getPet().getName() + " feels much better!");
        } catch (InvalidActionException e) {
            notifyMessage(e.getMessage());
        }
        notifyRefresh();
    }

    public void doSleepToggle() {
        Pet pet = slot.getPet();
        try {
            if (pet.isSleeping()) {
                pet.wakeUp();
                notifyMessage(pet.getName() + " woke up!");
            } else {
                pet.goToSleep();
                notifyMessage(pet.getName() + " went to sleep.");
            }
        } catch (InvalidActionException e) {
            notifyMessage(e.getMessage());
        }
        notifyRefresh();
    }

    public void doPet() {
        try {
            slot.getPet().petPet();
            notifyMessage("You stroked " + slot.getPet().getName() + " (+3 Fun).");
        } catch (InvalidActionException e) {
            notifyMessage(e.getMessage());
        }
        notifyRefresh();
    }

    public void doSpecial() {
        try {
            String msg = slot.getPet().useSpecial(slot.getWallet());
            notifyMessage(msg);
        } catch (InvalidActionException e) {
            notifyMessage(e.getMessage());
        }
        notifyRefresh();
    }

    public void useItem(Item item) {
        if (item == null) return;
        try {
            slot.getInventory().useItem(item, slot.getPet());
            save();
            notifyMessage("Used " + item.getName() + " on " + slot.getPet().getName() + ".");
        } catch (InvalidActionException e) {
            notifyMessage(e.getMessage());
        }
        notifyRefresh();
    }

    public void buy(Item item) {
        if (item == null) return;
        try {
            shop.buy(item, slot.getWallet(), slot.getInventory());
            save();
            notifyMessage("Bought " + item.getName() + "!");
        } catch (NotEnoughCoinsException e) {
            notifyMessage(e.getMessage());
        }
        notifyRefresh();
    }

    public void endSession() {
        clock.stop();
        save();
    }

    public void save() {
        try {
            SaveManager.save(slot);
        } catch (IOException e) {
            notifyMessage("Failed to save game: " + e.getMessage());
        }
    }

    private void notifyMessage(String msg) {
        if (listener != null) listener.onMessage(msg);
    }

    private void notifyRefresh() {
        if (listener != null) listener.onRefresh();
    }

    public SaveSlot getSlot() { return slot; }
    public Shop getShop() { return shop; }
}