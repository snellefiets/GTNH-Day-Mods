package com.snellefiets.daywaterflows.flow;

import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

import com.snellefiets.daywaterflows.config.FlowConfig;

/**
 * Where liquid would go on, but the next chunk is not loaded or not sealed yet. The loaded one remembers that, and as
 * soon as it goes on, everything at that side wakes up.
 */
public final class BorderWatch {

    private static final int WIDTH = 16;

    private final LiquidFlow flow;
    private final ChunkBorders opened;

    BorderWatch(LiquidFlow flow) {
        this.flow = flow;
        opened = new ChunkBorders(this::wakeAtSide, flow.clock::isUp);
    }

    /** It does not go on to this spot yet. */
    void waitAt(int x, int z) {
        for (int side = 0; side < Sides.COUNT; side++) {
            int chunkX = x + Sides.DX[side] >> 4;
            int chunkZ = z + Sides.DZ[side] >> 4;
            boolean isSame = chunkX == x >> 4 && chunkZ == z >> 4;
            ChunkData neighbor = isSame ? null : flow.chunk(chunkX, chunkZ);
            if (neighbor != null) {
                neighbor.waitAt(Sides.opposite(side));
            }
        }
    }

    /** This chunk is new here or has just been sealed. */
    void openAround(ChunkData data) {
        for (int side = 0; side < Sides.COUNT; side++) {
            ChunkData neighbor = flow
                .chunk(data.chunk.xPosition + Sides.DX[side], data.chunk.zPosition + Sides.DZ[side]);
            if (neighbor != null) {
                open(data, side, neighbor);
            }
        }
    }

    /**
     * If someone waited here, it goes on now. Where nobody waited, a new neighbor costs nothing. As long as one of the
     * two is not sealed yet, the wall between them stays. If only one liquid is missing that and it is standing still
     * right now, it goes on for the others, and for that one it stays marked.
     */
    private void open(ChunkData data, int side, ChunkData neighbor) {
        boolean goesOn = (data.readyLiquids() & neighbor.readyLiquids()) != 0;
        if (goesOn && (data.isWaitingAt(side) || neighbor.isWaitingAt(Sides.opposite(side)))) {
            opened.open(data, side, neighbor);
        }
    }

    void forget(ChunkData gone) {
        opened.forget(gone);
    }

    public void tick() {
        opened.tick();
    }

    /** Wakes at the edge of the chunk what can flow now. As deep as the last step searches for an edge. */
    private void wakeAtSide(ChunkData data, int side, int number) {
        ExtendedBlockStorage section = data.chunk.getBlockStorageArray()[number];
        if (section == null || section.isEmpty()) {
            return;
        }
        int depth = Math.max(1, FlowConfig.edgeSearch);
        for (int y = section.getYLocation(); y < section.getYLocation() + WIDTH; y++) {
            for (int z = from(Sides.DZ[side], depth); z < to(Sides.DZ[side], depth); z++) {
                for (int x = from(Sides.DX[side], depth); x < to(Sides.DX[side], depth); x++) {
                    flow.waker.wakeIfItCanFlow(data, ChunkData.spot(x, y, z));
                }
            }
        }
    }

    private static int from(int direction, int depth) {
        return direction > 0 ? WIDTH - depth : 0;
    }

    private static int to(int direction, int depth) {
        return direction < 0 ? depth : WIDTH;
    }
}
