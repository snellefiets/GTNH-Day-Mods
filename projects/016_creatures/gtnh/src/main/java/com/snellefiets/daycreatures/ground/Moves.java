package com.snellefiets.daycreatures.ground;

import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.BiPredicate;
import java.util.function.Supplier;

import net.minecraft.entity.Entity;

import com.snellefiets.daycreatures.order.Order;
import com.snellefiets.daycreatures.place.Shelter;
import com.snellefiets.daycreatures.place.Walker.Gait;
import com.snellefiets.daycreatures.place.Wildlife;
import com.snellefiets.daycreatures.tree.BlockLook;

/** How an animal gets around and rests. This is for all that stay on land. */
class Moves {

    private static final int TRIES = 16;

    final EntityGroundAnimal animal;

    Moves(EntityGroundAnimal animal) {
        this.animal = animal;
    }

    /** Who turns its goals into acts. */
    Plans plans(Senses senses, Spots spots) {
        return new GroundPlans(animal, senses, spots);
    }

    /** @param choice x and z or {@code null}, only asked when it sets out */
    Act to(Supplier<double[]> choice, Gait gait) {
        return new WalkAct(animal, choice, gait);
    }

    /** Between so many seconds and so many. */
    Act stay(GroundPose pose, int least, int most) {
        return StayAct.seconds(animal, pose, least, most);
    }

    /** Until somebody stops it. */
    Act stay(GroundPose pose) {
        return StayAct.until(animal, pose, () -> false);
    }

    /** The same, and it does not take its eyes off somebody. */
    Act watch(GroundPose pose, Entity other) {
        return StayAct.until(animal, pose, () -> false)
            .watch(other);
    }

    /** For a moment, where it is by then. */
    Act linger() {
        return stay(GroundPose.GRAZE, 3, 8);
    }

    /** Until somebody stops it. */
    List<Act> eat() {
        return Collections.singletonList(stay(GroundPose.GRAZE));
    }

    /**
     * Somewhere around a place where it likes to be.
     *
     * @param place  x and z
     * @param blocks at most so far from there
     * @return x and z, {@code null} if there is nothing like that
     */
    double[] near(double[] place, int blocks) {
        BlockLook look = Wildlife.of(animal.worldObj).look;
        return near(place, blocks, (x, z) -> Shelter.surface(look, (int) Math.floor(x), (int) Math.floor(z)) > 0);
    }

    final double[] near(double[] place, int blocks, BiPredicate<Double, Double> suits) {
        Random random = animal.getRNG();
        for (int i = 0; i < TRIES; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double distance = random.nextDouble() * blocks;
            double x = place[0] + Math.cos(angle) * distance;
            double z = place[1] + Math.sin(angle) * distance;
            if (suits.test(x, z)) return new double[] { x, z };
        }
        return null;
    }

    List<Act> flee(Entity enemy, Order order) {
        return Collections.singletonList(new FleeAct(animal, enemy, order, animal.room()));
    }
}
