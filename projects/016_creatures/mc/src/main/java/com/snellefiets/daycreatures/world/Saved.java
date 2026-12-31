package com.snellefiets.daycreatures.world;

import java.util.function.Consumer;
import java.util.function.Supplier;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import com.snellefiets.daycreatures.DayCreatures;

/** Something the world remembers in a file of its own. Whoever changes it calls {@link #setDirty}. */
public abstract class Saved extends SavedData {

    protected abstract void read(CompoundTag tag);

    protected abstract void write(CompoundTag tag);

    /** @param name the file in data/daycreaturesmc, it must never change */
    protected static <D extends Saved> SavedDataType<D> type(String name, Supplier<D> empty) {
        return new SavedDataType<>(
            DayCreatures.id(name),
            empty,
            CompoundTag.CODEC.xmap(tag -> filled(empty.get(), data -> data.read(tag)), Saved::tag),
            // Minecraft wants to know how old files are brought up to date. In ours this one finds nothing to do
            DataFixTypes.SAVED_DATA_RANDOM_SEQUENCES);
    }

    private static <D> D filled(D data, Consumer<D> fill) {
        fill.accept(data);
        return data;
    }

    private static CompoundTag tag(Saved data) {
        CompoundTag tag = new CompoundTag();
        data.write(tag);
        return tag;
    }

    protected static <D extends Saved> D of(Level world, SavedDataType<D> type) {
        return ((ServerLevel) world).getDataStorage()
            .computeIfAbsent(type);
    }
}
