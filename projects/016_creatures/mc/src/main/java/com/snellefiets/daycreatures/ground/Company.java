package com.snellefiets.daycreatures.ground;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.world.entity.Entity;

import com.snellefiets.daycreatures.mind.Member;
import com.snellefiets.daycreatures.place.Wildlife;

/** The others of its kind around an animal. Nobody leads them, and nobody belongs to a herd for good. */
final class Company {

    // In blocks
    private static final double SEES = 48;
    /** Closer to their middle than this is close enough. */
    private static final double TOGETHER = 7;
    /** For a bite each of them needs some room. */
    private static final double ROOM = 2.5;

    private final EntityGroundAnimal animal;
    /** Where the others are and where they are walking to, as x and z. Only filled for those that live in herds. */
    private final List<double[]> taken = new ArrayList<>();
    /** The middle of them, {@code null} if it is alone. */
    private double[] middle;

    Company(EntityGroundAnimal animal) {
        this.animal = animal;
    }

    /** Has a look at where they are now. */
    void look() {
        taken.clear();
        middle = null;
        List<EntityGroundAnimal> others = animal.manners.herd ? within(SEES) : Collections.emptyList();
        if (others.isEmpty()) return;
        middle = new double[2];
        for (EntityGroundAnimal other : others) {
            middle[0] += other.getX() / others.size();
            middle[1] += other.getZ() / others.size();
            taken.add(new double[] { other.getX(), other.getZ() });
            double[] target = other.mind()
                .target();
            if (target != null) taken.add(target);
        }
    }

    /** Says something to all others that can hear it. */
    void tell(Consumer<GroundMind> message) {
        for (EntityGroundAnimal other : within(animal.manners.hears)) message.accept(other.mind());
    }

    /** All others of its kind this close. */
    List<EntityGroundAnimal> within(double distance) {
        List<EntityGroundAnimal> close = new ArrayList<>();
        for (Member other : Wildlife.of(animal.level())
            .members(animal.species())) {
            if (other.number == animal.getId()) continue;
            if (other.distanceToPlace(animal.getX(), animal.getZ()) > distance) continue;
            Entity entity = animal.level()
                .getEntity(other.number);
            if (entity instanceof EntityGroundAnimal && entity.isAlive()) close.add((EntityGroundAnimal) entity);
        }
        return close;
    }

    /** How much further from the others than it likes this spot is, 0 if it is fine. */
    double detour(double[] spot) {
        return middle == null ? 0 : Math.max(0, Math.hypot(spot[0] - middle[0], spot[1] - middle[1]) - TOGETHER);
    }

    boolean isTaken(double[] spot) {
        for (double[] other : taken) if (Math.hypot(spot[0] - other[0], spot[1] - other[1]) < ROOM) return true;
        return false;
    }
}
