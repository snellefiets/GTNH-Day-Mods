package com.snellefiets.daycreatures.arrive;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import com.snellefiets.daycreatures.life.AnimalLife;
import com.snellefiets.daycreatures.life.Ledger;
import com.snellefiets.daycreatures.life.LedgerData;
import com.snellefiets.daycreatures.life.LifeRunner;
import com.snellefiets.daycreatures.life.Remembered;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.place.Arrival;
import com.snellefiets.daycreatures.place.Wildlife;

/** Animals the world remembers come back to life close to a player, but never in front of one. */
public final class Returning {

    private Returning() {}

    /** Once a second. One animal of each species at most comes back each time. */
    public static void tick(World world) {
        LedgerData data = LedgerData.of(world);
        List<Remembered> close = close(world, data.ledger);
        if (close.isEmpty()) return;
        Set<Species> done = EnumSet.noneOf(Species.class);
        Predicate<Remembered> hasRoom = LifeRunner.room(world);
        for (Remembered one : close) {
            // Out there more of them may live together. Whoever is too much looks for another home in the next round
            if (done.contains(one.species) || !hasRoom.test(one)) continue;
            Arrival arrival = Arrivals.of(one.species);
            Wildlife wildlife = Wildlife.of(world);
            if (!arrival.isReady(wildlife, one.x(), one.z())) continue;
            if (!arrival.suits(wildlife, one.x(), one.z())) {
                data.ledger.take(one.id);
                data.markDirty();
                continue;
            }
            AnimalLife life = arrival.arrive(world, one.x(), one.z());
            if (life == null) continue;
            data.ledger.take(one.id);
            data.markDirty();
            life.recall(one);
            world.spawnEntityInWorld(life.animal());
            done.add(one.species);
        }
    }

    /** Those close enough to a player. Whoever lags behind is calculated first, that takes about a second. */
    private static List<Remembered> close(World world, Ledger ledger) {
        Set<Remembered> close = new LinkedHashSet<>();
        for (Object o : world.playerEntities) {
            EntityPlayer player = (EntityPlayer) o;
            for (Species species : Species.values()) {
                double reach = species.habits.appears;
                ledger.around(player.posX, player.posZ, reach, one -> {
                    boolean isClose = Math.hypot(player.posX - one.x(), player.posZ - one.z()) <= reach;
                    if (one.species == species && isClose && one.vitals.round >= ledger.round) close.add(one);
                });
            }
        }
        return new ArrayList<>(close);
    }
}
