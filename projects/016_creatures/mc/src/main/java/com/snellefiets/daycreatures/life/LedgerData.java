package com.snellefiets.daycreatures.life;

import java.util.Locale;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedDataType;

import com.snellefiets.daycreatures.world.Saved;

/** Saves the {@link Ledger} with the world, in data/daycreaturesmc/life.dat. */
public final class LedgerData extends Saved {

    // Names in the saved world, they must never change
    private static final String ROUND = "Round";
    private static final String ANIMALS = "Animals";
    private static final String HABITATS = "Woods";
    private static final String X = "X";
    private static final String Z = "Z";
    private static final String TREES = "Trees";
    private static final String GRASS = "Grass";
    private static final String WATER = "Water";
    private static final String SEEN = "Seen";
    private static final String FIRST = "First";

    private static final SavedDataType<LedgerData> TYPE = type("life", LedgerData::new);
    /** For squirrels only this. Each later species has its name behind it. */
    private static final String FOUND = "Found";

    public final Ledger ledger = new Ledger();

    public static LedgerData of(Level world) {
        return of(world, TYPE);
    }

    @Override
    protected void read(CompoundTag tag) {
        ledger.round = tag.getIntOr(ROUND, 0);
        ListTag animals = tag.getListOrEmpty(ANIMALS);
        for (int i = 0; i < animals.size(); i++) ledger.add(Remembered.read(animals.getCompoundOrEmpty(i)));
        ListTag habitats = tag.getListOrEmpty(HABITATS);
        for (int i = 0; i < habitats.size(); i++) ledger.add(habitat(habitats.getCompoundOrEmpty(i)));
    }

    private static Habitat habitat(CompoundTag tag) {
        Habitat one = new Habitat(
            tag.getIntOr(X, 0),
            tag.getIntOr(Z, 0),
            tag.getIntOr(TREES, 0),
            tag.getLongOr(SEEN, 0));
        one.first = tag.getBooleanOr(FIRST, false);
        one.round = tag.getIntOr(ROUND, 0);
        if (tag.contains(GRASS)) one.grass = tag.getFloatOr(GRASS, 0);
        if (tag.contains(WATER)) one.water = tag.getFloatOr(WATER, 0);
        for (Food food : Food.values()) if (tag.contains(food.key)) one.setLevel(food, tag.getFloatOr(food.key, 0));
        for (Species species : Species.values()) {
            if (tag.contains(found(species))) one.setFound(species, tag.getLongOr(found(species), 0));
        }
        return one;
    }

    private static String found(Species species) {
        if (species == Species.SQUIRREL) return FOUND;
        return FOUND + species.name.substring(0, 1)
            .toUpperCase(Locale.ROOT) + species.name.substring(1);
    }

    @Override
    protected void write(CompoundTag tag) {
        tag.putInt(ROUND, ledger.round);
        ListTag animals = new ListTag();
        for (Remembered one : ledger.animals()) animals.add(one.write());
        tag.put(ANIMALS, animals);
        ListTag habitats = new ListTag();
        for (Habitat one : ledger.habitats()) habitats.add(write(one));
        tag.put(HABITATS, habitats);
    }

    private static CompoundTag write(Habitat one) {
        CompoundTag tag = new CompoundTag();
        tag.putInt(X, one.x);
        tag.putInt(Z, one.z);
        tag.putInt(TREES, one.trees);
        tag.putLong(SEEN, one.seen);
        tag.putBoolean(FIRST, one.first);
        tag.putInt(ROUND, one.round);
        if (one.grass != Habitat.UNKNOWN) tag.putFloat(GRASS, one.grass);
        if (one.water != Habitat.UNKNOWN) tag.putFloat(WATER, one.water);
        for (Food food : Food.values()) tag.putFloat(food.key, one.level(food));
        for (Species species : Species.values()) {
            Long found = one.found(species);
            if (found != null) tag.putLong(found(species), found);
        }
        return tag;
    }
}
