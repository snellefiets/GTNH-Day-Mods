package com.snellefiets.daywaterflows.flow;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

/** Where liquid becomes something else. Only this way may it disappear, and only this way does it arise anew. */
public final class LiquidConversion {

    /** Minecraft looks around lava in this order: north, south, west, east. */
    private static final int[] LAVA_ORDER = { 2, 3, 0, 1 };

    private LiquidConversion() {}

    /**
     * Lava stands beside or below water and has just hissed. If it turned to stone in doing so, exactly one of the
     * blocks touching it evaporates, first the one above. Lava that is too thin stays lava, then nothing evaporates.
     */
    public static void lavaHissed(World world, int x, int y, int z) {
        LiquidFlow flow = LiquidFlow.of(world);
        if (flow == null || world.getBlock(x, y, z)
            .getMaterial() == Material.lava) {
            return;
        }
        evaporateOne(x, y, z, (thereX, thereY, thereZ) -> evaporate(flow, thereX, thereY, thereZ));
    }

    /** One block that touches the lava. */
    interface IEvaporation {

        /** @return whether there was something that could */
        boolean evaporate(int x, int y, int z);
    }

    /** Asks the block above first, then the four sides, until one has evaporated. */
    static void evaporateOne(int x, int y, int z, IEvaporation touching) {
        boolean isDone = touching.evaporate(x, y + 1, z);
        for (int i = 0; i < LAVA_ORDER.length && !isDone; i++) {
            int side = LAVA_ORDER[i];
            isDone = touching.evaporate(x + Sides.DX[side], y, z + Sides.DZ[side]);
        }
    }

    /** @return whether there was something that could */
    private static boolean evaporate(LiquidFlow flow, int x, int y, int z) {
        return flow.liquidAt(x, y, z) != null && flow.convert(x, y, z, Blocks.air);
    }

    /**
     * Lava wants to get into this block. If there is water, it becomes stone: from the side cobblestone, from above
     * smooth stone.
     *
     * @return whether it has become stone
     */
    public static boolean lavaMeets(World world, int x, int y, int z, Block stone) {
        LiquidFlow flow = LiquidFlow.of(world);
        return flow != null && flow.liquidAt(x, y, z) != null && flow.convert(x, y, z, stone);
    }

    /**
     * A player has broken ice without taking it along. An ice block is a full block of water, so that now stands here,
     * even above air.
     */
    public static void iceBroken(World world, int x, int y, int z) {
        LiquidFlow flow = LiquidFlow.of(world);
        Block water = Blocks.water;
        if (flow != null && FlowingLiquids.of(water) != null && world.isAirBlock(x, y, z)) {
            flow.convert(x, y, z, water);
        }
    }
}
