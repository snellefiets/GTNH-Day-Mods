package com.snellefiets.daywaterflows.flow;

import java.util.function.IntSupplier;

import net.minecraft.block.Block;

/**
 * A liquid that flows in the overworld. Its still block is always what stands in the world, the metadata says how full
 * it is: 0 is full, 7 is 1/8, exactly like in Minecraft.
 */
public final class FlowingLiquid {

    /** Place in all lists that are kept per liquid. */
    public final int index;
    public final String name;
    public final Block still;
    /** Only someone else still places it here. If the liquid has none of its own, it is the still one. */
    private final Block flowing;
    /** This many ticks lie between two rounds. That may change in the running game. */
    private final IntSupplier interval;
    /** Does it get a tight border on first contact? */
    public final boolean needsSeal;

    FlowingLiquid(int number, String name, Block still, Block flowing, IntSupplier interval, boolean needsSeal) {
        this.index = number;
        this.name = name;
        this.still = still;
        this.flowing = flowing;
        this.interval = interval;
        this.needsSeal = needsSeal;
    }

    int interval() {
        return interval.getAsInt();
    }

    public boolean is(Block block) {
        return block == still || block == flowing;
    }

    /** From 8 on falling water begins in Minecraft. That counts as full. */
    public static int steps(int metadata) {
        return metadata >= IRuleWorld.FULL ? IRuleWorld.FULL : IRuleWorld.FULL - metadata;
    }

    /** Does a head in this block count as under water? Exactly half full it is still free. */
    public static boolean coversHead(int metadata) {
        return isMoreThanHalf(steps(metadata));
    }

    public static boolean isMoreThanHalf(int steps) {
        return steps * 2 > IRuleWorld.FULL;
    }

    static int metadata(int steps) {
        return IRuleWorld.FULL - steps;
    }
}
