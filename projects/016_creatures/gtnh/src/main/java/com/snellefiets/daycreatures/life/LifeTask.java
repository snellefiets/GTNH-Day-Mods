package com.snellefiets.daycreatures.life;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;

import com.snellefiets.daycreatures.DayCreatures;
import com.snellefiets.daycreatures.DayCreaturesConfig;
import com.snellefiets.daylib.api.ITickDayTask;
import com.snellefiets.daylib.api.ITickDayWork;

/**
 * The moment in which a new round begins for the animals. That is all that happens on the Tick Day itself, so the
 * players are neither warned nor told about it. The {@link LifeRunner} does the work.
 */
public final class LifeTask implements ITickDayTask {

    /** Do the animals of this world age and multiply? Only in the Overworld. */
    public static boolean goesOn(World world) {
        return DayCreaturesConfig.lifeCycle && world.provider.dimensionId == 0;
    }

    @Override
    public boolean hasWork(MinecraftServer server) {
        return false;
    }

    @Override
    public ITickDayWork begin(MinecraftServer server) {
        World world = server.worldServerForDimension(0);
        if (world != null && goesOn(world)) newRound(world);
        return null;
    }

    /** Everybody eats and decides what to do next. */
    public static void newRound(World world) {
        LedgerData data = LedgerData.of(world);
        data.ledger.round++;
        data.markDirty();
        DayCreatures.LOG.debug(
            "Round {} begins, {} animals are remembered",
            data.ledger.round,
            data.ledger.animals()
                .size());
    }

    static Limits limits(World world) {
        List<double[]> players = new ArrayList<>();
        for (Object o : world.playerEntities) {
            players.add(new double[] { ((EntityPlayer) o).posX, ((EntityPlayer) o).posZ });
        }
        Limits limits = new Limits(players);
        for (Species species : Species.values()) limits.most(species, DayCreaturesConfig.mostAround(species));
        boolean allowsNewOnes = world.getGameRules()
            .getGameRuleBooleanValue("doMobSpawning");
        if (!allowsNewOnes) return limits.withoutNewOnes();
        return limits.young(DayCreaturesConfig.chanceOfYoung / 100F);
    }
}
