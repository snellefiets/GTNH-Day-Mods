package com.snellefiets.daycreatures.arrive;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import com.snellefiets.daycreatures.DayCreaturesConfig;
import com.snellefiets.daycreatures.life.AnimalLife;
import com.snellefiets.daycreatures.life.Inhabitant;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.mind.Weights;
import com.snellefiets.daycreatures.place.Arrival;
import com.snellefiets.daycreatures.place.Wildlife;

/** Animals of a world without a life cycle: they come out of nowhere, and nobody remembers them. */
final class Drifters {

    private final World world;
    private final Random random;

    Drifters(World world, Random random) {
        this.world = world;
        this.random = random;
    }

    /** At most one, of any species that lives in such an area. */
    void comeTo(double x, double z) {
        Species species = Species.values()[random.nextInt(Species.values().length)];
        Arrival arrival = Arrivals.of(species);
        Wildlife wildlife = Wildlife.of(world);
        if (arrival == null || !arrival.isReady(wildlife, x, z) || !arrival.suits(wildlife, x, z)) return;
        AnimalLife life = arrival.arrive(world, x, z);
        if (life == null || !hasRoom(species, life.animal())) return;
        world.spawnEntityInWorld(life.animal());
    }

    /** Not too close to another one, and for none of the players too many. */
    private boolean hasRoom(Species species, Entity animal) {
        List<Entity> wild = wild(species);
        if (count(wild, animal, species.spacing()) > 0) return false;
        for (Object o : world.playerEntities) {
            EntityPlayer player = (EntityPlayer) o;
            boolean isAround = Math.hypot(player.posX - animal.posX, player.posZ - animal.posZ) <= Weights.AROUND;
            if (isAround && count(wild, player, Weights.AROUND) >= DayCreaturesConfig.mostAround(species)) return false;
        }
        return true;
    }

    private List<Entity> wild(Species species) {
        List<Entity> wild = new ArrayList<>();
        for (Object o : world.loadedEntityList) {
            if (!(o instanceof Inhabitant) || ((Entity) o).isDead) continue;
            Inhabitant one = (Inhabitant) o;
            if (one.species() == species && one.isWild()) wild.add((Entity) o);
        }
        return wild;
    }

    private static int count(List<Entity> all, Entity middle, double distance) {
        int count = 0;
        for (Entity one : all) if (Math.hypot(one.posX - middle.posX, one.posZ - middle.posZ) < distance) count++;
        return count;
    }
}
