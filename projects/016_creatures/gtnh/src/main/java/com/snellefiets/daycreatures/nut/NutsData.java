package com.snellefiets.daycreatures.nut;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.storage.MapStorage;
import net.minecraftforge.common.util.Constants;

/** Saves the {@link Nuts} with the world, in data/daycreatures_nuts.dat. */
public final class NutsData extends WorldSavedData {

    // Names in the saved world, they must never change
    private static final String NAME = "daycreatures_nuts";
    private static final String ROUND = "Round";
    private static final String NUTS = "Nuts";
    private static final String X = "X";
    private static final String Y = "Y";
    private static final String Z = "Z";
    private static final String SEEDLING = "Seedling";
    private static final String METADATA = "Metadata";
    private static final String AGE = "Age";
    private static final String SPROUTS = "Sprouts";

    public final Nuts nuts = new Nuts();

    /** Minecraft calls this when it loads the file. */
    public NutsData(String name) {
        super(name);
    }

    public static NutsData of(World world) {
        MapStorage storage = world.mapStorage;
        NutsData data = (NutsData) storage.loadData(NutsData.class, NAME);
        if (data == null) {
            data = new NutsData(NAME);
            storage.setData(NAME, data);
        }
        return data;
    }

    public void bury(Nut nut) {
        nuts.bury(nut);
        markDirty();
    }

    /** @return was it still there? */
    public boolean remove(Nut nut) {
        boolean wasThere = nuts.remove(nut);
        if (wasThere) markDirty();
        return wasThere;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        nuts.round = tag.getInteger(ROUND);
        NBTTagList list = tag.getTagList(NUTS, Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < list.tagCount(); i++) nuts.bury(read(list.getCompoundTagAt(i)));
    }

    private static Nut read(NBTTagCompound tag) {
        Seedling seedling = new Seedling(tag.getString(SEEDLING), tag.getInteger(METADATA));
        Nut nut = new Nut(tag.getInteger(X), tag.getInteger(Y), tag.getInteger(Z), seedling);
        nut.age = tag.getInteger(AGE);
        nut.sprouts = tag.getBoolean(SPROUTS);
        return nut;
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        tag.setInteger(ROUND, nuts.round);
        NBTTagList list = new NBTTagList();
        for (Nut nut : nuts.all()) list.appendTag(write(nut));
        tag.setTag(NUTS, list);
    }

    private static NBTTagCompound write(Nut nut) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger(X, nut.x);
        tag.setInteger(Y, nut.y);
        tag.setInteger(Z, nut.z);
        tag.setString(SEEDLING, nut.seedling.name);
        tag.setInteger(METADATA, nut.seedling.metadata);
        tag.setInteger(AGE, nut.age);
        tag.setBoolean(SPROUTS, nut.sprouts);
        return tag;
    }
}
