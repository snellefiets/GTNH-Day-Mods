package com.snellefiets.daycreatures.life;

/**
 * A square piece of the world, only there to share out the work. No animal knows about it: whoever decides something
 * looks across its borders too.
 */
final class Sector {

    /** In blocks. */
    static final int SIZE = 128;

    final int x;
    final int z;

    Sector(int x, int z) {
        this.x = x;
        this.z = z;
    }

    static Sector at(double x, double z) {
        return new Sector(index(x), index(z));
    }

    static int index(double block) {
        return Math.floorDiv((int) Math.floor(block), SIZE);
    }

    /** From this point to its closest edge, 0 inside. */
    double distance(double fromX, double fromZ) {
        return Math.hypot(gap(fromX, x), gap(fromZ, z));
    }

    private static double gap(double from, int index) {
        double start = (double) index * SIZE;
        return Math.max(0, Math.max(start - from, from - start - SIZE));
    }

    boolean contains(double blockX, double blockZ) {
        return index(blockX) == x && index(blockZ) == z;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Sector && ((Sector) other).x == x && ((Sector) other).z == z;
    }

    @Override
    public int hashCode() {
        return x * 31 + z;
    }

    @Override
    public String toString() {
        return x + " " + z;
    }
}
