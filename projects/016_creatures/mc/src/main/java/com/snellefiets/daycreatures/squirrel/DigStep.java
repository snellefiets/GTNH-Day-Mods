package com.snellefiets.daycreatures.squirrel;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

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
        animal.getNavigation()
            .stop();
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
        double yaw = Math.toRadians(animal.yBodyRot);
        double x = animal.getX() - Math.sin(yaw) * PAWS;
        double z = animal.getZ() + Math.cos(yaw) * PAWS;
        BlockPos below = BlockPos.containing(x, animal.getY() - 0.2, z);
        ServerLevel world = (ServerLevel) animal.level();
        BlockState block = world.getBlockState(below);
        if (block.isAir()) return;
        BlockParticleOption crumb = new BlockParticleOption(ParticleTypes.BLOCK, block);
        world.sendParticles(crumb, x, animal.getY() + 0.05, z, CRUMBS, 0.06, 0.02, 0.06, 0.04);
    }
}
