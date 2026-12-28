package com.snellefiets.daylib.player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.storage.MapStorage;
import net.minecraftforge.common.util.Constants;

import com.snellefiets.daylib.api.Stage;

/** How far every player has come and where they live, saved with the world in data/daylib_players.dat. */
public final class ProgressData extends WorldSavedData {

    // These names are part of every saved world, the ones in the file also of those from Day Camps up to 0.3.2
    private static final String NAME = "daylib_players";
    private static final String NBT_PLAYERS = "Players";
    private static final String NBT_ID_MOST = "UUIDMost";
    private static final String NBT_ID_LEAST = "UUIDLeast";
    private static final String NBT_STAGE = "Stage";
    private static final String NBT_PLACES = "Places";
    private static final String NBT_X = "X";
    private static final String NBT_Z = "Z";
    private static final String NBT_SECONDS = "Seconds";
    private static final String NBT_AWAY = "Away";

    private final Map<UUID, Homes> homes = new HashMap<>();
    private final Map<UUID, Stage> stages = new HashMap<>();

    /** Minecraft calls this when it loads the file. */
    public ProgressData(String name) {
        super(name);
    }

    /** Only for whoever has something to remember. Afterwards there is a file. */
    public static ProgressData of(MapStorage storage) {
        ProgressData data = find(storage);
        if (data == null) {
            data = new ProgressData(NAME);
            storage.setData(NAME, data);
        }
        return data;
    }

    /** null = nothing is known about anybody. */
    public static ProgressData find(MapStorage storage) {
        return (ProgressData) storage.loadData(ProgressData.class, NAME);
    }

    public Homes homes(UUID player) {
        return homes.computeIfAbsent(player, id -> new Homes());
    }

    /** Everybody's homes count, those of players who are not here included. */
    public boolean isHomeWithin(double distance, double x, double z) {
        for (Homes one : homes.values()) if (one.isHomeWithin(distance, x, z)) return true;
        return false;
    }

    public Stage stage(UUID player) {
        return stages.getOrDefault(player, Stage.STONE);
    }

    /** Never goes down again. */
    public void reached(UUID player, Stage stage) {
        if (!stage.isAbove(stage(player))) return;
        stages.put(player, stage);
        // Only whoever has homes is saved
        homes(player);
        markDirty();
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        homes.clear();
        stages.clear();
        merge(tag);
    }

    /** Adds what somebody else has remembered. The higher stage and the longer time at a place win. */
    public void merge(NBTTagCompound tag) {
        NBTTagList list = tag.getTagList(NBT_PLAYERS, Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound player = list.getCompoundTagAt(i);
            UUID id = new UUID(player.getLong(NBT_ID_MOST), player.getLong(NBT_ID_LEAST));
            reached(id, Stage.named(player.getString(NBT_STAGE)));
            NBTTagList places = player.getTagList(NBT_PLACES, Constants.NBT.TAG_COMPOUND);
            for (int k = 0; k < places.tagCount(); k++) homes(id).merge(place(places.getCompoundTagAt(k)));
        }
        markDirty();
    }

    private static Homes.Place place(NBTTagCompound tag) {
        return new Homes.Place(
            tag.getDouble(NBT_X),
            tag.getDouble(NBT_Z),
            tag.getInteger(NBT_SECONDS),
            tag.getInteger(NBT_AWAY));
    }

    /** Everybody who has played has homes, so they are the list of players. */
    @Override
    public void writeToNBT(NBTTagCompound tag) {
        NBTTagList list = new NBTTagList();
        for (Map.Entry<UUID, Homes> entry : homes.entrySet()) {
            UUID id = entry.getKey();
            NBTTagCompound player = new NBTTagCompound();
            player.setLong(NBT_ID_MOST, id.getMostSignificantBits());
            player.setLong(NBT_ID_LEAST, id.getLeastSignificantBits());
            player.setString(NBT_STAGE, stage(id).name());
            NBTTagList places = new NBTTagList();
            for (Homes.Place place : entry.getValue().places) places.appendTag(tag(place));
            player.setTag(NBT_PLACES, places);
            list.appendTag(player);
        }
        tag.setTag(NBT_PLAYERS, list);
    }

    private static NBTTagCompound tag(Homes.Place place) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setDouble(NBT_X, place.x);
        tag.setDouble(NBT_Z, place.z);
        tag.setInteger(NBT_SECONDS, place.seconds);
        tag.setInteger(NBT_AWAY, place.away);
        return tag;
    }
}
