package com.snellefiets.daycreatures.nut;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** All buried nuts of a world, and what becomes of them. */
public final class Nuts {

    /** An area reaches this far around a nut, in blocks. */
    public static final double AREA = 32;
    static final int MOST_IN_AREA = 2;
    static final int MOST_IN_WORLD = 1000;

    // On every Tick Day
    private static final float SPROUTS = 0.05F;
    private static final float FOUND = 0.25F;
    /** After so many Tick Days it has rotted away. */
    private static final int ROTTEN = 12;
    /** Whoever was away for so many rounds does not want to wait for all of them. */
    private static final int MOST_AT_ONCE = 20;
    private static final int NEVER = -1;

    private final List<Nut> nuts = new ArrayList<>();
    /** The last round it was looked after them. */
    int round = NEVER;

    public List<Nut> all() {
        return Collections.unmodifiableList(nuts);
    }

    /** Is there room for one more in this area? */
    public boolean hasRoom(double x, double z) {
        int there = 0;
        for (Nut nut : nuts) if (nut.distance(x, z) <= AREA) there++;
        return there < MOST_IN_AREA && nuts.size() < MOST_IN_WORLD;
    }

    public void bury(Nut nut) {
        nuts.add(nut);
    }

    /** Somebody has dug it up. @return was it still there? */
    public boolean remove(Nut nut) {
        return nuts.remove(nut);
    }

    /** The closest one in this area that is still fit to eat, {@code null} if there is none. */
    public Nut closest(double x, double z) {
        Nut best = null;
        for (Nut nut : nuts) {
            if (nut.sprouts || nut.distance(x, z) > AREA) continue;
            if (best == null || nut.distance(x, z) < best.distance(x, z)) best = nut;
        }
        return best;
    }

    /** Those that want to become a tree. */
    List<Nut> sprouting() {
        List<Nut> sprouting = new ArrayList<>();
        for (Nut nut : nuts) if (nut.sprouts) sprouting.add(nut);
        return sprouting;
    }

    /** @return has anything happened since the last time? */
    boolean reach(int now, Random random) {
        if (now == round) return false;
        int rounds = round == NEVER ? 0 : Math.min(MOST_AT_ONCE, now - round);
        for (int i = 0; i < rounds; i++) pass(random);
        round = now;
        return true;
    }

    /** One Tick Day: a few sprout, others are found by somebody, and the rest gets older. */
    private void pass(Random random) {
        nuts.removeIf(nut -> {
            // It waits until nobody is around, but where nobody ever comes again it would wait forever
            if (nut.sprouts) return ++nut.age > ROTTEN;
            float luck = random.nextFloat();
            if (luck < SPROUTS) {
                nut.sprouts = true;
                nut.age = 0;
                return false;
            }
            return luck < SPROUTS + FOUND || ++nut.age > ROTTEN;
        });
    }
}
