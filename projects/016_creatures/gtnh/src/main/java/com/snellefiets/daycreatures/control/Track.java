package com.snellefiets.daycreatures.control;

/** Where somebody has been in the last ten seconds. Knows nothing about Minecraft. */
final class Track {

    /** Two of them in a second. */
    static final int POINTS = 21;

    private final double[][] points = new double[POINTS][];
    private int count;

    void add(double x, double z) {
        points[count++ % POINTS] = new double[] { x, z };
    }

    private double[] back(int steps) {
        return points[(count - 1 - steps) % POINTS];
    }

    private int steps() {
        return Math.min(count, POINTS) - 1;
    }

    boolean isFull() {
        return count >= POINTS;
    }

    /** All blocks it has moved, on whatever way. */
    double walked() {
        double sum = 0;
        for (int i = 0; i < steps(); i++) sum += distance(back(i), back(i + 1));
        return sum;
    }

    /** From where it was to where it is now, in blocks. */
    double got() {
        return count == 0 ? 0 : distance(back(0), back(steps()));
    }

    private static double distance(double[] a, double[] b) {
        return Math.hypot(a[0] - b[0], a[1] - b[1]);
    }
}
