package com.snellefiets.daycreatures.goose;

import java.util.List;
import java.util.Random;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.Defaults;
import com.snellefiets.daycreatures.place.Rain;
import com.snellefiets.daycreatures.place.Wildlife;

/** Lets a flock pass over somebody every few days. */
public final class WildGeese {

    private final FlockTimer timer = new FlockTimer(new Random());

    /** Once per tick, only in the Overworld. */
    public void tick(Level world) {
        List<? extends Player> players = world.players();
        if (players.isEmpty()) return;
        Player player = players.get(Wildlife.of(world).random.nextInt(players.size()));
        boolean canFly = world.isBrightOutside() && !Rain.isFallingOn(player);
        if (!timer.tick(Defaults.DAYS_BETWEEN_FLOCKS, canFly)) return;
        EntityWildGeese flock = new EntityWildGeese(world);
        flock.setPos(player.getX(), player.getY(), player.getZ());
        world.addFreshEntity(flock);
    }
}
