package com.snellefiets.daycreatures.arrive;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.place.Population;
import com.snellefiets.daycreatures.place.Wildlife;
import com.snellefiets.daycreatures.world.Rules;

/**
 * Looks at the land around the players again and again, in areas that were explored long ago too. Minecraft's own
 * spawning is not involved, so our animals take no room away from others.
 */
final class Spawner {

    private static final int EVERY_TICKS = 100;
    private static final int LOOK_TICKS = 10;
    private static final int GIVE_UP_TICKS = 60 * 20;
    // From the player, in blocks
    private static final int NEAREST = 24;
    private static final int FURTHEST = 80;

    /** A place to look at as soon as the trees there are known. */
    private static final class Area {

        final double x;
        final double z;
        final long until;

        Area(double x, double z, long until) {
            this.x = x;
            this.z = z;
            this.until = until;
        }
    }

    private final List<Area> areas = new ArrayList<>();
    private final Random random = new Random();

    void tick(Level world, Wildlife wildlife, long now) {
        boolean allowed = Rules.letsAnimalsCome(world);
        if (allowed && areas.isEmpty() && now % EVERY_TICKS == 0) choose(world, now);
        if (now % LOOK_TICKS != 0) return;
        for (Iterator<Area> it = areas.iterator(); it.hasNext();) {
            Area area = it.next();
            boolean ready = wildlife.atlas.ready(area.x, area.z, Population.AREA);
            if (!ready && now <= area.until) continue;
            it.remove();
            if (!ready) continue;
            new Discovery(world, wildlife, random).look(area.x, area.z);
        }
    }

    private void choose(Level world, long now) {
        for (Player player : world.players()) {
            double angle = random.nextDouble() * Math.PI * 2;
            double distance = NEAREST + random.nextDouble() * (FURTHEST - NEAREST);
            areas.add(
                new Area(
                    player.getX() + Math.cos(angle) * distance,
                    player.getZ() + Math.sin(angle) * distance,
                    now + GIVE_UP_TICKS));
        }
    }
}
