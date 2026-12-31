package com.snellefiets.daycreatures.bird;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.mind.Member;
import com.snellefiets.daycreatures.place.Herd;
import com.snellefiets.daycreatures.place.Wildlife;
import com.snellefiets.daycreatures.seat.SeatAtlas;
import com.snellefiets.daycreatures.seat.WorldSeats;

/** What all birds of one world share. Server only, gone when the world is unloaded. */
public final class Aviary {

    /** So much room a bird needs for itself on a roof, in blocks. */
    private static final double ELBOW_ROOM = 0.8;

    private static final Map<Level, Aviary> WORLDS = new HashMap<>();

    public final Level world;
    public final Wildlife wildlife;
    public final WorldSeats look;
    public final SeatAtlas seats;
    private final Map<BirdKind, Herd> herds = new EnumMap<>(BirdKind.class);
    private boolean pathTaken;

    private Aviary(Level world) {
        this.world = world;
        wildlife = Wildlife.of(world);
        look = new WorldSeats(world, wildlife.look);
        seats = new SeatAtlas(look);
        herds.put(BirdKind.ROBIN, new Herd(EntityRobin.class));
        herds.put(BirdKind.BLUE_TIT, new Herd(EntityBlueTit.class));
        herds.put(BirdKind.CROW, wildlife.herd(Species.CROW));
        herds.put(BirdKind.OWL, wildlife.herd(Species.OWL));
    }

    public static Aviary of(Level world) {
        return WORLDS.computeIfAbsent(world, Aviary::new);
    }

    /** Only if a bird has been here, otherwise {@code null}. */
    static Aviary known(Level world) {
        return WORLDS.get(world);
    }

    static void forget(Level world) {
        WORLDS.remove(world);
    }

    void tick() {
        long now = world.getGameTime();
        pathTaken = false;
        seats.tick(now);
        if (now % Herd.EVERY_TICKS != 0) return;
        for (BirdKind kind : BirdKind.values()) {
            herd(kind).note(world, now, kind.distance());
        }
    }

    public Herd herd(BirdKind kind) {
        return herds.get(kind);
    }

    /** Does another bird of any kind sit there, or is it on its way? */
    boolean isTaken(Member one, double x, double z) {
        for (Herd herd : herds.values()) {
            for (Member other : herd.members()) {
                if (other != one && other.distanceToPlace(x, z) < ELBOW_ROOM) return true;
            }
        }
        return false;
    }

    /** The troop of wild birds of its kind close by, {@code null} if there is none with room for one more. */
    Troop company(EntityBird bird) {
        int around = bird.kind.distance();
        List<Troop> troops = new ArrayList<>();
        for (EntityBird other : world.getEntitiesOfClass(
            EntityBird.class,
            bird.getBoundingBox()
                .inflate(around))) {
            if (other.kind != bird.kind) continue;
            boolean isFree = other.isWild() && other.mind()
                .troop() != null;
            if (isFree) {
                troops.add(
                    other.mind()
                        .troop());
            }
        }
        for (Troop troop : troops) {
            if (troop.heading() == null && Collections.frequency(troops, troop) < bird.kind.maxTogether()) return troop;
        }
        return null;
    }

    /** Planning a flight is the most expensive thing a bird does. All of them together get one per tick. */
    boolean takePath() {
        if (pathTaken) return false;
        pathTaken = true;
        return true;
    }
}
