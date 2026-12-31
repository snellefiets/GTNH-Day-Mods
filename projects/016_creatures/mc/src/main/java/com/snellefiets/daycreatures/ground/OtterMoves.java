package com.snellefiets.daycreatures.ground;

import java.util.function.Supplier;

import net.minecraft.world.entity.Entity;

import com.snellefiets.daycreatures.place.Walker.Gait;

/** Over land and water, and in the water it rests on its back. */
final class OtterMoves extends Moves {

    private final EntityOtter otter;

    OtterMoves(EntityOtter otter) {
        super(otter);
        this.otter = otter;
    }

    @Override
    Plans plans(Senses senses, Spots spots) {
        return new OtterPlans(otter, senses, new GroundPlans(otter, senses, spots));
    }

    @Override
    Act to(Supplier<double[]> choice, Gait gait) {
        return new WayAct(otter, choice, gait);
    }

    @Override
    Act stay(GroundPose pose, int least, int most) {
        return otter.swims() ? FloatAct.seconds(otter, inWater(pose), least, most) : super.stay(pose, least, most);
    }

    @Override
    Act stay(GroundPose pose) {
        return otter.swims() ? FloatAct.until(otter, inWater(pose), () -> false) : super.stay(pose);
    }

    @Override
    Act watch(GroundPose pose, Entity other) {
        if (!otter.swims()) return super.watch(pose, other);
        return FloatAct.until(otter, GroundPose.SWIM, () -> false)
            .watch(other);
    }

    private static GroundPose inWater(GroundPose pose) {
        switch (pose) {
            case CROUCH:
                return GroundPose.FLOAT;
            case GRAZE:
                return GroundPose.FLOAT_EAT;
            default:
                return GroundPose.SWIM;
        }
    }
}
