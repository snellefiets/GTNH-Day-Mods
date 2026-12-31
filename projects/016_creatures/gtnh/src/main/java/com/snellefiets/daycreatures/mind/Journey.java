package com.snellefiets.daycreatures.mind;

/** A long way to a far point, from tree to tree. */
public final class Journey {

    /** What it is for. */
    public enum Purpose {
        /** It leaves its old home for good. */
        MOVE,
        /** To another one of its kind. */
        VISIT,
        /** Back to where it lives. */
        RETURN
    }

    /** Close enough, in blocks. */
    private static final double THERE = 12;
    private static final int LONGEST = 5 * 60 * 20;
    /** Whoever moved does not come back closer than this, in blocks. */
    private static final double NO_RETURN = 32;

    public final Purpose purpose;
    public final double x;
    public final double z;
    private final double startX;
    private final double startZ;
    private int ticks;

    /**
     * @param from where it starts, as x and z
     * @param to   where it leads, as x and z
     */
    public Journey(Purpose purpose, double[] from, double[] to) {
        this.purpose = purpose;
        startX = from[0];
        startZ = from[1];
        x = to[0];
        z = to[1];
    }

    /** Only the time it is really under way counts. */
    public void pass(int ticks) {
        this.ticks += ticks;
    }

    public double distance(double fromX, double fromZ) {
        return Math.sqrt((x - fromX) * (x - fromX) + (z - fromZ) * (z - fromZ));
    }

    /** Would it get back to where it does not live any more? */
    public boolean leadsBack(double fromX, double fromZ, double toX, double toZ) {
        if (purpose != Purpose.MOVE) return false;
        boolean gotAway = Math.hypot(fromX - startX, fromZ - startZ) >= NO_RETURN;
        return gotAway && Math.hypot(toX - startX, toZ - startZ) < NO_RETURN;
    }

    public boolean over(double fromX, double fromZ) {
        return ticks > LONGEST || isThere(fromX, fromZ);
    }

    public boolean isThere(double fromX, double fromZ) {
        return distance(fromX, fromZ) <= THERE;
    }
}
