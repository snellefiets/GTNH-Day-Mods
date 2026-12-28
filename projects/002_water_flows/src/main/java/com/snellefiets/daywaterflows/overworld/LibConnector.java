package com.snellefiets.daywaterflows.overworld;

import net.minecraft.world.World;

import com.snellefiets.daylib.api.IWorldLiquid;
import com.snellefiets.daywaterflows.flow.ChunkData;
import com.snellefiets.daywaterflows.flow.FlowWorld;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;
import com.snellefiets.daywaterflows.flow.LiquidFlow;

/** Answers the questions of other Day mods. They come via Lib, which has already asked "isSupported" before. */
public final class LibConnector implements IWorldLiquid {

    @Override
    public boolean isSupported(World world, int x, int y, int z, String name) {
        LiquidFlow flow = LiquidFlow.of(world);
        FlowingLiquid liquid = FlowingLiquids.of(name);
        if (flow == null || liquid == null || !ChunkData.hasHeight(y)) {
            return false;
        }
        ChunkData data = flow.chunk(x >> 4, z >> 4);
        return data != null && data.isReady(liquid);
    }

    @Override
    public boolean isFlowing(World world, String name) {
        LiquidFlow flow = LiquidFlow.of(world);
        FlowingLiquid liquid = FlowingLiquids.of(name);
        return flow != null && liquid != null && flow.switches.isRunning(liquid);
    }

    @Override
    public int measure(World world, int x, int y, int z, String name) {
        return Math.max(0, view(world, name).level(x, y, z));
    }

    @Override
    public int take(World world, int x, int y, int z, String name, int max) {
        return view(world, name).take(x, y, z, max);
    }

    @Override
    public int insert(World world, int x, int y, int z, String name, int steps) {
        return view(world, name).insert(x, y, z, steps);
    }

    /** It always takes everything. What has no room right now, it remembers. */
    @Override
    public int release(World world, int x, int y, int z, String name, int steps) {
        Overworld.of(world).leftovers.release(FlowingLiquids.of(name), x, y, z, steps);
        return 0;
    }

    private static FlowWorld view(World world, String name) {
        return LiquidFlow.of(world)
            .view(FlowingLiquids.of(name));
    }
}
