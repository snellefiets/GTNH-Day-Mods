package com.snellefiets.daycreatures.ground;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.mind.Goal;
import com.snellefiets.daycreatures.mind.Journey;
import com.snellefiets.daycreatures.place.Walker.Gait;

/** Turns a goal of an animal into what it does one after the other. */
final class GroundPlans implements Plans {

    // In blocks
    private static final double NEXT_BITE = 2;
    private static final double FURTHEST_BITE = 6;
    /** So far it carries what it caught. */
    private static final double AWAY = 8;
    private static final double FAR_AWAY = 16;
    private static final double THERE = 0.6;
    private static final double ANYWHERE = 100;
    private static final double AT_HOME = 4;
    /** One in so many ticks it wakes up in the morning. */
    private static final int SLEEPY = 200;

    private final EntityGroundAnimal animal;
    private final Senses senses;
    private final Spots spots;
    private final List<Act> plan = new ArrayList<>();

    GroundPlans(EntityGroundAnimal animal, Senses senses, Spots spots) {
        this.animal = animal;
        this.senses = senses;
        this.spots = spots;
    }

    @Override
    public List<Act> make(Goal goal, Journey journey) {
        plan.clear();
        switch (goal) {
            case FLEE:
                flee();
                break;
            case HIDE:
                hide();
                break;
            case WATCH:
                plan.add(sit(4, 8).watch(senses.danger()));
                break;
            case SLEEP:
                plan.add(StayAct.until(animal, animal.manners.bed, this::wakesUp));
                break;
            case REST:
                plan.add(stay(GroundPose.CROUCH, 20, 40));
                break;
            case SPREAD:
                plan.add(
                    new WalkAct(
                        animal,
                        new double[] { journey.x, journey.z },
                        new Gait(animal.manners.travels, AT_HOME, AT_HOME)));
                break;
            case FORAGE:
                forage();
                break;
            case HUNT:
                plan.addAll(hunt((EntityFox) animal));
                break;
            case EAT:
                wander(AWAY, FAR_AWAY, animal.manners.travels);
                plan.add(stay(GroundPose.EAT, 9, 14));
                break;
            default:
                explore();
        }
        return plan;
    }

    private StayAct stay(GroundPose pose, int least, int most) {
        return StayAct.seconds(animal, pose, least, most);
    }

    private StayAct sit(int least, int most) {
        return stay(GroundPose.SIT, least, most);
    }

    private void walk(double[] to, double speed) {
        if (to != null) plan.add(new WalkAct(animal, to, new Gait(speed, THERE, ANYWHERE)));
    }

    /** Somewhere at home, so far away. */
    private void wander(double nearest, double furthest, double speed) {
        plan.add(new WalkAct(animal, () -> spots.around(nearest, furthest), new Gait(speed, THERE, ANYWHERE)));
    }

    private void flee() {
        if (animal.manners.herd) {
            plan.add(new BoundAct(animal, senses));
            plan.add(sit(6, 14));
            return;
        }
        double[] cover = animal.manners.needsCover ? spots.cover(senses.awayFromDanger(), animal.manners.safe) : null;
        if (cover == null) {
            plan.add(new DashAct(animal, senses));
        } else {
            walk(cover, animal.manners.flees);
        }
        plan.add(stay(GroundPose.CROUCH, 6, 12));
        plan.add(sit(2, 4));
    }

    /** Rather where it is hard to see, if that is close. */
    private void hide() {
        if (animal.manners.curls) {
            plan.add(StayAct.until(animal, GroundPose.CURL, senses::isCalm));
            plan.add(sit(1, 3));
            return;
        }
        if (animal.manners.needsCover && !Cover.hides(animal)) {
            walk(spots.cover(senses.awayFromDanger(), FURTHEST_BITE), animal.manners.flees);
        }
        plan.add(StayAct.until(animal, GroundPose.CROUCH, () -> senses.reaction() == Wariness.Reaction.NONE));
        plan.add(stay(GroundPose.CROUCH, 1, 3));
        plan.add(sit(2, 4));
    }

    private void forage() {
        for (int bites = 2 + animal.dice()
            .nextInt(3); bites > 0; bites--) {
            wander(NEXT_BITE, FURTHEST_BITE, animal.manners.strolls);
            plan.add(stay(GroundPose.GRAZE, 4, 9));
        }
    }

    /** Whom, it already knows. */
    static List<Act> hunt(EntityFox fox) {
        return Arrays.asList(new StalkAct(fox), catching(fox));
    }

    private static Act catching(EntityFox fox) {
        switch (fox.hunt()
            .quarry()) {
            case MOUSE:
                return new PounceAct(fox);
            case HEDGEHOG:
                return new NudgeAct(fox);
            default:
                return new ChaseAct(fox);
        }
    }

    private void explore() {
        plan.add(sit(2, 6));
        wander(NEXT_BITE, animal.manners.roams, animal.manners.strolls);
        plan.add(sit(2, 5));
    }

    /** Asked again and again while it sleeps. */
    boolean wakesUp() {
        Level world = animal.level();
        boolean isNight = animal.manners.rhythm.sleeps(world.isBrightOutside(), world.getOverworldClockTime());
        return !isNight && animal.dice()
            .nextInt(SLEEPY) == 0;
    }
}
