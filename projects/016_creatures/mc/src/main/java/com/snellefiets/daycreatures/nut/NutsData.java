package com.snellefiets.daycreatures.nut;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedDataType;

import com.snellefiets.daycreatures.world.Saved;

/** Saves the {@link Nuts} with the world, in data/daycreaturesmc/nuts.dat. */
public final class NutsData extends Saved {

    // Names in the saved world, they must never change
    private static final SavedDataType<NutsData> TYPE = type("nuts", NutsData::new);
    private static final String ROUND = "Round";
    private static final String NUTS = "Nuts";
    private static final String X = "X";
    private static final String Y = "Y";
    private static final String Z = "Z";
    private static final String SEEDLING = "Seedling";
    private static final String AGE = "Age";
    private static final String SPROUTS = "Sprouts";

    public final Nuts nuts = new Nuts();

    public static NutsData of(Level world) {
        return of(world, TYPE);
    }

    public void bury(Nut nut) {
        nuts.bury(nut);
        setDirty();
    }

    /** @return was it still there? */
    public boolean remove(Nut nut) {
        boolean wasThere = nuts.remove(nut);
        if (wasThere) setDirty();
        return wasThere;
    }

    @Override
    protected void read(CompoundTag tag) {
        nuts.round = tag.getIntOr(ROUND, 0);
        ListTag list = tag.getListOrEmpty(NUTS);
        for (int i = 0; i < list.size(); i++) nuts.bury(nut(list.getCompoundOrEmpty(i)));
    }

    private static Nut nut(CompoundTag tag) {
        Seedling seedling = new Seedling(tag.getStringOr(SEEDLING, ""));
        Nut nut = new Nut(tag.getIntOr(X, 0), tag.getIntOr(Y, 0), tag.getIntOr(Z, 0), seedling);
        nut.age = tag.getIntOr(AGE, 0);
        nut.sprouts = tag.getBooleanOr(SPROUTS, false);
        return nut;
    }

    @Override
    protected void write(CompoundTag tag) {
        tag.putInt(ROUND, nuts.round);
        ListTag list = new ListTag();
        for (Nut nut : nuts.all()) list.add(write(nut));
        tag.put(NUTS, list);
    }

    private static CompoundTag write(Nut nut) {
        CompoundTag tag = new CompoundTag();
        tag.putInt(X, nut.x);
        tag.putInt(Y, nut.y);
        tag.putInt(Z, nut.z);
        tag.putString(SEEDLING, nut.seedling.name);
        tag.putInt(AGE, nut.age);
        tag.putBoolean(SPROUTS, nut.sprouts);
        return tag;
    }
}
