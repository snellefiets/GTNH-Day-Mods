package com.snellefiets.daycreatures.ground;

import net.minecraft.entity.Entity;

import com.snellefiets.daycreatures.order.Order;
import com.snellefiets.daycreatures.place.Result;
import com.snellefiets.daycreatures.place.Walker.Gait;

/** Goes behind somebody and stops when it is close. Never over by itself, unless the other one is gone. */
final class FollowAct extends Act {

    /** So much further away than it wants to be it gets going again, in blocks. */
    private static final double SLACK = 2;
    /** From here on it hurries. */
    private static final double BEHIND = 10;
    private static final double ANYWHERE = 100;

    private final Entity other;
    private final int distance;
    private Act act;
    /** Close enough, it only watches. */
    private boolean waits;

    FollowAct(EntityGroundAnimal animal, Order order) {
        super(animal);
        other = order.other;
        distance = order.blocks;
    }

    @Override
    double[] target() {
        return new double[] { other.posX, other.posZ };
    }

    @Override
    Result tick() {
        if (other.isDead || other.worldObj != animal.worldObj) return Result.FAILED;
        double away = Math.hypot(other.posX - animal.posX, other.posZ - animal.posZ);
        if (act == null || waits && away > distance + SLACK) {
            waits = away <= distance + SLACK;
            act = waits ? animal.moves()
                .watch(GroundPose.STAND, other) : follow(away);
            act.start();
        }
        if (act.tick() != Result.RUNNING) act = null;
        return Result.RUNNING;
    }

    private Act follow(double away) {
        double speed = away > BEHIND ? animal.manners.flees : animal.manners.travels;
        return animal.moves()
            .to(this::target, new Gait(speed, distance, ANYWHERE));
    }

    @Override
    boolean canStop() {
        return act == null || act.canStop();
    }
}
