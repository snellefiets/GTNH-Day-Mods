package com.snellefiets.daycreatures.arrive;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.goose.WildGeese;
import com.snellefiets.daycreatures.life.Inhabitant;
import com.snellefiets.daycreatures.life.LedgerData;
import com.snellefiets.daycreatures.life.LifeRunner;
import com.snellefiets.daycreatures.life.LifeTask;
import com.snellefiets.daycreatures.nut.Sprouting;
import com.snellefiets.daycreatures.place.EntityRemains;
import com.snellefiets.daycreatures.place.HomesData;
import com.snellefiets.daycreatures.place.Wildlife;

/** What happens in a world apart from the animals themselves: trees, homes, new animals. */
public final class WorldTicker {

    private static final int SECOND = 20;

    /** Of the one Overworld that is running. */
    private static Overworld overworld = new Overworld();
    /** They have gone to sleep with their chunk and are only remembered from now on. */
    private static final List<Entity> LEAVING = new ArrayList<>();

    private static final class Overworld {

        final Spawner spawner = new Spawner();
        final LifeRunner runner = new LifeRunner();
        final WildGeese geese = new WildGeese();
    }

    private WorldTicker() {}

    /** At the end of every tick. */
    public static void tick(ServerLevel world) {
        LEAVING.forEach(Entity::discard);
        LEAVING.clear();
        // Frozen with /tick, and the same moment would come again and again
        if (!world.tickRateManager()
            .runsNormally()) {
            return;
        }
        long now = world.getGameTime();
        if (world.dimension() == Level.OVERWORLD) {
            overworld.geese.tick(world);
            LifeTask.tick(world);
            overworld.spawner.tick(world, Wildlife.of(world), now);
            overworld.runner.tick(world);
            if (now % SECOND == 0) second(world);
        }
        Wildlife wildlife = Wildlife.known(world);
        if (wildlife == null) return;
        wildlife.tick();
        if (now % SECOND == 0) lonely(world);
    }

    private static void second(ServerLevel world) {
        homes(world);
        Returning.tick(world);
        int round = LedgerData.of(world).ledger.round;
        List<double[]> homes = HomesData.of(world)
            .middles();
        Sprouting.tick(world, Wildlife.of(world).look, round, homes);
    }

    private static void homes(ServerLevel world) {
        if (world.players()
            .isEmpty()) {
            return;
        }
        HomesData data = HomesData.of(world);
        for (Player player : world.players()) {
            if (Wildlife.isNoticed(player)) data.second(player.getUUID(), player.getX(), player.getZ());
        }
    }

    /** While a world starts nobody is in it yet, and the animals have to stay. */
    private static void lonely(ServerLevel world) {
        if (world.getServer()
            .getPlayerCount() == 0) {
            return;
        }
        List<Inhabitant> all = new ArrayList<>();
        for (Entity one : world.getAllEntities()) if (one instanceof Inhabitant inhabitant) all.add(inhabitant);
        for (Inhabitant one : all) {
            one.life()
                .leaveIfLonely();
        }
    }

    /** Its chunk goes to sleep. It is remembered before the chunk is saved, so that there will not be two of it. */
    public static void sleeps(Entity entity) {
        boolean isWorldClosing = !entity.level()
            .getServer()
            .isRunning();
        if (!isWorldClosing && entity.isAlive() && leavesWithChunk(entity)) LEAVING.add(entity);
    }

    private static boolean leavesWithChunk(Entity entity) {
        if (entity instanceof EntityRemains remains) {
            remains.leaveWithChunk();
            return true;
        }
        return entity instanceof Inhabitant inhabitant && inhabitant.life()
            .leaveWithChunk();
    }

    public static void close(ServerLevel world) {
        LEAVING.clear();
        Wildlife.forget(world);
        if (world.dimension() == Level.OVERWORLD) overworld = new Overworld();
    }
}
