package com.snellefiets.daywaterflows.pipe;

import net.minecraft.world.World;

import com.snellefiets.daylib.api.WorldLiquid;
import com.snellefiets.daywaterflows.flow.ChunkData;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;
import com.snellefiets.daywaterflows.flow.IRuleWorld;
import com.snellefiets.daywaterflows.flow.LiquidFlow;

/** Exactly one block of the world: liquid, air or something that is in the way. */
final class OpenWater implements Counterpart {

    private final World world;
    private final int x;
    private final int y;
    private final int z;

    OpenWater(World world, int x, int y, int z) {
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    public PipeEndState obstacle() {
        LiquidFlow flow = LiquidFlow.of(world);
        if (flow == null) {
            return PipeEndState.NOT_POSSIBLE;
        }
        ChunkData data = flow.chunk(x >> 4, z >> 4);
        return data == null || data.readyLiquids() == 0 ? PipeEndState.NOT_LOADED : null;
    }

    @Override
    public String offers(String only) {
        LiquidFlow flow = LiquidFlow.of(world);
        FlowingLiquid liquid = flow == null ? null : flow.liquidAt(x, y, z);
        boolean yes = liquid != null && (only == null || only.equals(liquid.name))
            && flow.view(liquid)
                .level(x, y, z) > 0;
        return yes ? liquid.name : null;
    }

    @Override
    public boolean give(String liquid) {
        return WorldLiquid.take(world, x, y, z, 1)
            .steps() == 1;
    }

    @Override
    public boolean fits(String only) {
        LiquidFlow flow = LiquidFlow.of(world);
        if (flow == null) {
            return false;
        }
        for (FlowingLiquid liquid : FlowingLiquids.all()) {
            int level = only == null || only.equals(liquid.name) ? flow.view(liquid)
                .level(x, y, z) : IRuleWorld.WALL;
            if (level != IRuleWorld.WALL && level < IRuleWorld.FULL) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean accept(String liquid) {
        return WorldLiquid.insert(world, x, y, z, liquid, 1) == 0;
    }
}
