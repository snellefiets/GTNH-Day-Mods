package com.snellefiets.daycreatures.life;

import java.util.Locale;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.ThreadedFileIOBase;
import net.minecraftforge.common.util.Constants;

/** Saves the {@link Ledger} with the world, in data/daycreatures_life.dat. */
public final class LedgerData extends WorldSavedData {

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

    /** Minecraft reads its files from this name. */
    private static final String CONTENT = "data";
    private static final String NAME = "daycreatures_life";
    /** For squirrels only this. Each later species has its name behind it. */
    private static final String FOUND = "Found";

    public final Ledger ledger = new Ledger();

    /** Minecraft calls this when it loads the file. */
    public LedgerData(String name) {
        super(name);
    }

    public static LedgerData of(World world) {
        MapStorage storage = world.mapStorage;
        LedgerData data = (LedgerData) storage.loadData(LedgerData.class, NAME);
        if (data == null) {
            data = new LedgerData(NAME);
            storage.setData(NAME, data);
        }
        return data;
    }

    /** Minecraft would write all of it in the middle of a tick. {@link #save} is quicker. */
    @Override
    public boolean isDirty() {
        return false;
    }

    /** Call whenever the world is saved. */
    public static void save(World world) {
        LedgerData data = of(world);
        if (!data.hasChanged()) return;
        data.setDirty(false);
        NBTTagCompound tag = new NBTTagCompound();
        data.writeToNBT(tag);
        NBTTagCompound content = new NBTTagCompound();
        content.setTag(CONTENT, tag);
        ThreadedFileIOBase.threadedIOInstance.queueIO(
            new LedgerFile(
                world.getSaveHandler()
                    .getMapFileFromName(NAME),
                content));
    }

    private boolean hasChanged() {
        return super.isDirty();
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        ledger.round = tag.getInteger(ROUND);
        NBTTagList animals = tag.getTagList(ANIMALS, Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < animals.tagCount(); i++) ledger.add(Remembered.read(animals.getCompoundTagAt(i)));
        // In the first versions all of them were woods
        NBTTagList habitats = tag.getTagList(HABITATS, Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < habitats.tagCount(); i++) ledger.add(read(habitats.getCompoundTagAt(i), ledger.round));
    }

    /** @param round the current one, for areas from a time without food */
    private static Habitat read(NBTTagCompound tag, int round) {
        Habitat one = new Habitat(tag.getInteger(X), tag.getInteger(Z), tag.getInteger(TREES), tag.getLong(SEEN));
        one.first = tag.getBoolean(FIRST);
        one.round = tag.hasKey(ROUND) ? tag.getInteger(ROUND) : round;
        if (tag.hasKey(GRASS)) one.grass = tag.getFloat(GRASS);
        if (tag.hasKey(WATER)) one.water = tag.getFloat(WATER);
        for (Food food : Food.values()) if (tag.hasKey(food.key)) one.setLevel(food, tag.getFloat(food.key));
        for (Species species : Species.values()) {
            if (tag.hasKey(found(species))) one.setFound(species, tag.getLong(found(species)));
        }
        return one;
    }

    private static String found(Species species) {
        if (species == Species.SQUIRREL) return FOUND;
        return FOUND + species.name.substring(0, 1)
            .toUpperCase(Locale.ROOT) + species.name.substring(1);
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        tag.setInteger(ROUND, ledger.round);
        NBTTagList animals = new NBTTagList();
        for (Remembered one : ledger.animals()) animals.appendTag(one.write());
        tag.setTag(ANIMALS, animals);
        NBTTagList habitats = new NBTTagList();
        for (Habitat one : ledger.habitats()) habitats.appendTag(write(one));
        tag.setTag(HABITATS, habitats);
    }

    private static NBTTagCompound write(Habitat one) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger(X, one.x);
        tag.setInteger(Z, one.z);
        tag.setInteger(TREES, one.trees);
        tag.setLong(SEEN, one.seen);
        tag.setBoolean(FIRST, one.first);
        tag.setInteger(ROUND, one.round);
        if (one.grass != Habitat.UNKNOWN) tag.setFloat(GRASS, one.grass);
        if (one.water != Habitat.UNKNOWN) tag.setFloat(WATER, one.water);
        for (Food food : Food.values()) tag.setFloat(food.key, one.level(food));
        for (Species species : Species.values()) {
            Long found = one.found(species);
            if (found != null) tag.setLong(found(species), found);
        }
        return tag;
    }
}
