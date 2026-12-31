package com.snellefiets.daycreatures.tree;

import java.util.List;

/** A tree with everything an animal needs to climb it. */
public final class Tree {

    /** Its name: a log on the ground, always the one furthest west, and of those the one furthest north. */
    public final int x;
    public final int y;
    public final int z;
    /** Middle of the trunk, which may be several logs thick. */
    public final double middleX;
    public final double middleZ;
    public final List<Lane> lanes;

    Tree(int x, int y, int z, double middleX, double middleZ, List<Lane> lanes) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.middleX = middleX;
        this.middleZ = middleZ;
        this.lanes = lanes;
    }

    /** Can an animal get into the crown? */
    public boolean reachesCrown() {
        for (Lane lane : lanes) if (lane.reachesCrown) return true;
        return false;
    }

    /** The lane furthest on the side away from this point. Lanes into the crown come first. */
    public Lane laneAwayFrom(double fromX, double fromZ) {
        Lane best = null;
        double highest = Double.NEGATIVE_INFINITY;
        boolean crown = reachesCrown();
        double awayX = middleX - fromX;
        double awayZ = middleZ - fromZ;
        for (Lane lane : lanes) {
            if (crown && !lane.reachesCrown) continue;
            double score = (lane.x + 0.5 - middleX) * awayX + (lane.z + 0.5 - middleZ) * awayZ;
            if (score > highest) {
                highest = score;
                best = lane;
            }
        }
        return best;
    }

    public boolean sameAs(Tree other) {
        return other != null && Math.abs(x - other.x) <= 1 && Math.abs(z - other.z) <= 1;
    }

    public double distance(double fromX, double fromZ) {
        double dx = middleX - fromX;
        double dz = middleZ - fromZ;
        return Math.sqrt(dx * dx + dz * dz);
    }

    @Override
    public String toString() {
        return "tree at " + x + " " + y + " " + z + ", " + lanes.size() + " lanes";
    }
}
