package com.snellefiets.daycreatures.ground;

import net.minecraft.entity.Entity;

import com.snellefiets.daycreatures.order.Order;
import com.snellefiets.daycreatures.place.Result;
import com.snellefiets.daycreatures.place.Room;
import com.snellefiets.daycreatures.place.Walker;
import com.snellefiets.daycreatures.place.Walker.Gait;

/** Runs away as it was told. After every few blocks it looks again where to go. */
final class FleeAct extends Act {

    // In blocks
    private static final double LEG = 10;
    private static final double CUT = 1.5;
    private static final double ANYWHERE = 100;
    private static final int LOOKS_AHEAD = 24;
    /** With less than that a leg did not lead anywhere. */
    private static final double PROGRESS = 2;
    private static final int MOST_FAILURES = 4;

    private final Entity enemy;
    private final Order order;
    private final Room room;
    private Walker leg;
    private double[] goal;
    private double startX;
    private double startZ;
    private int failures;
    /** Whoever is told to run does so, even if the enemy is far away already. */
    private boolean hasRun;

    FleeAct(EntityGroundAnimal animal, Entity enemy, Order order, Room room) {
        super(animal);
        this.enemy = enemy;
        this.order = order;
        this.room = room;
    }

    @Override
    void start() {
        animal.setPose(GroundPose.STAND);
    }

    @Override
    double[] target() {
        return goal;
    }

    @Override
    Result tick() {
        if (leg == null) {
            if (hasRun && Math.hypot(animal.posX - enemy.posX, animal.posZ - enemy.posZ) >= order.blocks) {
                return Result.DONE;
            }
            if (failures >= MOST_FAILURES) return Result.FAILED;
            begin();
        }
        if (leg.tick() == Result.RUNNING) return Result.RUNNING;
        leg = null;
        boolean gotOn = Math.hypot(animal.posX - startX, animal.posZ - startZ) >= PROGRESS;
        failures = gotOn ? 0 : failures + 1;
        return Result.RUNNING;
    }

    private void begin() {
        hasRun = true;
        startX = animal.posX;
        startZ = animal.posZ;
        double angle = Math.atan2(animal.posZ - enemy.posZ, animal.posX - enemy.posX);
        double length = LEG;
        if (order.seeksRoom) {
            double[] feet = { animal.posX, animal.posY, animal.posZ };
            angle = room.widest(feet, angle, LOOKS_AHEAD);
            length = Math.max(1, Math.min(LEG, room.free(feet, angle, LOOKS_AHEAD)));
        }
        goal = new double[] { startX + Math.cos(angle) * length, startZ + Math.sin(angle) * length };
        leg = new Walker(animal, () -> goal, new Gait(animal.manners.flees, CUT, ANYWHERE));
    }
}
