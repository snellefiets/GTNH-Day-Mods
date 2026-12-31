package com.snellefiets.daycreatures.mind;

/** One animal as the others of its kind see it: where it belongs right now, and since when. */
public final class Member {

    /** Decides between two that came in the same moment. */
    public final int number;
    public double x;
    public double y;
    public double z;
    /** One with a name was always there first and never has to go. */
    public boolean named;
    /** A young one beside its parent takes no room and never has to go. */
    public boolean small;

    private double anchorX;
    private double anchorZ;
    private long since = -1;

    private boolean onTheWay;
    private double goalX;
    private double goalZ;
    private long setOut;

    public Member(int number) {
        this.number = number;
    }

    /** It is a newcomer again once it is further than this from where it settled. */
    public void moved(double x, double y, double z, long now, double reach) {
        this.x = x;
        this.y = y;
        this.z = z;
        double dx = x - anchorX;
        double dz = z - anchorZ;
        if (since >= 0 && dx * dx + dz * dz <= reach * reach) return;
        anchorX = x;
        anchorZ = z;
        since = now;
    }

    /** From now on it takes up room there, not here. Otherwise two would run to the same free tree. */
    public void setOut(double x, double z, long now) {
        onTheWay = true;
        goalX = x;
        goalZ = z;
        setOut = now;
    }

    /** The goal moved. */
    public void follow(double x, double z) {
        goalX = x;
        goalZ = z;
    }

    public void stay() {
        onTheWay = false;
    }

    public boolean onTheWay() {
        return onTheWay;
    }

    public double placeX() {
        return onTheWay ? goalX : x;
    }

    public double placeZ() {
        return onTheWay ? goalZ : z;
    }

    long placeSince() {
        return onTheWay ? setOut : since;
    }

    /** On level ground, how high they are does not matter. */
    public double distanceToPlace(double fromX, double fromZ) {
        double dx = placeX() - fromX;
        double dz = placeZ() - fromZ;
        return Math.sqrt(dx * dx + dz * dz);
    }

    /** Close enough to notice each other, up and down included. */
    public boolean meets(Member other) {
        double dx = x - other.x;
        double dy = y - other.y;
        double dz = z - other.z;
        return dx * dx + dy * dy + dz * dz <= Weights.MEETING * Weights.MEETING;
    }
}
