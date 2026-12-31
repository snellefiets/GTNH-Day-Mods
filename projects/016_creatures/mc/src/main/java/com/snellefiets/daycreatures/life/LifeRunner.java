package com.snellefiets.daycreatures.life;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;

import net.minecraft.core.GlobalPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

/**
 * Runs through the world after each Tick Day and calculates one part of it after the other. It takes only a moment per
 * tick, see {@link Rota} for where it goes next.
 */
public final class LifeRunner {

    /** So often it looks where it is needed, in ticks. */
    private static final int LOOK_TICKS = 20;
    private static final long NANOS_PER_TICK = 500_000;

    private final Random random = new Random();
    private final Deque<Sector> due = new ArrayDeque<>();
    /** The round it was when it looked the last time. */
    private int lookedFor;

    /** Call once per tick. */
    public void tick(Level world) {
        long start = System.nanoTime();
        LedgerData data = LedgerData.of(world);
        boolean isNewRound = data.ledger.round != lookedFor;
        if (isNewRound || world.getGameTime() % LOOK_TICKS == 0) look(world, data.ledger);
        while (!due.isEmpty()) {
            boolean hasMore = Census.of(world, data.ledger)
                .advance(due.peek(), LifeTask.limits(world), world.getGameTime(), random);
            if (hasMore) {
                data.setDirty();
            } else {
                due.remove();
            }
            if (System.nanoTime() - start > NANOS_PER_TICK) return;
        }
    }

    private void look(Level world, Ledger ledger) {
        lookedFor = ledger.round;
        due.clear();
        due.addAll(
            Census.of(world, ledger)
                .rota()
                .due(ledger.round, centres(world)));
    }

    /** Is there room around its home for one that comes back into this world? */
    public static Predicate<Remembered> room(Level world) {
        Limits limits = LifeTask.limits(world);
        Scene walking = Census.of(world, LedgerData.of(world).ledger)
            .walking();
        return one -> !limits.isFullFor(null, one.species, new double[] { one.x, one.z }, walking.of(one.species));
    }

    /** Somebody has a look at this area. */
    public static void explored(Level world, Habitat habitat, Random random) {
        LedgerData data = LedgerData.of(world);
        Sector sector = Sector.at(habitat.x, habitat.z);
        Scene scene = Census.of(world, data.ledger)
            .scene(sector, Vitals.NEVER);
        new Newcomers(data.ledger, scene, LifeTask.limits(world), random).first(habitat, world.getGameTime());
        data.setDirty();
    }

    /** Where the players are, and where they wake up. */
    private static List<double[]> centres(Level world) {
        List<double[]> centres = new ArrayList<>();
        MinecraftServer server = world.getServer();
        for (ServerPlayer player : server.getPlayerList()
            .getPlayers()) {
            if (player.level() == world) centres.add(new double[] { player.getX(), player.getZ() });
            ServerPlayer.RespawnConfig bed = player.getRespawnConfig();
            GlobalPos wakesUp = bed == null ? server.getRespawnData()
                .globalPos()
                : bed.respawnData()
                    .globalPos();
            if (wakesUp.dimension() == world.dimension()) {
                centres.add(
                    new double[] { wakesUp.pos()
                        .getX(),
                        wakesUp.pos()
                            .getZ() });
            }
        }
        return centres;
    }
}
