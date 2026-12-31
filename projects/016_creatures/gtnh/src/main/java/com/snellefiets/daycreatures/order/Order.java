package com.snellefiets.daycreatures.order;

import java.util.Locale;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import com.snellefiets.daylib.api.control.Things;
import com.snellefiets.daylib.api.service.Args;

/** What somebody has told one animal to do. */
public final class Order {

    /** Every order there is, its name in lower case is the command. */
    public enum Kind {

        GO_TO("walks", 60, 0),
        STAY_NEAR("stays near a place", 120, 8),
        FOLLOW("follows somebody", 60, 3),
        FLEE("flees", 30, 32),
        LEAP("leaps", 10, 6),
        HUNT("hunts", 60, 0),
        REST("rests", 30, 0),
        EAT("eats", 15, 0),
        LOOK_AT("looks at somebody", 10, 0);

        /** What others see it do then. */
        public final String doing;
        private final int seconds;
        private final int blocks;

        Kind(String doing, int seconds, int blocks) {
            this.doing = doing;
            this.seconds = seconds;
            this.blocks = blocks;
        }

        public String command() {
            return name().toLowerCase(Locale.ROOT);
        }

        /** Then it is not over before the time is. */
        public boolean lasts() {
            return this == STAY_NEAR || this == FOLLOW || this == REST || this == EAT || this == LOOK_AT;
        }
    }

    // Names of the args
    public static final String X = "x";
    public static final String Z = "z";
    public static final String WHOM = "whom";
    public static final String FROM = "from";
    public static final String BLOCKS = "blocks";
    public static final String SECONDS = "seconds";
    public static final String PACE = "pace";
    public static final String RUN = "run";
    public static final String WAY = "way";
    public static final String OPEN = "open";

    private static final int SECOND = 20;

    public final Kind kind;
    /** As x and z, {@code null} if it is about somebody. */
    public final double[] place;
    /** {@code null} if it is about a place. */
    public final Entity other;
    public final int blocks;
    public final boolean hurries;
    /** To where there is most room, not just straight away. */
    public final boolean seeksRoom;
    public final int ticks;

    /** @throws IllegalArgumentException if nobody has the name that is in there */
    public Order(Kind kind, Args args, World world) {
        this.kind = kind;
        place = args.has(X) ? new double[] { args.whole(X) + 0.5, args.whole(Z) + 0.5 } : null;
        String somebody = args.has(WHOM) ? WHOM : FROM;
        other = args.has(somebody) ? find(world, args.text(somebody)) : null;
        blocks = args.has(BLOCKS) ? args.whole(BLOCKS) : kind.blocks;
        hurries = args.has(PACE) && args.text(PACE)
            .equals(RUN);
        seeksRoom = args.has(WAY) && args.text(WAY)
            .equals(OPEN);
        ticks = SECOND * (args.has(SECONDS) ? args.whole(SECONDS) : kind.seconds);
    }

    private static Entity find(World world, String thing) {
        Entity found = Things.find(world, thing);
        if (found == null) throw new IllegalArgumentException(thing + " is not here");
        return found;
    }

    /**
     * Whom it has to get away from. If the order does not say, that is the closest player.
     *
     * @throws IllegalArgumentException if there is nobody
     */
    public Entity enemyOf(Entity animal) {
        Entity enemy = other != null ? other : animal.worldObj.getClosestPlayerToEntity(animal, -1);
        if (enemy == null) throw new IllegalArgumentException("there is nobody to get away from");
        if (enemy == animal) throw new IllegalArgumentException("it cannot get away from itself");
        return enemy;
    }

    /** Where this is about right now, as x and z, {@code null} if it does not say. */
    public double[] goal() {
        if (place != null) return place;
        return other == null ? null : new double[] { other.posX, other.posZ };
    }
}
