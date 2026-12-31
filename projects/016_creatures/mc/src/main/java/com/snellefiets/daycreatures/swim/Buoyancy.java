package com.snellefiets.daycreatures.swim;

/** How high an animal lies in the water. */
public final class Buoyancy {

    /** From the surface down to its feet, in blocks. */
    public static final double DRAUGHT = 0.16;
    /** Up or down, in blocks per tick. */
    static final double FASTEST = 0.16;
    /** Each tick it covers this part of the way that is left. */
    private static final double SOFTLY = 0.35;

    private Buoyancy() {}

    /**
     * @param feet    how high they are now
     * @param surface how high the water stands
     * @param below   so deep it wants to be, 0 for the surface
     * @return how far it rises or sinks in this tick
     */
    public static double step(double feet, double surface, double below) {
        double way = surface - DRAUGHT - below - feet;
        return Math.max(-FASTEST, Math.min(FASTEST, way * SOFTLY));
    }
}
