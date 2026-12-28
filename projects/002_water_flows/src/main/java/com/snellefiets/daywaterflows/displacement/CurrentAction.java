package com.snellefiets.daywaterflows.displacement;

import net.minecraft.world.World;

/** What Minecraft is doing right now. This is how {@link LiquidReplacement} knows why a block of liquid is gone. */
public enum CurrentAction {

    /**
     * A piston first deletes the liquid and then places the block. Otherwise that would look like liquid being taken.
     */
    PISTON,
    /** Structures that still get into finished chunks do not push any liquid ahead of them. */
    WORLD_GENERATION;

    /** This many times it has begun and has not ended yet. */
    private int open;

    /** The client has its own pistons, and it calculates at the same time. */
    public void begin(World world) {
        open += world.isRemote ? 0 : 1;
    }

    /** Must always follow, even if something goes wrong in between. */
    public void end(World world) {
        open -= world.isRemote ? 0 : 1;
    }

    boolean isActive() {
        return open > 0;
    }
}
