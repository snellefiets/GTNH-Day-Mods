package com.snellefiets.daycreatures.place;

import java.util.ArrayDeque;
import java.util.Deque;

/** The warnings somebody called in the last few seconds. Knows nothing about Minecraft. */
public final class Alarms {

    /** So far away one can hear them, in blocks. */
    private static final double REACH = 24;
    private static final int LASTS_TICKS = 6 * 20;
    /** Deer that leap off are gone in a moment. */
    private static final int BOLT_TICKS = 2 * 20;

    /** One call. */
    public static final class Alarm {

        private final double x;
        private final double z;
        /** Number of the animal it is about. */
        public final int danger;
        public final long time;
        private boolean isFirstHand;

        private Alarm(double x, double z, int danger, long time) {
            this.x = x;
            this.z = z;
            this.danger = danger;
            this.time = time;
        }

        /** The caller has seen it with its own eyes and does not only repeat what it heard. */
        public boolean isFirstHand() {
            return isFirstHand;
        }
    }

    /** The latest one first. */
    private final Deque<Alarm> alarms = new ArrayDeque<>();
    private final Deque<Alarm> bolts = new ArrayDeque<>();

    /** Somebody at this place has seen a hunter. */
    public void raise(double x, double z, int danger, long now) {
        Alarm alarm = new Alarm(x, z, danger, now);
        alarm.isFirstHand = true;
        alarms.addFirst(alarm);
    }

    /** Somebody at this place passes on what it heard. */
    public void repeat(double x, double z, Alarm heard, long now) {
        alarms.addFirst(new Alarm(x, z, heard.danger, now));
    }

    /** A deer at this place leaps off. That says more than any call. */
    public void bolt(double x, double z, int danger, long now) {
        bolts.addFirst(new Alarm(x, z, danger, now));
    }

    /** The latest call that can be heard at this place, {@code null} if it is quiet. */
    public Alarm heardAt(double x, double z, long now) {
        forget(alarms, now - LASTS_TICKS);
        return closeTo(x, z, alarms);
    }

    /** The latest deer that leapt off close to this place, {@code null} if there is none. */
    public Alarm boltAt(double x, double z, long now) {
        forget(bolts, now - BOLT_TICKS);
        return closeTo(x, z, bolts);
    }

    private static void forget(Deque<Alarm> all, long before) {
        while (!all.isEmpty() && all.peekLast().time < before) all.removeLast();
    }

    private static Alarm closeTo(double x, double z, Deque<Alarm> all) {
        for (Alarm one : all) if (Math.hypot(one.x - x, one.z - z) <= REACH) return one;
        return null;
    }
}
