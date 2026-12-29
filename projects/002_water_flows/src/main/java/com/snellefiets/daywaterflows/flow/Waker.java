package com.snellefiets.daywaterflows.flow;

import net.minecraftforge.common.util.ForgeDirection;

/** Makes blocks active. Only those are calculated, everything else rests and costs nothing. */
public final class Waker {

    private final LiquidFlow flow;

    Waker(LiquidFlow flow) {
        this.flow = flow;
    }

    /** Someone has set liquid here or changed something next to it. */
    public void wake(int x, int y, int z) {
        if (!ChunkData.hasHeight(y)) {
            return;
        }
        ChunkData data = flow.chunk(x >> 4, z >> 4);
        if (data == null) {
            flow.borders.waitAt(x, z);
            return;
        }
        FlowingLiquid liquid = data.liquidAt(x & 15, y, z & 15);
        if (liquid == null) {
            return;
        }
        int spot = ChunkData.spot(x, y, z);
        if (data.isReady(liquid)) {
            flow.rounds.wake(liquid, data, spot);
        } else {
            flow.borders.waitAt(x, z);
            flow.sealing()
                .changed(data, spot);
        }
    }

    /** The block and its six neighbors. */
    public void wakeAround(int x, int y, int z) {
        wake(x, y, z);
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            wake(x + side.offsetX, y + side.offsetY, z + side.offsetZ);
        }
    }

    /**
     * Someone has changed a block here without telling the neighbors. If there is liquid next to it, it still has to
     * notice. While the world is generated this happens thousands of times, but nothing may flow there yet. Only the
     * sealing has to know it if it is already done there.
     */
    public void changedSilently(int x, int y, int z) {
        if (!flow.blocks.isWriting() && (bordersOnReady(x, z) || flow.sealing()
            .bordersOn(x, z))) {
            wakeAround(x, y, z);
        }
    }

    /** The sealing has cleared something away here. What may already flow beside it has room now. */
    public void clearedAway(int x, int y, int z) {
        if (bordersOnReady(x, z)) {
            wakeAround(x, y, z);
        }
    }

    private boolean bordersOnReady(int x, int z) {
        return mayFlow(x, z) || mayFlow(x - 1, z) || mayFlow(x + 1, z) || mayFlow(x, z - 1) || mayFlow(x, z + 1);
    }

    /** May anything at all flow in this chunk already? */
    private boolean mayFlow(int x, int z) {
        ChunkData data = flow.chunk(x >> 4, z >> 4);
        return data != null && !data.isUntouched();
    }

    /**
     * Liquid that could flow or seep here or would find a dip wakes up. Everything else stays as it is, also what is
     * standing still right now.
     */
    public void wakeForgotten(int x, int y, int z) {
        FlowingLiquid liquid = flow.liquidAt(x, y, z);
        if (liquid == null || !flow.switches.isRunning(liquid)) {
            return;
        }
        if (flow.canMove(liquid, x, y, z) || flow.rules.findsDip(flow.view(liquid), x, y, z)) {
            wake(x, y, z);
        }
    }

    void wakeIfItCanFlow(ChunkData data, int spot) {
        FlowingLiquid liquid = data.liquidAt(ChunkData.x(spot), ChunkData.y(spot), ChunkData.z(spot));
        if (liquid == null) {
            return;
        }
        int x = data.worldX(spot);
        int y = ChunkData.y(spot);
        int z = data.worldZ(spot);
        if (flow.canMove(liquid, x, y, z)) {
            wake(x, y, z);
        }
    }
}
