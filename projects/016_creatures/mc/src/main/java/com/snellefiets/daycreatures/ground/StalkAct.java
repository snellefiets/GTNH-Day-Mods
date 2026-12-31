package com.snellefiets.daycreatures.ground;

import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.place.Alarms.Alarm;
import com.snellefiets.daycreatures.place.Result;
import com.snellefiets.daycreatures.place.Walker;
import com.snellefiets.daycreatures.place.Walker.Gait;
import com.snellefiets.daycreatures.place.Wildlife;

/** Creeps up to its prey. */
final class StalkAct extends Act {

    private static final double SPEED = 0.6;
    /** From here it leaps or runs, in blocks. */
    private static final double TO_SMALL_ONES = 3.8;
    private static final double TO_OTHERS = 5.5;
    /** If its prey runs away earlier than that it is not worth it. */
    private static final double WORTH_IT = 10;
    private static final int LONGEST_TICKS = 45 * 20;
    private static final int LOOKS_TICKS = 20;
    /** Everybody is warned. How often it gives up then, 0 to 1. */
    private static final float GIVES_UP = 0.7F;

    private final Hunt hunt;
    private final Walker walker;
    private final long began;
    private int ticks;
    private boolean isWarned;

    StalkAct(EntityFox fox) {
        super(fox);
        hunt = fox.hunt();
        boolean isSmall = hunt.quarry() == Species.MOUSE || hunt.quarry() == Species.HEDGEHOG;
        double stop = isSmall ? TO_SMALL_ONES : TO_OTHERS;
        walker = new Walker(fox, hunt::target, new Gait(SPEED, stop, stop + 1));
        began = fox.level()
            .getGameTime();
    }

    @Override
    void start() {
        animal.setPose(GroundPose.STALK);
    }

    @Override
    Result tick() {
        if (hunt.isLost() || ++ticks > LONGEST_TICKS || isGivingUp()) return fail();
        if (hunt.isNoticed()) return hunt.distance() < WORTH_IT ? Result.DONE : fail();
        if (ticks % LOOKS_TICKS == 0) walker.turn();
        Result result = walker.tick();
        return result == Result.FAILED ? fail() : result;
    }

    private Result fail() {
        hunt.missed();
        return Result.FAILED;
    }

    private boolean isGivingUp() {
        if (isWarned) return false;
        long now = animal.level()
            .getGameTime();
        Alarm alarm = Wildlife.of(animal.level()).alarms.heardAt(animal.getX(), animal.getZ(), now);
        isWarned = alarm != null && alarm.time >= began && alarm.danger == animal.getId();
        return isWarned && animal.dice()
            .nextFloat() < GIVES_UP;
    }
}
