package com.snellefiets.daywaterflows.flow;

import net.minecraft.world.chunk.Chunk;

/** What the mod knows about a chunk. {@link ChunkStorage} hangs it onto Minecraft's chunk object. */
public final class ChunkData {

    private static final int HEIGHT = 256;
    /** This is how many blocks a chunk has. */
    public static final int SPOTS = HEIGHT * 256;

    /** {@code null} as long as the chunk is not loaded. */
    public Chunk chunk;
    /** One bit per liquid that is already sealed here and may flow. */
    private int ready;
    /** Up to which command to reseal everything this chunk has already had its turn. */
    private int sealNumber;
    /** One bit per liquid that was standing still in that turn. Its leaks have not been looked for yet. */
    private int sealMissing;
    /** Per liquid. {@code null} as long as nothing has ever been active. */
    private final ActiveSpots[] active = new ActiveSpots[FlowingLiquids.all().length];
    /** What has no room here right now. */
    public final ChunkLeftovers leftovers = new ChunkLeftovers(this::markModified);
    /** One bit per side on which liquid wanted to get out while the neighbor was not loaded. */
    private int waiting;
    /** See {@link NearAndFar}. */
    int stamp;
    public final ColumnMarks columns = new ColumnMarks();

    // Places ----------------------------------------------------------------------------------

    /** Is there a block at this height at all? */
    public static boolean hasHeight(int y) {
        return y >= 0 && y < HEIGHT;
    }

    /** Height * 256 + z * 16 + x, counted in the chunk. */
    public static int spot(int x, int y, int z) {
        return y << 8 | (z & 15) << 4 | x & 15;
    }

    public static int x(int spot) {
        return spot & 15;
    }

    public static int y(int spot) {
        return spot >> 8;
    }

    public static int z(int spot) {
        return spot >> 4 & 15;
    }

    public int worldX(int spot) {
        return (chunk.xPosition << 4) + x(spot);
    }

    public int worldZ(int spot) {
        return (chunk.zPosition << 4) + z(spot);
    }

    /** {@code null} if nothing flows in this block. All three are counted in the chunk. */
    public FlowingLiquid liquidAt(int x, int y, int z) {
        return FlowingLiquids.of(chunk.getBlock(x, y, z));
    }

    // First contact ---------------------------------------------------------------------------

    /** May this liquid flow here already? Before that the whole chunk is a wall for it. */
    public boolean isReady(FlowingLiquid liquid) {
        return (ready & bit(liquid)) != 0;
    }

    /** May everything flow here that can flow? */
    public boolean isReady() {
        return ready == all();
    }

    /** One bit per liquid that may flow here. */
    public int readyLiquids() {
        return ready;
    }

    /** Has nothing ever been allowed to flow here? */
    public boolean isUntouched() {
        return ready == 0;
    }

    void markReady() {
        markReady(all());
    }

    /** @param liquids one bit per liquid */
    void markReady(int liquids) {
        ready |= liquids;
        markModified();
    }

    private static int bit(FlowingLiquid liquid) {
        return 1 << liquid.index;
    }

    private static int all() {
        return (1 << FlowingLiquids.all().length) - 1;
    }

    // Sealing once more -----------------------------------------------------------------------

    public int sealNumber() {
        return sealNumber;
    }

    public void setSealNumber(int number) {
        if (number != sealNumber) {
            sealNumber = number;
            markModified();
        }
    }

    /** Does this liquid have to stand still here until someone has looked for its leaks? */
    public boolean isSealMissing(FlowingLiquid liquid) {
        return (sealMissing & bit(liquid)) != 0;
    }

    public void setSealMissing(FlowingLiquid liquid, boolean missing) {
        if (missing != isSealMissing(liquid)) {
            sealMissing ^= bit(liquid);
            markModified();
        }
    }

    // Active blocks ---------------------------------------------------------------------------

    /** @return {@code false} if the block was already active */
    boolean wake(FlowingLiquid liquid, int spot) {
        ActiveSpots spots = active[liquid.index];
        if (spots == null) {
            spots = active[liquid.index] = new ActiveSpots();
        }
        columns.lookAgain();
        boolean added = spots.add(spot);
        if (added) {
            markModified();
        }
        return added;
    }

    /** {@code null} if nothing has ever been active. */
    ActiveSpots active(FlowingLiquid liquid) {
        return active[liquid.index];
    }

    int activeCount() {
        int sum = 0;
        for (ActiveSpots spots : active) {
            sum += spots == null ? 0 : spots.count();
        }
        return sum;
    }

    // Border of the loaded world --------------------------------------------------------------

    void waitAt(int side) {
        if (!isWaitingAt(side)) {
            waiting |= 1 << side;
            markModified();
        }
    }

    boolean isWaitingAt(int side) {
        return (waiting & 1 << side) != 0;
    }

    void stopWaitingAt(int side) {
        waiting &= ~(1 << side);
    }

    /** One bit per side. */
    int waitingSides() {
        return waiting;
    }

    void setWaitingSides(int sides) {
        waiting = sides & (1 << Sides.COUNT) - 1;
    }

    // Saving ----------------------------------------------------------------------------------

    /** Minecraft only writes chunks that have changed. It knows nothing about this data. */
    private void markModified() {
        if (chunk != null) {
            chunk.setChunkModified();
        }
    }
}
