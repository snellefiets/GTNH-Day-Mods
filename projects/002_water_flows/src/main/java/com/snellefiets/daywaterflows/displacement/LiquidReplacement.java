package com.snellefiets.daywaterflows.displacement;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.WorldServer;

import com.snellefiets.daywaterflows.compat.DrillCarts;
import com.snellefiets.daywaterflows.displacement.ReplacementRule.NewBlock;
import com.snellefiets.daywaterflows.flow.ChunkData;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;
import com.snellefiets.daywaterflows.flow.LiquidFlow;

/**
 * Someone else changes a block of liquid: a player, falling sand, a piston, a machine. This is what happens to the
 * contents. They give way, unless someone took or converted them, see {@link ReplacementRule}.
 */
public final class LiquidReplacement {

    private final LiquidFlow flow;
    private final WorldServer world;
    private final Leftovers leftovers;

    public LiquidReplacement(LiquidFlow flow, Leftovers leftovers) {
        this.flow = flow;
        world = flow.world;
        this.leftovers = leftovers;
    }

    /** Minecraft calls this on the old block. The new one is already in the world then. */
    public void replaced(int x, int y, int z, Block oldBlock, int oldMetadata) {
        FlowingLiquid liquid = FlowingLiquids.of(oldBlock);
        // Forge is putting back right now what a protection mod has forbidden. Nothing gives way then
        if (liquid == null || flow.blocks.isWriting()
            || world.restoringBlockSnapshots
            || CurrentAction.WORLD_GENERATION.isActive()) {
            return;
        }
        ChunkData data = flow.chunk(x >> 4, z >> 4);
        if (data != null && counts(data, liquid, oldMetadata)) {
            giveWay(new LeftoverSpot(data, liquid, ChunkData.spot(x, y, z)), FlowingLiquid.steps(oldMetadata));
        }
    }

    private void giveWay(LeftoverSpot place, int before) {
        NewBlock newBlock = kind(place.liquid, place.block());
        int steps = ReplacementRule.displaced(before, newBlock, FlowingLiquid.steps(place.metadata()));
        if (steps == 0) {
            return;
        }
        if (ReplacementRule.isTaken(before, newBlock, new Changer(place.liquid))) {
            // There may be a hole here now, and not everyone tells the neighbors
            flow.waker.wakeAround(place.x(), place.y(), place.z());
        } else {
            leftovers.displace(new Displaced(place, steps, before, newBlock == NewBlock.FROZEN));
        }
    }

    /**
     * Before the sealing everything still belongs to the world generation. But sources count as soon as it is through
     * or a player places something: if the liquid stands still, the sealing may only come much later. Until then their
     * contents wait as a leftover. Partial blocks there are old flowing and disappear anyway.
     */
    private boolean counts(ChunkData data, FlowingLiquid liquid, int metadata) {
        return data.isReady(liquid) || metadata == 0 && (world.captureBlockSnapshots || flow.isGenerated(data));
    }

    private NewBlock kind(FlowingLiquid liquid, Block block) {
        if (liquid.is(block)) {
            return NewBlock.SAME_LIQUID;
        }
        // While a player places something, Forge holds on to the changed blocks. The player's ice did not freeze here
        if (isIce(block) && !world.captureBlockSnapshots) {
            return NewBlock.FROZEN;
        }
        if (block.getMaterial() == Material.fire) {
            return NewBlock.FIRE;
        }
        return block == Blocks.air ? NewBlock.AIR : NewBlock.OTHER;
    }

    static boolean isIce(Block block) {
        Material material = block.getMaterial();
        return material == Material.ice || material == Material.packedIce
            || material == Material.snow
            || material == Material.craftedSnow;
    }

    /** There is new liquid here now: from a bucket, from thawing ice, from a machine, put back by Forge. */
    public void placed(int x, int y, int z, Block block) {
        FlowingLiquid liquid = FlowingLiquids.of(block);
        if (liquid != null && !flow.blocks.isWriting()) {
            leftovers.placed(liquid, x, y, z);
            flow.waker.wakeAround(x, y, z);
        }
    }

    /**
     * Some devices only lower the level, eighth by eighth, and get nothing for it. Only the mod may do that here.
     *
     * @return whether the level has to stay as it is
     */
    public boolean keepsLevel(int x, int y, int z, int metadata) {
        FlowingLiquid liquid = flow.blocks.isWriting() ? null : flow.liquidAt(x, y, z);
        if (liquid == null) {
            return false;
        }
        ChunkData data = flow.chunk(x >> 4, z >> 4);
        int before = data.chunk.getBlockMetadata(x & 15, y, z & 15);
        return FlowingLiquid.steps(before) != FlowingLiquid.steps(metadata) && counts(data, liquid, before);
    }

    /** Whoever is in the call stack right now. */
    private final class Changer implements ReplacementRule.IChanger {

        private final FlowingLiquid liquid;

        Changer(FlowingLiquid liquid) {
            this.liquid = liquid;
        }

        @Override
        public boolean onlyNeedsRoom() {
            return CurrentAction.PISTON.isActive() || DisplacementExceptions.onlyDisplaces();
        }

        @Override
        public boolean collects(int steps) {
            return DrillCarts.takesIn(world, liquid, steps);
        }

        @Override
        public boolean isExempt() {
            return DisplacementExceptions.isExempt();
        }
    }
}
