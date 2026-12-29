package com.snellefiets.daycraftingstation.storage;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.util.Constants.NBT;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daycraftingstation.DayCraftingStation;

/**
 * Which tab was last open at which station and which chest is the main chest. Is stored with the player, in the part of
 * their data that also survives death. It remembers where the chest stands, because its number changes with every new
 * chest. The names are part of the saved world.
 */
public final class StationMemory {

    private static final String STATIONS = "stations";
    private static final String DIMENSION = "dim";
    private static final String X = "x";
    private static final String Y = "y";
    private static final String Z = "z";
    private static final int MAX_STATIONS = 64;

    private StationMemory() {}

    /** The number of the remembered chest. If there is none left, {@link CombinedStorage#NONE}. */
    static int number(EntityPlayer player, int x, int y, int z, Choice choice, CombinedStorage.Part[] parts) {
        NBTTagList stations = stations(player);
        int i = indexOf(stations, player, x, y, z);
        if (i < 0) return CombinedStorage.NONE;
        byte[] remembered = stations.getCompoundTagAt(i)
            .getByteArray(choice.savedAs);
        if (remembered.length != Offset.BYTES) return CombinedStorage.NONE;
        return numberAt(Offset.fromBytes(remembered), parts);
    }

    private static int numberAt(Offset wanted, CombinedStorage.Part[] parts) {
        for (int number = 0; number < parts.length; number++) {
            for (Offset position : parts[number].positions) if (position.equals(wanted)) return number;
        }
        return CombinedStorage.NONE;
    }

    /** null = all together or no main chest. */
    public static void remember(EntityPlayer player, int x, int y, int z, Choice choice,
        @Nullable CombinedStorage.Part part) {
        NBTTagList stations = stations(player);
        int i = indexOf(stations, player, x, y, z);
        // The one that was changed last is always at the end
        NBTTagCompound station = i < 0 ? newStation(player, x, y, z) : (NBTTagCompound) stations.removeTag(i);
        if (part == null) {
            station.removeTag(choice.savedAs);
        } else {
            station.setByteArray(choice.savedAs, part.positions[0].toBytes());
        }
        stations.appendTag(station);
        while (stations.tagCount() > MAX_STATIONS) stations.removeTag(0);
        subTag(subTag(player.getEntityData(), EntityPlayer.PERSISTED_NBT_TAG), DayCraftingStation.MOD_ID)
            .setTag(STATIONS, stations);
    }

    private static NBTTagCompound newStation(EntityPlayer player, int x, int y, int z) {
        NBTTagCompound station = new NBTTagCompound();
        station.setInteger(DIMENSION, player.dimension);
        station.setInteger(X, x);
        station.setInteger(Y, y);
        station.setInteger(Z, z);
        return station;
    }

    private static NBTTagList stations(EntityPlayer player) {
        return player.getEntityData()
            .getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG)
            .getCompoundTag(DayCraftingStation.MOD_ID)
            .getTagList(STATIONS, NBT.TAG_COMPOUND);
    }

    /** -1 = nothing is remembered for this station. */
    private static int indexOf(NBTTagList stations, EntityPlayer player, int x, int y, int z) {
        for (int i = 0; i < stations.tagCount(); i++) {
            NBTTagCompound station = stations.getCompoundTagAt(i);
            boolean samePlace = station.getInteger(X) == x && station.getInteger(Y) == y && station.getInteger(Z) == z;
            if (samePlace && station.getInteger(DIMENSION) == player.dimension) return i;
        }
        return -1;
    }

    /** Creates it if it is missing. */
    private static NBTTagCompound subTag(NBTTagCompound data, String name) {
        NBTBase current = data.getTag(name);
        if (current instanceof NBTTagCompound subTag) return subTag;
        NBTTagCompound added = new NBTTagCompound();
        data.setTag(name, added);
        return added;
    }
}
