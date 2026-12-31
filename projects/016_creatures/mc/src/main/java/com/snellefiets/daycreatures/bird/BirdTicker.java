package com.snellefiets.daycreatures.bird;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

/** What happens in a world for all birds together. */
public final class BirdTicker {

    private static final BirdSpawner SPAWNER = new BirdSpawner();

    private BirdTicker() {}

    /** At the end of every tick. */
    public static void tick(ServerLevel world) {
        if (world.dimension() == Level.OVERWORLD) SPAWNER.tick(world);
        Aviary aviary = Aviary.known(world);
        if (aviary != null) aviary.tick();
    }

    public static void close(ServerLevel world) {
        Aviary.forget(world);
    }
}
