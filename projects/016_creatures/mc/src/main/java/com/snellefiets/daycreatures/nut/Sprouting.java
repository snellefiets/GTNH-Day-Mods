package com.snellefiets.daycreatures.nut;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import com.snellefiets.daycreatures.DayCreatures;
import com.snellefiets.daycreatures.place.Wildlife;
import com.snellefiets.daycreatures.tree.SiteLook;
import com.snellefiets.daycreatures.world.Rules;

/** Forgotten nuts become seedlings, but never in front of anybody. */
public final class Sprouting {

    /** Closer than this somebody would notice, in blocks. */
    private static final double NOTICED = 32;

    private Sprouting() {}

    /**
     * Once a second.
     *
     * @param round of the animals, one more on every Tick Day
     * @param homes the middle of each as x and z
     */
    public static void tick(Level world, SiteLook look, int round, List<double[]> homes) {
        NutsData data = NutsData.of(world);
        if (data.nuts.reach(round, Wildlife.of(world).random)) data.setDirty();
        Site site = new Site(look, homes);
        for (Nut nut : data.nuts.sprouting()) {
            boolean isAlone = world.getNearestPlayer(nut.x, nut.y, nut.z, NOTICED, null) == null;
            if (!isAlone || !site.isInSight(nut.x, nut.z)) continue;
            data.remove(nut);
            if (Rules.letsAnimalsChange(world) && site.suits(nut.x, nut.y, nut.z)) plant(world, nut);
        }
    }

    private static void plant(Level world, Nut nut) {
        Block block = nut.seedling.block();
        if (block == null) return;
        BlockPos at = new BlockPos(nut.x, nut.y, nut.z);
        BlockState seedling = block.defaultBlockState();
        if (!seedling.canSurvive(world, at)) return;
        world.setBlockAndUpdate(at, seedling);
        DayCreatures.LOG.debug("A forgotten nut became {} at {} {} {}", nut.seedling, nut.x, nut.y, nut.z);
    }
}
