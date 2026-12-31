package com.snellefiets.daycreatures.place;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedDataType;

import com.snellefiets.daycreatures.Defaults;
import com.snellefiets.daycreatures.world.Saved;

/** The places of all players, saved with the world in data/daycreaturesmc/homes.dat. */
public final class HomesData extends Saved {

    // Names in the saved world, they must never change
    private static final String PLAYERS = "Players";
    private static final String PLACES = "Places";
    private static final String ID_MOST = "UUIDMost";
    private static final String ID_LEAST = "UUIDLeast";
    private static final String X = "X";
    private static final String Z = "Z";
    private static final String SECONDS = "Seconds";
    private static final String AWAY = "Away";

    private static final SavedDataType<HomesData> TYPE = type("homes", HomesData::new);

    private final Map<UUID, Homes> players = new HashMap<>();

    public static HomesData of(Level world) {
        return of(world, TYPE);
    }

    public void second(UUID player, double x, double z) {
        players.computeIfAbsent(player, id -> new Homes())
            .second(x, z);
        setDirty();
    }

    /** Everybody's places, players who are not here included. */
    public Iterable<Homes> all() {
        return players.values();
    }

    /** The middle of every home as x and z. */
    public List<double[]> middles() {
        List<double[]> middles = new ArrayList<>();
        for (Homes homes : players.values()) {
            for (Homes.Place home : homes.homes(Defaults.HOME_MINUTES)) {
                middles.add(new double[] { home.x, home.z });
            }
        }
        return middles;
    }

    @Override
    protected void read(CompoundTag tag) {
        players.clear();
        ListTag list = tag.getListOrEmpty(PLAYERS);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag player = list.getCompoundOrEmpty(i);
            Homes homes = new Homes();
            ListTag places = player.getListOrEmpty(PLACES);
            for (int k = 0; k < places.size(); k++) {
                CompoundTag place = places.getCompoundOrEmpty(k);
                homes.places.add(
                    new Homes.Place(
                        place.getDoubleOr(X, 0),
                        place.getDoubleOr(Z, 0),
                        place.getIntOr(SECONDS, 0),
                        place.getIntOr(AWAY, 0)));
            }
            players.put(new UUID(player.getLongOr(ID_MOST, 0), player.getLongOr(ID_LEAST, 0)), homes);
        }
    }

    @Override
    protected void write(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Map.Entry<UUID, Homes> entry : players.entrySet()) {
            CompoundTag player = new CompoundTag();
            player.putLong(
                ID_MOST,
                entry.getKey()
                    .getMostSignificantBits());
            player.putLong(
                ID_LEAST,
                entry.getKey()
                    .getLeastSignificantBits());
            ListTag places = new ListTag();
            for (Homes.Place place : entry.getValue().places) {
                CompoundTag one = new CompoundTag();
                one.putDouble(X, place.x);
                one.putDouble(Z, place.z);
                one.putInt(SECONDS, place.seconds);
                one.putInt(AWAY, place.away);
                places.add(one);
            }
            player.put(PLACES, places);
            list.add(player);
        }
        tag.put(PLAYERS, list);
    }
}
