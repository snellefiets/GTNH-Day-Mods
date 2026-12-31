package com.snellefiets.daycreatures.bird;

import java.util.Arrays;
import java.util.List;

import com.snellefiets.daycreatures.tree.BlockLook;

/** A finished way through the air, from {@link FlightPlanner}. */
public final class FlightPath {

    /** So far ahead a bird notices something new in its way, in blocks. */
    private static final double[] AHEAD = { 1, 2, 3 };

    private final double[][] points;
    /** How far it is from the start to each point, in blocks. */
    private final double[] distances;
    /** Straight up at the start and straight down at the end it is close to blocks, and may be. */
    private final double rise;
    private final double sink;
    /** The world ended before the goal did. */
    private final boolean isCut;

    FlightPath(List<double[]> points, double rise, double sink, boolean isCut) {
        this.points = points.toArray(new double[0][]);
        this.rise = rise;
        this.sink = sink;
        this.isCut = isCut;
        distances = new double[this.points.length];
        for (int i = 1; i < distances.length; i++) {
            distances[i] = distances[i - 1] + gap(this.points[i - 1], this.points[i]);
        }
    }

    private static double gap(double[] a, double[] b) {
        double x = b[0] - a[0];
        double y = b[1] - a[1];
        double z = b[2] - a[2];
        return Math.sqrt(x * x + y * y + z * z);
    }

    public double length() {
        return distances[distances.length - 1];
    }

    public boolean isCut() {
        return isCut;
    }

    /** @return x, y and z of the feet after so many blocks */
    public double[] at(double distance) {
        if (distance <= 0) return points[0].clone();
        if (distance >= length()) return points[points.length - 1].clone();
        int found = Arrays.binarySearch(distances, distance);
        int next = found >= 0 ? found : -found - 1;
        if (next == 0) return points[0].clone();
        double part = (distance - distances[next - 1]) / (distances[next] - distances[next - 1]);
        double[] from = points[next - 1];
        double[] to = points[next];
        double[] at = new double[3];
        for (int i = 0; i < 3; i++) at[i] = from[i] + (to[i] - from[i]) * part;
        return at;
    }

    /** Has somebody put something in the way since? */
    public boolean isBlocked(BlockLook look, double distance, double halfWidth) {
        for (double ahead : AHEAD) {
            double there = distance + ahead;
            if (there < rise || there > length() - sink) continue;
            double[] at = at(there);
            int highest = FlightPlanner.highest(look, at, at, halfWidth);
            if (highest != FlightPlanner.NOT_LOADED && highest + 1 > at[1] + 1e-6) return true;
        }
        return false;
    }
}
