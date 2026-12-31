package com.snellefiets.daycreatures.nut;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.world.World;

import com.snellefiets.daycreatures.DayCreatures;
import com.snellefiets.daycreatures.DayCreaturesConfig;
import com.snellefiets.daycreatures.tree.SiteLook;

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
    public static void tick(World world, SiteLook look, int round, List<double[]> homes) {
        NutsData data = NutsData.of(world);
        if (data.nuts.reach(round, world.rand)) data.markDirty();
        Site site = new Site(look, homes);
        for (Nut nut : data.nuts.sprouting()) {
            boolean isAlone = world.getClosestPlayer(nut.x, nut.y, nut.z, NOTICED) == null;
            if (!isAlone || !site.isInSight(nut.x, nut.z)) continue;
            data.remove(nut);
            if (mayGrow(world) && site.suits(nut.x, nut.y, nut.z)) plant(world, nut);
        }
    }

    private static boolean mayGrow(World world) {
        return DayCreaturesConfig.nutsGrow && world.getGameRules()
            .getGameRuleBooleanValue("mobGriefing");
    }

    private static void plant(World world, Nut nut) {
        Block block = nut.seedling.block();
        if (block == null || !block.canPlaceBlockAt(world, nut.x, nut.y, nut.z)) return;
        world.setBlock(nut.x, nut.y, nut.z, block, nut.seedling.metadata, 3);
        DayCreatures.LOG.debug("A forgotten nut became {} at {} {} {}", nut.seedling, nut.x, nut.y, nut.z);
    }
}
