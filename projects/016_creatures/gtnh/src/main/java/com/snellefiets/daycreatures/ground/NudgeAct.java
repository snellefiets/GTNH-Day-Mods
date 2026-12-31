package com.snellefiets.daycreatures.ground;

import com.snellefiets.daycreatures.animal.EntitySmallAnimal;
import com.snellefiets.daycreatures.place.Result;
import com.snellefiets.daycreatures.place.Walker;
import com.snellefiets.daycreatures.place.Walker.Gait;

/** A fox and a hedgehog: it nudges the ball, jumps back, tries once more and gives up. */
final class NudgeAct extends Act {

    private static final double SPEED = 0.6;
    // In blocks, from the middle of one to the middle of the other
    private static final double CLOSE = 0.85;
    private static final double CLOSE_ENOUGH = 1.3;

    // In ticks
    /** The hedgehog may still be on its way. */
    private static final int LOOKS_TICKS = 10;
    private static final int TOUCHES = 14;
    private static final int JUMPS_BACK = 18;
    private static final int LEAST_PAUSE = 25;
    private static final int MOST_PAUSE = 50;

    private static final double SHOVE = 0.09;
    private static final double JUMP_BACK = 0.3;
    private static final double JUMP_UP = 0.24;

    private final Hunt hunt;
    private int triesLeft;
    /** {@code null} as soon as it is there. */
    private Walker walker;
    private int ticks;
    private int pause;

    NudgeAct(EntityFox fox) {
        super(fox);
        hunt = fox.hunt();
        triesLeft = 2 + fox.getRNG()
            .nextInt(2);
    }

    @Override
    void start() {
        walkUp();
    }

    private void walkUp() {
        animal.setPose(GroundPose.STALK);
        walker = new Walker(animal, hunt::target, new Gait(SPEED, CLOSE, CLOSE_ENOUGH));
        ticks = 0;
    }

    @Override
    Result tick() {
        if (hunt.isLost()) {
            hunt.missed();
            return Result.FAILED;
        }
        EntitySmallAnimal hedgehog = hunt.prey();
        animal.getLookHelper()
            .setLookPositionWithEntity(hedgehog, 20, 40);
        if (pause > 0) return sitBack();
        return walker == null ? nudge(hedgehog) : walk();
    }

    private Result walk() {
        if (++ticks % LOOKS_TICKS == 0) walker.turn();
        Result result = walker.tick();
        if (result == Result.FAILED) {
            hunt.gaveUp();
            return result;
        }
        if (result == Result.DONE) {
            walker = null;
            ticks = 0;
        }
        return Result.RUNNING;
    }

    private Result nudge(EntitySmallAnimal hedgehog) {
        animal.setPose(GroundPose.NUDGE);
        ticks++;
        double dx = hedgehog.posX - animal.posX;
        double dz = hedgehog.posZ - animal.posZ;
        double distance = Math.max(0.1, Math.hypot(dx, dz));
        if (ticks == TOUCHES) hedgehog.addVelocity(dx / distance * SHOVE, 0, dz / distance * SHOVE);
        if (ticks < JUMPS_BACK) return Result.RUNNING;
        animal.setPose(GroundPose.STAND);
        animal.addVelocity(-dx / distance * JUMP_BACK, JUMP_UP, -dz / distance * JUMP_BACK);
        triesLeft--;
        pause = LEAST_PAUSE + animal.getRNG()
            .nextInt(MOST_PAUSE - LEAST_PAUSE + 1);
        return Result.RUNNING;
    }

    private Result sitBack() {
        if (--pause > 0) return Result.RUNNING;
        if (triesLeft > 0) {
            walkUp();
            return Result.RUNNING;
        }
        hunt.gaveUp();
        return Result.DONE;
    }
}
