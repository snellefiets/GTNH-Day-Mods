package com.snellefiets.daylib.api.service;

import java.util.UUID;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

/** Tells one save from another, even if both have the same name. A service keeps its memory by it. */
public final class WorldId extends WorldSavedData {

    /** Stored in saved worlds, it must never change. */
    private static final String ID = "id";

    private String id = UUID.randomUUID()
        .toString();

    /** Minecraft creates it by its name. */
    public WorldId(String name) {
        super(name);
    }

    /** @param name for your mod only, it is stored in the saved world and must never change */
    public static String of(World overworld, String name) {
        WorldId data = (WorldId) overworld.mapStorage.loadData(WorldId.class, name);
        if (data == null) {
            data = new WorldId(name);
            data.markDirty();
            overworld.mapStorage.setData(name, data);
        }
        return data.id;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        if (!tag.getString(ID)
            .isEmpty()) id = tag.getString(ID);
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        tag.setString(ID, id);
    }
}
