package com.snellefiets.daycreatures.tree;

/** One way up a tree: the column of cells right beside the trunk. */
public final class Lane {

    /** The column the animal climbs in. */
    public final int x;
    public final int z;
    /** From here to the trunk, one of the two is 0. */
    public final int toTrunkX;
    public final int toTrunkZ;
    /** Lowest and highest cell for the feet. */
    public final int bottom;
    public final int top;
    /** Does it lead into the crown? If not, a branch or the greatest height for climbing ends it. */
    public final boolean reachesCrown;
    /** Where the animal sits up there, on top of the leaves. Without a crown the highest cell of the lane. */
    public final int seatX;
    public final int seatY;
    public final int seatZ;

    /** Here it leaves the bark: above the last log, or below the branch that is in the way. */
    public final int exit;
    /** Is a branch above the lane? Then it goes sideways first, and up beside the branch. */
    public final boolean aside;

    /** A way up that ends at the bark. */
    Lane(int x, int z, int toTrunkX, int toTrunkZ, int bottom, int top) {
        this(new int[] { x, z }, new int[] { toTrunkX, toTrunkZ }, bottom, top, null);
    }

    /** @param seat x, y and z in the crown, {@code null} if it does not lead there */
    private Lane(int[] foot, int[] toTrunk, int bottom, int top, int[] seat) {
        x = foot[0];
        z = foot[1];
        toTrunkX = toTrunk[0];
        toTrunkZ = toTrunk[1];
        this.bottom = bottom;
        this.top = top;
        reachesCrown = seat != null;
        seatX = reachesCrown ? seat[0] : x;
        seatY = reachesCrown ? seat[1] : top;
        seatZ = reachesCrown ? seat[2] : z;
        boolean here = seatX == x && seatZ == z;
        boolean onTrunk = seatX == x + toTrunkX && seatZ == z + toTrunkZ;
        aside = reachesCrown && !here && !onTrunk;
        exit = reachesCrown && !aside ? top + 1 : top;
    }

    /** The same way, but up to this seat in the crown. */
    Lane upTo(int crownX, int crownY, int crownZ) {
        return new Lane(
            new int[] { x, z },
            new int[] { toTrunkX, toTrunkZ },
            bottom,
            top,
            new int[] { crownX, crownY, crownZ });
    }
}
