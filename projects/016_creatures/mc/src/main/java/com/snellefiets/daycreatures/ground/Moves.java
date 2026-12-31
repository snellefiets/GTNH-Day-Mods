package com.snellefiets.daycreatures.ground;

import java.util.function.Supplier;

import net.minecraft.world.entity.Entity;

import com.snellefiets.daycreatures.place.Walker.Gait;

/** How an animal gets around and rests. This is for all that stay on land. */
class Moves {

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
}
