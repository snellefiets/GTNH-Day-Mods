package com.snellefiets.daycreatures.nut;

/** A nut in the ground. */
public final class Nut {

    /** The cell above it. A seedling would stand there. */
    public final int x;
    public final int y;
    public final int z;
    public final Seedling seedling;
    /** How many Tick Days ago it was buried, or began to sprout. */
    int age;
    /** It is about to become a tree, as soon as nobody is around. */
    boolean sprouts;

    public Nut(int x, int y, int z, Seedling seedling) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.seedling = seedling;
    }

    public double distance(double toX, double toZ) {
        return Math.hypot(x + 0.5 - toX, z + 0.5 - toZ);
    }
}
