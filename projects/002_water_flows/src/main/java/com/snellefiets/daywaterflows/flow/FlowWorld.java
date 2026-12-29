package com.snellefiets.daywaterflows.flow;

import net.minecraft.block.Block;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;

import com.snellefiets.daywaterflows.gaps.LeakyBlocks;

/** The real world from the view of one liquid. Amounts change only here. */
public final class FlowWorld implements IRuleWorld {

    private final LiquidFlow flow;
    private final WorldServer world;
    private final FlowingLiquid liquid;

    FlowWorld(LiquidFlow flow, FlowingLiquid liquid) {
        this.flow = flow;
        world = flow.world;
        this.liquid = liquid;
    }

    @Override
    public int level(int x, int y, int z) {
        if (!ChunkData.hasHeight(y)) {
            return WALL;
        }
        ChunkData data = flow.chunk(x >> 4, z >> 4);
        if (data == null) {
            flow.borders.waitAt(x, z);
            return WALL;
        }
        Chunk chunk = data.chunk;
        int level = level(liquid, chunk.getBlock(x & 15, y, z & 15), chunk.getBlockMetadata(x & 15, y, z & 15));
        if (data.isReady(liquid)) {
            return level;
        }
        if (level != WALL && level < FULL) {
            // It goes on here as soon as the chunk is sealed. In the sea and in front of stone nobody waits
            flow.borders.waitAt(x, z);
        }
        return WALL;
    }

    /** What this block means for this liquid: steps, room or a wall. */
    public static int level(FlowingLiquid liquid, Block block, int metadata) {
        if (liquid.is(block)) {
            return FlowingLiquid.steps(metadata);
        }
        return isFree(block, metadata) ? 0 : WALL;
    }

    /**
     * Air and everything Minecraft's water washes away. Blocks with their own contents stay, even if Minecraft would
     * wash them away. Rails too, or every drill cart that lays its own would be left without track.
     */
    public static boolean isFree(Block block, int metadata) {
        if (block == Blocks.air) {
            return true;
        }
        Material material = block.getMaterial();
        return !material.blocksMovement() && !material.isLiquid()
            && material != Material.portal
            && block != Blocks.wooden_door
            && block != Blocks.iron_door
            && block != Blocks.standing_sign
            && block != Blocks.ladder
            && block != Blocks.reeds
            && !(block instanceof BlockRailBase)
            && !block.hasTileEntity(metadata);
    }

    /** Where nothing may flow yet, everything is tight. */
    @Override
    public boolean isOpen(int x, int y, int z, int side) {
        if (!flow.switches.isSeeping() || !ChunkData.hasHeight(y)) {
            return false;
        }
        ChunkData data = flow.chunk(x >> 4, z >> 4);
        if (data == null || !data.isReady(liquid)) {
            return false;
        }
        Block block = data.chunk.getBlock(x & 15, y, z & 15);
        return !isFree(block, data.chunk.getBlockMetadata(x & 15, y, z & 15))
            && LeakyBlocks.isOpen(world, x, y, z, block, side);
    }

    /** Flowing and falling blocks are only placed here by someone else. They become still liquid, the same amount. */
    public void calm(int x, int y, int z) {
        int here = level(x, y, z);
        if (here > 0 && (world.getBlock(x, y, z) != liquid.still || world.getBlockMetadata(x, y, z) >= FULL)) {
            write(x, y, z, here);
        }
    }

    @Override
    public int random(int bound) {
        return world.rand.nextInt(bound);
    }

    @Override
    public int move(int x, int y, int z, int toX, int toY, int toZ, int steps) {
        if (level(toX, toY, toZ) == 0) {
            flow.blocks.dropWashedAway(toX, toY, toZ);
        }
        int here = level(x, y, z);
        int there = level(toX, toY, toZ);
        int amount = Steps.moving(here, there, steps);
        if (amount <= 0 || !write(x, y, z, here - amount)) {
            return 0;
        }
        if (!write(toX, toY, toZ, there + amount)) {
            // Someone does not allow placing anything here. Then everything stays where it was
            write(x, y, z, here);
            return 0;
        }
        reportDrop(x, y, z, here, here - amount);
        reportRise(toX, toY, toZ, there);
        return amount;
    }

    @Override
    public void wake(int x, int y, int z) {
        flow.waker.wake(x, y, z);
    }

    /** Takes at most this many steps out of the world. Afterwards they belong to whoever asked. */
    public int take(int x, int y, int z, int steps) {
        int here = level(x, y, z);
        int amount = Math.min(here, steps);
        if (amount <= 0 || !write(x, y, z, here - amount)) {
            return 0;
        }
        reportDrop(x, y, z, here, here - amount);
        flow.rules.levelDropped(this, x, y, z, here);
        return amount;
    }

    @Override
    public int insert(int x, int y, int z, int steps) {
        if (level(x, y, z) == 0) {
            flow.blocks.dropWashedAway(x, y, z);
        }
        int here = level(x, y, z);
        int amount = Steps.fitting(here, steps);
        if (amount <= 0 || !write(x, y, z, here + amount)) {
            return steps;
        }
        reportRise(x, y, z, here);
        FlowRules.wakeAround(this, x, y, z);
        return steps - amount;
    }

    private boolean write(int x, int y, int z, int steps) {
        return flow.blocks.set(x, y, z, liquid, steps);
    }

    private void reportDrop(int x, int y, int z, int before, int after) {
        if (after == 0) {
            flow.blocks.tellNeighbors(x, y, z, liquid.still);
            flow.liquidGone(liquid, x, y, z);
        } else if (before == FULL) {
            // A lily pad needs a full block below it
            flow.blocks.tell(x, y + 1, z, liquid.still);
        }
    }

    private void reportRise(int x, int y, int z, int before) {
        if (before == 0) {
            flow.blocks.tellNeighbors(x, y, z, liquid.still);
        }
    }
}
