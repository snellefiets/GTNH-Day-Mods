package com.snellefiets.daycreatures.squirrel;

import java.util.ArrayList;
import java.util.List;

import com.snellefiets.daycreatures.mind.Goal;
import com.snellefiets.daycreatures.mind.Needs;
import com.snellefiets.daycreatures.mind.Weights;
import com.snellefiets.daycreatures.order.Order;
import com.snellefiets.daycreatures.tree.Tree;

/** Turns a goal of a squirrel into what it does one after the other. */
final class SquirrelPlans {

    // In blocks
    private static final double RUNS_AWAY = 12;
    private static final double THERE = 1;
    private static final double CLOSE_TO_ORDER = 2.5;
    private static final double ANYWHERE = 100;
    /** One in so many ticks it wakes up in the morning. */
    private static final int SLEEPY = 200;

    private final SquirrelMind mind;
    private final EntitySquirrel animal;
    private final Needs needs;
    private final Company company;
    private final Spreading spreading;
    private final Roaming roaming;
    private final Visits visits;
    private final TreeWays ways;
    private final Grip grip;
    private final List<Step> plan = new ArrayList<>();

    SquirrelPlans(SquirrelMind mind, Company company, Visits visits, TreeWays ways) {
        this.mind = mind;
        this.company = company;
        this.visits = visits;
        this.ways = ways;
        animal = mind.animal;
        needs = mind.needs;
        spreading = mind.spreading();
        roaming = mind.roaming();
        grip = mind.grip;
    }

    /**
     * What comes before everything it wants: out of a place where it cannot stay, and a look around for trees.
     *
     * @param foundNoWay it just tried to get somewhere on foot, in vain
     * @return {@code null} if there is nothing like that
     */
    Step first(boolean foundNoWay) {
        Step rescue = animal.isAttached() ? null : Rescue.find(mind, foundNoWay);
        if (rescue != null) return rescue;
        boolean isLooking = !mind.wildlife().atlas.ready(animal.posX, animal.posZ, SquirrelMind.TREE_RANGE);
        boolean waits = isLooking && !mind.isAfraid()
            && mind.treesInReach()
                .isEmpty();
        return waits ? SitStep.seconds(mind, Pose.SIT, 1, 2) : null;
    }

    List<Step> make(Goal goal) {
        plan.clear();
        switch (goal) {
            case FLEE:
                flee();
                break;
            case SLEEP:
                plan.addAll(ways.toACrown());
                plan.add(SitStep.until(mind, Pose.SLEEP, this::wakesUp));
                then(() -> needs.tiredness = 0);
                break;
            case REST:
                plan.addAll(ways.toACrown());
                sit(20, 40);
                then(() -> needs.tiredness = 0);
                break;
            case FORAGE:
                plan.addAll(ways.down());
                plan.addAll(new Foraging(mind).steps(grip.tree()));
                then(() -> needs.hunger = 0);
                break;
            case VISIT:
                plan.addAll(visits.steps(ways));
                break;
            case SPREAD:
                spread();
                break;
            default:
                explore();
        }
        return plan;
    }

    /** Somebody has told it to go there. */
    List<Step> follow(Order order, Runnable done) {
        plan.clear();
        plan.addAll(ways.down());
        double speed = order.hurries ? WalkStep.HURRY : WalkStep.STROLL;
        plan.add(new WalkStep(mind, order::goal, speed, THERE, CLOSE_TO_ORDER));
        then(done);
        sit(2, 5);
        return plan;
    }

    private void then(Runnable action) {
        plan.add(new ThenStep(mind, action));
    }

    private void sit(int least, int most) {
        plan.add(SitStep.seconds(mind, Pose.SIT, least, most));
    }

    private boolean wakesUp() {
        return animal.worldObj.isDaytime() && mind.random()
            .nextInt(SLEEPY) == 0;
    }

    private boolean isCalm() {
        return needs.fear < Weights.CALM;
    }

    private void flee() {
        if (grip.tree() != null) {
            if (!grip.inCrown()) plan.add(ClimbStep.hurryUp(mind, grip.tree(), grip.lane()));
            plan.add(SitStep.until(mind, Pose.SIT, this::isCalm));
            return;
        }
        double[] here = { animal.posX, animal.posZ };
        double[] danger = mind.dangers.place();
        Tree refuge = TreeChoice.refuge(mind.treesInReach(), here, danger, mind::failedLately);
        if (refuge == null) {
            runAway(here, danger);
            return;
        }
        ways.setOut(refuge);
        plan.addAll(ways.up(refuge, refuge.laneAwayFrom(danger[0], danger[1]), WalkStep.HURRY));
        plan.add(SitStep.until(mind, Pose.SIT, this::isCalm));
    }

    private void runAway(double[] here, double[] danger) {
        double x = here[0] - danger[0];
        double z = here[1] - danger[1];
        double length = Math.max(0.1, Math.hypot(x, z));
        double[] to = { here[0] + x / length * RUNS_AWAY, here[1] + z / length * RUNS_AWAY };
        plan.add(new WalkStep(mind, () -> to, WalkStep.HURRY, THERE, ANYWHERE));
    }

    private void explore() {
        Tree next = roaming.nextTree(grip.trees);
        // The only tree around: it stays there
        plan.addAll(next == null ? ways.toACrown() : ways.to(next));
        then(() -> needs.curiosity = 0);
        sit(10, 20);
    }

    /** One tree at a time. */
    private void spread() {
        Tree next = spreading.nextTree();
        if (next != null) {
            plan.addAll(ways.to(next));
            then(spreading::reachedTree);
            sit(2, 5);
            return;
        }
        plan.addAll(ways.down());
        double[] to = spreading.intoTheOpen();
        plan.add(new WalkStep(mind, () -> to, WalkStep.STROLL, THERE, Spreading.OPEN_WAY / 2));
        then(spreading::gotAway);
        company.member.setOut(to[0], to[1], animal.worldObj.getTotalWorldTime());
    }
}
