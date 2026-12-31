package com.snellefiets.daycreatures.life;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.DayCreatures;
import com.snellefiets.daycreatures.Defaults;
import com.snellefiets.daycreatures.world.Rules;

/** The moment in which a new round begins for the animals. The {@link LifeRunner} does the work. */
public final class LifeTask {

    /** So long a round takes, in ticks. Those that one sleeps through do not count. */
    private static final int TICK_DAY = 24000;

    private LifeTask() {}

    /** Do the animals of this world age and multiply? Only in the Overworld. */
    public static boolean goesOn(Level world) {
        return world.dimension() == Level.OVERWORLD;
    }

    /** Once per tick. The age of a world goes on by one each time and never jumps, not even over night. */
    public static void tick(Level world) {
        if (world.getGameTime() % TICK_DAY == 0) newRound(world);
    }

    /** Everybody eats and decides what to do next. */
    public static void newRound(Level world) {
        LedgerData data = LedgerData.of(world);
        data.ledger.round++;
        data.setDirty();
        DayCreatures.LOG.debug(
            "Round {} begins, {} animals are remembered",
            data.ledger.round,
            data.ledger.animals()
                .size());
    }

    static Limits limits(Level world) {
        List<double[]> players = new ArrayList<>();
        for (Player player : world.players()) players.add(new double[] { player.getX(), player.getZ() });
        Limits limits = new Limits(players);
        for (Species species : Species.values()) limits.most(species, Defaults.mostAround(species));
        boolean allowsNewOnes = Rules.letsAnimalsCome(world);
        if (!allowsNewOnes) return limits.withoutNewOnes();
        return limits.young(Defaults.CHANCE_OF_YOUNG / 100F);
    }
}
