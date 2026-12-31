package com.snellefiets.daycreatures.ground;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.entity.Entity;

import com.snellefiets.daycreatures.order.Order;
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

    @Override
    Act linger() {
        return new LaterAct(
            otter,
            () -> true,
            () -> otter.swims() ? FloatAct.seconds(otter, GroundPose.FLOAT, 3, 8) : super.linger());
    }

    /** It lives on fish, so it goes into the water for that if there is any close by. */
    @Override
    List<Act> eat() {
        List<Act> plan = new ArrayList<>();
        if (!otter.swims()) {
            plan.addAll(
                otter.waterSpots()
                    .intoWater(otter.manners.strolls));
            if (plan.isEmpty()) return super.eat();
        }
        plan.add(
            otter.waterSpots()
                .dive());
        plan.add(FloatAct.seconds(otter, GroundPose.FLOAT_EAT, 8, 14));
        return plan;
    }

    /** Rather in the water. */
    @Override
    double[] near(double[] place, int blocks) {
        double[] spot = near(place, blocks, otter.waterSpots()::isOpen);
        return spot == null ? super.near(place, blocks) : spot;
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

    /** Into the water first, if it gets there straight away. */
    @Override
    List<Act> flee(Entity enemy, Order order) {
        List<Act> plan = new ArrayList<>();
        if (!otter.swims()) {
            plan.addAll(
                otter.waterSpots()
                    .refuge(otter.manners.flees));
            if (plan.isEmpty()) return super.flee(enemy, order);
        }
        plan.add(new SwimAwayAct(otter, () -> new double[] { enemy.posX, enemy.posZ }, order.blocks));
        return plan;
    }
}
