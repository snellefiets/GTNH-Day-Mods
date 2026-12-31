package com.snellefiets.daycreatures.ground;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

import com.snellefiets.daycreatures.mind.Goal;
import com.snellefiets.daycreatures.mind.Journey;
import com.snellefiets.daycreatures.place.Walker.Gait;
import com.snellefiets.daycreatures.place.Waters.Way;

/** What an otter does all day. As long as there is no water it lives like the others on land. */
final class OtterPlans implements Plans {

    // In blocks per tick
    private static final double SWIMS = 0.09;
    private static final double ON_ITS_BACK = 0.05;
    private static final double DIVES = 0.12;
    /** In blocks. */
    private static final double SLEEPS_WITHIN = 1;
    private static final double AT_HOME = 4;

    // One in so many
    private static final int TRIP_ASHORE = 5;
    private static final int NAP_ASHORE = 4;
    private static final int FOR_FUN = 3;
    private static final int SWIMS_ON_BACK = 3;

    private final EntityOtter otter;
    private final Senses senses;
    private final GroundPlans onLand;
    private final WaterSpots spots;
    private final List<Act> plan = new ArrayList<>();

    OtterPlans(EntityOtter otter, Senses senses, GroundPlans onLand) {
        this.otter = otter;
        this.senses = senses;
        this.onLand = onLand;
        spots = otter.waterSpots();
    }

    @Override
    public List<Act> make(Goal goal, Journey journey) {
        plan.clear();
        if (goal == Goal.SPREAD) {
            Gait gait = new Gait(otter.manners.travels, AT_HOME, AT_HOME);
            plan.add(new WayAct(otter, () -> new double[] { journey.x, journey.z }, gait));
            return plan;
        }
        if (!otter.swims()) {
            plan.addAll(toWater(goal));
            if (plan.isEmpty()) return onLand.make(goal, journey);
        }
        inWater(goal);
        return plan;
    }

    /** From land, nothing if it rather stays there. */
    private List<Act> toWater(Goal goal) {
        if (goal == Goal.WATCH) return Collections.emptyList();
        return goal == Goal.FLEE ? spots.refuge(otter.manners.flees) : spots.intoWater(otter.manners.strolls);
    }

    private void inWater(Goal goal) {
        switch (goal) {
            case FLEE:
                plan.add(new SwimAwayAct(otter, senses::dangerAt, otter.manners.safe));
                plan.add(lookAround(5, 10).watch(senses.danger()));
                break;
            case HIDE:
                dive();
                plan.add(lookAround(3, 6).watch(senses.danger()));
                break;
            case WATCH:
                plan.add(lookAround(4, 8).watch(senses.danger()));
                break;
            case SLEEP:
                swimTo(spots::bed, GroundPose.SWIM, SWIMS);
                plan.add(
                    FloatAct.until(otter, GroundPose.FLOAT, onLand::wakesUp)
                        .driftsAtMost(SLEEPS_WITHIN));
                break;
            case REST:
                rest();
                break;
            case FORAGE:
                forage();
                break;
            default:
                explore();
        }
    }

    private boolean oneIn(int number) {
        return random().nextInt(number) == 0;
    }

    private Random random() {
        return otter.dice();
    }

    private FloatAct lookAround(int least, int most) {
        return FloatAct.seconds(otter, GroundPose.SWIM, least, most);
    }

    private void swimTo(Supplier<double[]> choice, GroundPose pose, double speed) {
        plan.add(new SwimAct(otter, choice, pose, speed));
    }

    private void dive() {
        plan.add(new DiveAct(otter, () -> spots.somewhere(Way.UNDER_WATER), DIVES));
    }

    private void rest() {
        boolean isInWater = plan.isEmpty();
        List<Act> ashore = isInWater && oneIn(NAP_ASHORE) ? spots.ashore(SWIMS) : new ArrayList<>();
        if (ashore.isEmpty()) {
            plan.add(FloatAct.seconds(otter, GroundPose.FLOAT, 20, 40));
        } else {
            plan.addAll(ashore);
            plan.add(StayAct.seconds(otter, GroundPose.CROUCH, 20, 40));
        }
    }

    /** About every second time it has caught something. */
    private void forage() {
        for (int dives = 2 + random().nextInt(4); dives > 0; dives--) {
            dive();
            plan.add(random().nextBoolean() ? FloatAct.seconds(otter, GroundPose.FLOAT_EAT, 8, 14) : lookAround(1, 3));
        }
    }

    private void explore() {
        boolean isInWater = plan.isEmpty();
        List<Act> ashore = isInWater && oneIn(TRIP_ASHORE) ? spots.ashore(SWIMS) : new ArrayList<>();
        if (!ashore.isEmpty()) {
            plan.addAll(ashore);
            plan.addAll(onLand.make(Goal.EXPLORE, null));
            return;
        }
        for (int ways = 1 + random().nextInt(3); ways > 0; ways--) {
            boolean onItsBack = oneIn(SWIMS_ON_BACK);
            swimTo(
                () -> spots.somewhere(Way.SURFACE),
                onItsBack ? GroundPose.FLOAT : GroundPose.SWIM,
                onItsBack ? ON_ITS_BACK : SWIMS);
        }
        if (oneIn(FOR_FUN)) dive();
        plan.add(lookAround(2, 5));
    }
}
