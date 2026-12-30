package com.snellefiets.daywaterflows.bucket;

import java.util.function.Supplier;

import net.minecraft.block.Block;
import net.minecraft.world.World;

import com.snellefiets.daywaterflows.flow.BucketFilling;
import com.snellefiets.daywaterflows.flow.ChunkData;
import com.snellefiets.daywaterflows.flow.FlowWorld;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;
import com.snellefiets.daywaterflows.flow.IRuleWorld;
import com.snellefiets.daywaterflows.flow.LiquidFlow;
import com.snellefiets.daywaterflows.overworld.Overworld;

/** Fills and empties buckets in the world, for players, dispensers and machines of other mods. */
public final class BucketHandler {

    /** It collects this many blocks far through connected liquid if there is too little right beside it. */
    private static final int RANGE = 8;

    private BucketHandler() {}

    /**
     * Makes a full block out of a partial one for a short time. What happens then is up to Minecraft, as always. If
     * nobody wants the block, for example because of a protection mod, everything goes back to its place.
     *
     * @return {@code null} if there is too little around it. Then nothing has happened
     */
    public static <T> T fill(World world, int x, int y, int z, Supplier<T> minecraft) {
        LiquidFlow flow = LiquidFlow.of(world);
        FlowingLiquid liquid = flow == null ? null : flow.liquidAt(x, y, z);
        if (liquid == null) {
            return null;
        }
        FlowWorld view = flow.view(liquid);
        BucketFilling filling = BucketFilling.begin(view, x, y, z, RANGE);
        if (filling == null) {
            return null;
        }
        try {
            return minecraft.get();
        } finally {
            if (view.level(x, y, z) == IRuleWorld.FULL) {
                filling.putBack();
            } else {
                filling.wake(flow.rules);
            }
        }
    }

    /**
     * Takes from this block and then from around it, the same way as a bucket, but it is content with less.
     *
     * @return steps that are out of the world now, at most {@code max}
     */
    public static int collect(World world, int x, int y, int z, int max) {
        LiquidFlow flow = LiquidFlow.of(world);
        FlowingLiquid liquid = flow == null ? null : flow.liquidAt(x, y, z);
        if (liquid == null) {
            return 0;
        }
        FlowWorld view = flow.view(liquid);
        BucketFilling filling = BucketFilling.gather(view, x, y, z, RANGE, max);
        int taken = view.take(x, y, z, max);
        if (taken == 0) {
            filling.putBack();
        } else {
            filling.wake(flow.rules);
        }
        return taken;
    }

    /** Is there already liquid of the same kind here? Only then the mod takes care of the emptying. */
    public static boolean isSameLiquid(World world, int x, int y, int z, Block contents) {
        FlowingLiquid liquid = FlowingLiquids.of(contents);
        return liquid != null && LiquidFlow.isHere(world) && FlowingLiquids.of(world.getBlock(x, y, z)) == liquid;
    }

    /**
     * Fills up the block, the rest gives way. If not everything finds room, nothing happens.
     *
     * @return whether the bucket is empty now. Always {@code false} on the client, nobody guesses there
     */
    public static boolean empty(World world, int x, int y, int z, Block contents) {
        return pourAll(world, x, y, z, FlowingLiquids.of(contents), IRuleWorld.FULL);
    }

    /**
     * The same with any amount. First it fills this block, the rest runs beside it.
     *
     * @return whether everything is in the world now. {@code false} means nothing has happened
     */
    public static boolean pourAll(World world, int x, int y, int z, FlowingLiquid liquid, int steps) {
        Overworld overworld = Overworld.of(world);
        if (overworld == null) {
            return false;
        }
        ChunkData data = overworld.flow.chunk(x >> 4, z >> 4);
        return data != null && data.isReady(liquid)
            && overworld.flow.view(liquid)
                .level(x, y, z) != IRuleWorld.WALL
            && overworld.leftovers.pourAll(liquid, x, y, z, steps);
    }
}
