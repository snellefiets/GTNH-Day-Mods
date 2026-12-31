package com.snellefiets.daycreatures.ground;

import java.util.List;
import java.util.Random;
import java.util.function.Function;

import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.life.AnimalLife;
import com.snellefiets.daycreatures.life.Habitat;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.mind.Weights;
import com.snellefiets.daycreatures.place.Arrival;
import com.snellefiets.daycreatures.place.HomesData;
import com.snellefiets.daycreatures.place.Wildlife;

/** Those that live on the ground appear somewhere in the grass, and otters in the water. */
public final class GroundArrival implements Arrival {

    // In blocks
    /** From the middle of a home of a player. */
    private static final double FROM_HOMES = 24;
    /** For each block that far around. */
    private static final double TRIES = 1.5;

    private final Species species;
    private final Function<Level, EntityGroundAnimal> kind;
    private final Landscape landscape;

    private GroundArrival(Species species, Function<Level, EntityGroundAnimal> kind, Landscape landscape) {
        this.species = species;
        this.kind = kind;
        this.landscape = landscape;
    }

    public static GroundArrival inTheGrass(Species species, Function<Level, EntityGroundAnimal> kind) {
        return new GroundArrival(species, kind, Landscape.MEADOW);
    }

    public static GroundArrival inTheWater(Species species, Function<Level, EntityGroundAnimal> kind) {
        return new GroundArrival(species, kind, Landscape.LAKE);
    }

    @Override
    public boolean isReady(Wildlife wildlife, double x, double z) {
        return Arrival.isLoaded(wildlife, x, z, landscape.around);
    }

    /** Any grass or water at all is enough. If there is too little of it, the animal leaves by itself. */
    @Override
    public boolean suits(Wildlife wildlife, double x, double z) {
        float part = landscape.share(wildlife.look, (int) Math.floor(x), (int) Math.floor(z));
        return part == Habitat.UNKNOWN || part > 0;
    }

    @Override
    public AnimalLife arrive(Level world, double x, double z) {
        Random random = Wildlife.of(world).random;
        int tries = (int) (landscape.around * TRIES);
        for (int i = 0; i < tries; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double distance = (double) landscape.around * i / tries;
            int blockX = (int) Math.floor(x + Math.cos(angle) * distance);
            int blockZ = (int) Math.floor(z + Math.sin(angle) * distance);
            if (!isHidden(world, blockX, blockZ)) continue;
            double feet = landscape.feet(Wildlife.of(world), blockX, blockZ);
            if (feet == Landscape.NONE) continue;
            EntityGroundAnimal animal = kind.apply(world);
            animal.snapTo(blockX + 0.5, feet, blockZ + 0.5, random.nextFloat() * 360, 0);
            return animal.life();
        }
        return null;
    }

    private boolean isHidden(Level world, int x, int z) {
        double nearest = Arrival.nearestPlayer(world, x, z);
        if (nearest < species.habits.unseen || nearest > Weights.AROUND) return false;
        List<double[]> homes = HomesData.of(world)
            .middles();
        for (double[] home : homes) if (Math.hypot(home[0] - x, home[1] - z) < FROM_HOMES) return false;
        return true;
    }
}
