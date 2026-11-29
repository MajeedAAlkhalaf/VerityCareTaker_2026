package com.emojipet.model;

import java.util.ArrayList;
import java.util.List;

public abstract class Pet {
    protected String name;
    protected final Stat[] stats = new Stat[StatType.values().length];
    protected long ageMillis;
    protected boolean sleeping;
    protected boolean sick;
    protected boolean alive = true;
    protected String causeOfDeath;
    protected long snackCooldownMs;
    protected long specialCooldownMs;
    protected long petCooldownMs;
    protected final double[] damageTaken = new double[4]; // 0:HUNGER, 1:HYGIENE, 2:ENERGY, 3:FUN
    protected boolean stageChanged;
    protected final List<String> pendingMessages = new ArrayList<>();

    protected Pet(String name) {
        this.name = name;
        for (StatType t : StatType.values()) {
            double start = (t == StatType.HEALTH || t == StatType.ENERGY) ? 100.0 : 80.0;
            stats[t.ordinal()] = new Stat(t, start);
        }
    }

    public abstract String getSpeciesId();
    public abstract String getSpeciesName();
    public abstract String getSpecialName();
    public abstract String getDescription();
    public abstract double getSpeciesMultiplier(StatType t);
    protected abstract String doSpecial(Wallet w);
    protected abstract long getSpecialCooldownDurationMs();

    public void update(long gameMs) {
        if (!alive || gameMs <= 0) return;

        LifeStage beforeStage = getStage();

        // 1. Age & cooldowns
        ageMillis += gameMs;
        snackCooldownMs = Math.max(0L, snackCooldownMs - gameMs);
        specialCooldownMs = Math.max(0L, specialCooldownMs - gameMs);
        petCooldownMs = Math.max(0L, petCooldownMs - gameMs);

        double hours = gameMs / 3_600_000.0;
        double stageMult = getStage().getDecayMultiplier();

        // 2. Decay HUNGER, HYGIENE, FUN, BLADDER
        StatType[] decaying = { StatType.HUNGER, StatType.HYGIENE, StatType.FUN, StatType.BLADDER };
        for (StatType t : decaying) {
            double amount;
            if (sleeping && t == StatType.FUN) {
                amount = GameConfig.FUN_SLEEP_DECAY * getSpeciesMultiplier(t) * hours;
            } else {
                amount = t.getBaseDecayPerHour() * getSpeciesMultiplier(t) * hours;
                if (t == StatType.HUNGER) {
                    amount *= stageMult;
                }
                if (sleeping) {
                    amount *= GameConfig.SLEEP_DECAY_FACTOR;
                }
            }
            if (t == StatType.FUN && sick) {
                amount *= 2.0;
            }
            getStat(t).decrease(amount);
        }

        // 3. ENERGY (sleep gain vs awake decay)
        Stat energy = getStat(StatType.ENERGY);
        if (sleeping) {
            energy.increase(GameConfig.ENERGY_SLEEP_GAIN * hours);
            if (energy.getValue() >= GameConfig.STAT_MAX) {
                sleeping = false;
                pendingMessages.add(name + " woke up!");
            }
        } else {
            double energyLoss = StatType.ENERGY.getBaseDecayPerHour()
                    * getSpeciesMultiplier(StatType.ENERGY) * stageMult * hours;
            energy.decrease(energyLoss);
            if (energy.isEmpty()) {
                sleeping = true;
                pendingMessages.add(name + " collapsed from exhaustion!");
            }
        }

        // 4. BLADDER accident
        Stat bladder = getStat(StatType.BLADDER);
        if (bladder.isEmpty()) {
            bladder.setValue(GameConfig.STAT_MAX);
            getStat(StatType.HYGIENE).decrease(GameConfig.ACCIDENT_HYGIENE_LOSS);
            pendingMessages.add(name + " had an accident!");
        }

        // 5. HEALTH drain or regeneration
        Stat health = getStat(StatType.HEALTH);
        StatType[] vitalNeeds = { StatType.HUNGER, StatType.HYGIENE, StatType.ENERGY, StatType.FUN };
        boolean anyEmpty = false;
        boolean allAboveFifty = true;

        for (int i = 0; i < vitalNeeds.length; i++) {
            Stat s = getStat(vitalNeeds[i]);
            if (s.isEmpty()) {
                anyEmpty = true;
                double drain = GameConfig.HEALTH_DRAIN_PER_EMPTY_STAT * hours;
                if (vitalNeeds[i] == StatType.HUNGER) {
                    drain *= 2.0;
                }
                health.decrease(drain);
                damageTaken[i] += drain;
            }
            if (s.getValue() < 50.0) {
                allAboveFifty = false;
            }
        }

        if (!anyEmpty && allAboveFifty && !sick) {
            health.increase(GameConfig.HEALTH_REGEN * hours);
        }

        // 6. Sickness check
        if (health.getValue() < GameConfig.SICK_HEALTH && !sick) {
            sick = true;
            pendingMessages.add(name + " is sick! Buy medicine.");
        }

        // 7. Death check
        if (health.isEmpty()) {
            alive = false;
            sleeping = false;
            int maxIdx = 0;
            for (int i = 1; i < damageTaken.length; i++) {
                if (damageTaken[i] > damageTaken[maxIdx]) {
                    maxIdx = i;
                }
            }
            switch (maxIdx) {
                case 0: causeOfDeath = "starved"; break;
                case 1: causeOfDeath = "got ill from being dirty"; break;
                case 2: causeOfDeath = "died of exhaustion"; break;
                default: causeOfDeath = "died of loneliness"; break;
            }
            return;
        }

        // 8. Life stage growth check
        LifeStage afterStage = getStage();
        if (afterStage != beforeStage) {
            stageChanged = true;
            pendingMessages.add(name + " grew into a " + afterStage.name() + "!");
        }
    }

    public Mood getMood() {
        if (!alive) return Mood.DEAD;
        if (sleeping) return Mood.SLEEPING;
        if (sick) return Mood.SICK;

        StatType[] needs = { StatType.HUNGER, StatType.HYGIENE, StatType.ENERGY, StatType.FUN, StatType.BLADDER };
        StatType lowestType = null;
        double lowestVal = GameConfig.STAT_LOW;

        for (StatType t : needs) {
            double v = getStat(t).getValue();
            if (v < lowestVal) {
                lowestVal = v;
                lowestType = t;
            }
        }

        if (lowestType != null) {
            switch (lowestType) {
                case HUNGER: return Mood.HUNGRY;
                case HYGIENE: return Mood.DIRTY;
                case ENERGY: return Mood.TIRED;
                case FUN: return Mood.BORED;
                case BLADDER: return Mood.NEEDS_TOILET;
                default: break;
            }
        }

        boolean allHappy = true;
        for (StatType t : needs) {
            if (getStat(t).getValue() < GameConfig.HAPPY_THRESHOLD) {
                allHappy = false;
                break;
            }
        }
        return allHappy ? Mood.HAPPY : Mood.NEUTRAL;
    }

    public void requireAwakeAndAlive() throws InvalidActionException {
        if (!alive) {
            throw new InvalidActionException(name + " has passed away.");
        }
        if (sleeping) {
            throw new InvalidActionException("Shh, " + name + " is sleeping.");
        }
    }

    public boolean snack() throws InvalidActionException {
        requireAwakeAndAlive();
        if (snackCooldownMs > 0) {
            long mins = (long) Math.ceil(snackCooldownMs / 60_000.0);
            throw new InvalidActionException("Next snack in " + mins + " min.");
        }
        Stat hunger = getStat(StatType.HUNGER);
        if (hunger.getValue() >= 95.0) {
            throw new InvalidActionException(name + " is not hungry.");
        }
        boolean reward = hunger.getValue() < GameConfig.CARE_REWARD_THRESHOLD;
        hunger.increase(GameConfig.SNACK_GAIN);
        getStat(StatType.BLADDER).decrease(GameConfig.SNACK_BLADDER_LOSS);
        snackCooldownMs = GameConfig.SNACK_COOLDOWN_MS;
        return reward;
    }

    public boolean bathe() throws InvalidActionException {
        requireAwakeAndAlive();
        Stat hygiene = getStat(StatType.HYGIENE);
        if (hygiene.getValue() >= 95.0) {
            throw new InvalidActionException(name + " is already clean.");
        }
        boolean reward = hygiene.getValue() < GameConfig.CARE_REWARD_THRESHOLD;
        hygiene.increase(GameConfig.BATHE_GAIN);
        return reward;
    }

    public boolean play() throws InvalidActionException {
        requireAwakeAndAlive();
        Stat energy = getStat(StatType.ENERGY);
        if (energy.getValue() < GameConfig.STAT_CRITICAL) {
            throw new InvalidActionException(name + " is too tired to play.");
        }
        Stat fun = getStat(StatType.FUN);
        boolean reward = fun.getValue() < GameConfig.CARE_REWARD_THRESHOLD;
        fun.increase(GameConfig.PLAY_FUN);
        energy.decrease(GameConfig.PLAY_ENERGY_COST);
        getStat(StatType.HUNGER).decrease(GameConfig.PLAY_HUNGER_COST);
        return reward;
    }

    public boolean useToilet() throws InvalidActionException {
        requireAwakeAndAlive();
        Stat bladder = getStat(StatType.BLADDER);
        if (bladder.getValue() >= 90.0) {
            throw new InvalidActionException(name + " doesn't need to go.");
        }
        boolean reward = bladder.getValue() < GameConfig.CARE_REWARD_THRESHOLD;
        bladder.setValue(GameConfig.STAT_MAX);
        return reward;
    }

    public void goToSleep() throws InvalidActionException {
        requireAwakeAndAlive();
        if (getStat(StatType.ENERGY).getValue() >= 90.0) {
            throw new InvalidActionException(name + " is not sleepy.");
        }
        sleeping = true;
    }

    public void wakeUp() throws InvalidActionException {
        if (!alive) {
            throw new InvalidActionException(name + " has passed away.");
        }
        sleeping = false;
    }

    public void petPet() throws InvalidActionException {
        requireAwakeAndAlive();
        if (petCooldownMs > 0) {
            long secs = (long) Math.ceil(petCooldownMs / 1000.0);
            throw new InvalidActionException("Wait " + secs + "s to stroke again.");
        }
        getStat(StatType.FUN).increase(GameConfig.PET_FUN);
        petCooldownMs = GameConfig.PET_COOLDOWN_MS;
    }

    public String useSpecial(Wallet w) throws InvalidActionException {
        requireAwakeAndAlive();
        if (specialCooldownMs > 0) {
            long mins = (long) Math.ceil(specialCooldownMs / 60_000.0);
            throw new InvalidActionException(getSpecialName() + " ready in " + mins + " min.");
        }
        String msg = doSpecial(w);
        specialCooldownMs = getSpecialCooldownDurationMs();
        return msg;
    }

    public List<String> takeMessages() {
        List<String> copy = new ArrayList<>(pendingMessages);
        pendingMessages.clear();
        return copy;
    }

    public boolean consumeStageChanged() {
        boolean changed = stageChanged;
        stageChanged = false;
        return changed;
    }

    // Getters & Setters (including those required by SaveManager)
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Stat getStat(StatType t) { return stats[t.ordinal()]; }
    public LifeStage getStage() { return LifeStage.forAgeDays(getAgeDays()); }
    public double getAgeDays() { return ageMillis / 86_400_000.0; }
    public long getAgeMillis() { return ageMillis; }
    public void setAgeMillis(long ageMillis) { this.ageMillis = ageMillis; }
    public boolean isSleeping() { return sleeping; }
    public void setSleeping(boolean sleeping) { this.sleeping = sleeping; }
    public boolean isSick() { return sick; }
    public void setSick(boolean sick) { this.sick = sick; }
    public boolean isAlive() { return alive; }
    public void setAlive(boolean alive) { this.alive = alive; }
    public String getCauseOfDeath() { return causeOfDeath; }
    public void setCauseOfDeath(String causeOfDeath) { this.causeOfDeath = causeOfDeath; }
    public long getSnackCooldownMs() { return snackCooldownMs; }
    public long getSpecialCooldownMs() { return specialCooldownMs; }
    public long getPetCooldownMs() { return petCooldownMs; }

    public void setCooldowns(long snackMs, long specialMs, long petMs) {
        this.snackCooldownMs = Math.max(0L, snackMs);
        this.specialCooldownMs = Math.max(0L, specialMs);
        this.petCooldownMs = Math.max(0L, petMs);
    }

    public double[] getDamageTaken() { return damageTaken; }

    public void setDamageTaken(double[] dmg) {
        if (dmg != null && dmg.length == 4) {
            System.arraycopy(dmg, 0, this.damageTaken, 0, 4);
        }
    }
}