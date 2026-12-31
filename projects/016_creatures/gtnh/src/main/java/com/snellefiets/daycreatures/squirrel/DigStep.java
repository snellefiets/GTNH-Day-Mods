package com.snellefiets.daycreatures.squirrel;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.WorldServer;

import com.snellefiets.daycreatures.place.Result;

/** Digs in one place. Only crumbs fly, the ground stays as it is. */
final class DigStep extends Step {

    private static final int LEAST_TICKS = 50;
    private static final int MOST_TICKS = 80;
    private static final int CRUMBS_TICKS = 4;
    private static final int RUSTLE_TICKS = 12;
    private static final int CRUMBS = 3;
    /** From its middle to its paws, in blocks. */
    private static final double PAWS = 0.25;

    private final Runnable done;
    private int ticks;

    /** @param done once it is finished, not if something frightens it before */
    DigStep(SquirrelMind mind, Runnable done) {
        super(mind);
        this.done = done;
        ticks = LEAST_TICKS + mind.random()
            .nextInt(MOST_TICKS - LEAST_TICKS + 1);
    }

    @Override
    void start() {
        animal.getNavigator()
            .clearPathEntity();
        animal.setPose(Pose.DIG);
    }

    @Override
    Result tick() {
        if (ticks % CRUMBS_TICKS == 0) crumbs();
        if (ticks % RUSTLE_TICKS == 0) Rustling.around(animal);
        if (--ticks > 0) return Result.RUNNING;
        done.run();
        return Result.DONE;
    }

    private void crumbs() {
        double yaw = Math.toRadians(animal.renderYawOffset);
        double x = animal.posX - Math.sin(yaw) * PAWS;
        double z = animal.posZ + Math.cos(yaw) * PAWS;
        int blockX = (int) Math.floor(x);
        int blockY = (int) Math.floor(animal.posY - 0.2);
        int blockZ = (int) Math.floor(z);
        Block block = animal.worldObj.getBlock(blockX, blockY, blockZ);
        if (block.getMaterial() == Material.air) return;
        String name = "blockcrack_" + Block.getIdFromBlock(block)
            + "_"
            + animal.worldObj.getBlockMetadata(blockX, blockY, blockZ);
        ((WorldServer) animal.worldObj).func_147487_a(name, x, animal.posY + 0.05, z, CRUMBS, 0.06, 0.02, 0.06, 0.04);
    }
}
