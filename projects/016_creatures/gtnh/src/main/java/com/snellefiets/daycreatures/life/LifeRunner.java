package com.snellefiets.daycreatures.life;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;

/**
 * Runs through the world after each Tick Day and calculates one part of it after the other. It takes only a moment per
 * tick, see {@link Rota} for where it goes next.
 */
public final class LifeRunner {

    private static final int OVERWORLD = 0;
    /** So often it looks where it is needed, in ticks. */
    private static final int LOOK_TICKS = 20;
    private static final long NANOS_PER_TICK = 500_000;

    private final Random random = new Random();
    private final Deque<Sector> due = new ArrayDeque<>();
    /** The round it was when it looked the last time. */
    private int lookedFor;

    /** Call once per tick. */
    public void tick(World world) {
        long start = System.nanoTime();
        LedgerData data = LedgerData.of(world);
        boolean isNewRound = data.ledger.round != lookedFor;
        if (isNewRound || world.getTotalWorldTime() % LOOK_TICKS == 0) look(world, data.ledger);
        while (!due.isEmpty()) {
            boolean hasMore = Census.of(world, data.ledger)
                .advance(due.peek(), LifeTask.limits(world), world.getTotalWorldTime(), random);
            if (hasMore) {
                data.markDirty();
            } else {
                due.remove();
            }
            if (System.nanoTime() - start > NANOS_PER_TICK) return;
        }
    }

    private void look(World world, Ledger ledger) {
        lookedFor = ledger.round;
        due.clear();
        due.addAll(
            Census.of(world, ledger)
                .rota()
                .due(ledger.round, centres()));
    }

    /** Is there room around its home for one that comes back into this world? */
    public static Predicate<Remembered> room(World world) {
        Limits limits = LifeTask.limits(world);
        Scene walking = Census.of(world, LedgerData.of(world).ledger)
            .walking();
        return one -> !limits.isFullFor(null, one.species, new double[] { one.x, one.z }, walking.of(one.species));
    }

    /** Somebody has a look at this area. */
    public static void explored(World world, Habitat habitat, Random random) {
        LedgerData data = LedgerData.of(world);
        Sector sector = Sector.at(habitat.x, habitat.z);
        Scene scene = Census.of(world, data.ledger)
            .scene(sector, Vitals.NEVER);
        new Newcomers(data.ledger, scene, LifeTask.limits(world), random).first(habitat, world.getTotalWorldTime());
        data.markDirty();
    }

    /** Where the players are, and where they wake up. */
    private static List<double[]> centres() {
        List<double[]> centres = new ArrayList<>();
        for (Object o : MinecraftServer.getServer()
            .getConfigurationManager().playerEntityList) {
            EntityPlayer player = (EntityPlayer) o;
            if (player.dimension == OVERWORLD) centres.add(new double[] { player.posX, player.posZ });
            ChunkCoordinates bed = player.getBedLocation(OVERWORLD);
            if (bed == null) {
                bed = MinecraftServer.getServer()
                    .worldServerForDimension(OVERWORLD)
                    .getSpawnPoint();
            }
            centres.add(new double[] { bed.posX, bed.posZ });
        }
        return centres;
    }
}
