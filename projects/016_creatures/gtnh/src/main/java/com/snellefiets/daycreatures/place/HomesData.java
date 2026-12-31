package com.snellefiets.daycreatures.place;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.storage.MapStorage;
import net.minecraftforge.common.util.Constants;

import com.snellefiets.daycreatures.HomesConfig;

/** The places of all players, saved with the world in data/daycreatures_homes.dat. */
public final class HomesData extends WorldSavedData {

    // Names in the saved world, they must never change
    private static final String PLAYERS = "Players";
    private static final String PLACES = "Places";
    private static final String ID_MOST = "UUIDMost";
    private static final String ID_LEAST = "UUIDLeast";
    private static final String X = "X";
    private static final String Z = "Z";
    private static final String SECONDS = "Seconds";
    private static final String AWAY = "Away";

    private static final String NAME = "daycreatures_homes";

    private final Map<UUID, Homes> players = new HashMap<>();

    /** Minecraft calls this when it loads the file. */
    public HomesData(String name) {
        super(name);
    }

    public static HomesData of(World world) {
        MapStorage storage = world.mapStorage;
        HomesData data = (HomesData) storage.loadData(HomesData.class, NAME);
        if (data == null) {
            data = new HomesData(NAME);
            storage.setData(NAME, data);
        }
        return data;
    }

    public void second(UUID player, double x, double z) {
        players.computeIfAbsent(player, id -> new Homes())
            .second(x, z);
        markDirty();
    }

    /** Everybody's places, players who are not here included. */
    public Iterable<Homes> all() {
        return players.values();
    }

    /** The middle of every home as x and z. */
    public List<double[]> middles() {
        List<double[]> middles = new ArrayList<>();
        for (Homes homes : players.values()) {
            for (Homes.Place home : homes.homes(HomesConfig.minutes)) {
                middles.add(new double[] { home.x, home.z });
            }
        }
        return middles;
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        players.clear();
        NBTTagList list = tag.getTagList(PLAYERS, Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound player = list.getCompoundTagAt(i);
            Homes homes = new Homes();
            NBTTagList places = player.getTagList(PLACES, Constants.NBT.TAG_COMPOUND);
            for (int k = 0; k < places.tagCount(); k++) {
                NBTTagCompound place = places.getCompoundTagAt(k);
                homes.places.add(
                    new Homes.Place(
                        place.getDouble(X),
                        place.getDouble(Z),
                        place.getInteger(SECONDS),
                        place.getInteger(AWAY)));
            }
            players.put(new UUID(player.getLong(ID_MOST), player.getLong(ID_LEAST)), homes);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        NBTTagList list = new NBTTagList();
        for (Map.Entry<UUID, Homes> entry : players.entrySet()) {
            NBTTagCompound player = new NBTTagCompound();
            player.setLong(
                ID_MOST,
                entry.getKey()
                    .getMostSignificantBits());
            player.setLong(
                ID_LEAST,
                entry.getKey()
                    .getLeastSignificantBits());
            NBTTagList places = new NBTTagList();
            for (Homes.Place place : entry.getValue().places) {
                NBTTagCompound one = new NBTTagCompound();
                one.setDouble(X, place.x);
                one.setDouble(Z, place.z);
                one.setInteger(SECONDS, place.seconds);
                one.setInteger(AWAY, place.away);
                places.appendTag(one);
            }
            player.setTag(PLACES, places);
            list.appendTag(player);
        }
        tag.setTag(PLAYERS, list);
    }
}
