package com.snellefiets.daycreatures.squirrel;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.Defaults;
import com.snellefiets.daycreatures.mind.Drift;
import com.snellefiets.daycreatures.mind.Journey;
import com.snellefiets.daycreatures.mind.Journey.Purpose;
import com.snellefiets.daycreatures.mind.Member;
import com.snellefiets.daycreatures.mind.Patience;
import com.snellefiets.daycreatures.mind.Weights;
import com.snellefiets.daycreatures.place.HomesData;
import com.snellefiets.daycreatures.tree.Tree;

/** When and where a squirrel moves, because there is no room for it or because it has a long way to go. */
final class Spreading {

    /** So far it runs at once if there is no tree to go to, in blocks. */
    static final double OPEN_WAY = 16;

    /** Not all of them leave in the same moment. */
    private static final int LEAVE_TICKS = 60;
    /** After it moved it stays at least this long. */
    private static final int SETTLED_TICKS = 20 * 20;
    /** After a failure it turns off by this many degrees. */
    private static final int TURN = 60;
    /** On a journey each tree brings it closer by at least this much, in blocks. */
    private static final double PROGRESS = 2;
    private static final int NOT_LEAVING = -1;

    private final SquirrelMind mind;
    private final EntitySquirrel animal;
    private final Company company;

    private int leaveAt = NOT_LEAVING;
    private int settledUntil;
    /** There was no room for it where it came from, and it has not found a new place yet. */
    private boolean homeless;
    private Journey journey;
    /** The one that brought it here, {@code null} if it belongs here by now. */
    private Journey last;
    /** The direction it is going, {@code null} before it left. */
    private double[] onward;
    private final double[] own;
    private double twist;
    private final Patience patience = new Patience();

    Spreading(SquirrelMind mind, Company company, Random random) {
        this.mind = mind;
        this.company = company;
        animal = mind.animal;
        double angle = random.nextDouble() * Math.PI * 2;
        own = new double[] { Math.cos(angle), Math.sin(angle) };
        twist = (random.nextDouble() * 2 - 1) * Weights.TWIST;
    }

    // When -------------------------------------------------------------------------------------

    boolean leavesNow() {
        return leaveAt >= 0 && animal.tickCount >= leaveAt;
    }

    boolean isAboutToLeave() {
        return leaveAt >= 0;
    }

    void leaveIn(int ticks) {
        leaveAt = animal.tickCount + ticks;
    }

    void leaveSoon() {
        if (leaveAt < 0 && isSettled()) {
            leaveIn(
                mind.random()
                    .nextInt(LEAVE_TICKS + 1));
        }
    }

    void stay() {
        leaveAt = NOT_LEAVING;
    }

    /** Long enough in one place to move again. */
    private boolean isSettled() {
        return animal.tickCount >= settledUntil && !isResting();
    }

    /** There is no way out of here, so it stays for now, no matter how many there are. */
    boolean isResting() {
        return patience.isResting(animal.tickCount);
    }

    /** It only sees how many there are once it is close. */
    boolean seesWhereItGoes() {
        return company.member.distanceToPlace(animal.getX(), animal.getZ()) <= Defaults.DISTANCE;
    }

    /** One with a name stays where it is, and so does one that has room by now. */
    void reconsider(boolean hasPlace) {
        if (company.member.named) journey = null;
        if (company.member.named || hasPlace) foundRoom();
    }

    /** If it was looking for a place, this is the one. */
    private void foundRoom() {
        if (!homeless) return;
        homeless = false;
        mind.roaming()
            .madeRoom();
    }

    boolean goesOn() {
        return (homeless || journey != null) && isSettled();
    }

    // Journeys ---------------------------------------------------------------------------------

    void setOut(Journey journey) {
        this.journey = journey;
        last = journey;
        homeless = false;
    }

    /** From now on it may go anywhere again. */
    void settle() {
        last = null;
    }

    boolean isUnderWay() {
        return journey != null;
    }

    boolean leadsBack(Tree tree) {
        return last != null && last.leadsBack(animal.getX(), animal.getZ(), tree.middleX, tree.middleZ);
    }

    boolean continuesJourney() {
        return journey != null && isSettled();
    }

    void travel(int ticks) {
        if (journey == null) return;
        journey.pass(ticks);
        boolean metSomebody = journey.purpose == Purpose.VISIT && company.isClose();
        if (!journey.over(animal.getX(), animal.getZ()) && !metSomebody) return;
        Journey ended = journey;
        journey = null;
        homeless = false;
        mind.roaming()
            .ended(ended);
    }

    /** Nothing keeps it here any more, and it has no other place yet. */
    boolean isHomeless() {
        return homeless;
    }

    // Where ------------------------------------------------------------------------------------

    /**
     * Away from the others and from the homes of the players, or on along its journey.
     *
     * @return {@code null} if there is no such tree, then it goes {@link #intoTheOpen}
     */
    Tree nextTree() {
        List<double[]> homes = homes();
        onward = journey == null ? awayFromOthers(homes) : towardsGoal();
        List<Tree> trees = mind.treesInReach();
        trees.removeIf(tree -> tree.sameAs(mind.grip.tree()) || mind.failedLately(tree) || leadsBack(tree));
        if (journey == null) {
            homeless = true;
            trees.removeIf(tree -> Drift.closerToHome(animal.getX(), animal.getZ(), tree.middleX, tree.middleZ, homes));
        }
        Tree best = null;
        double highest = journey == null ? Double.NEGATIVE_INFINITY : PROGRESS;
        for (Tree tree : company.withRoom(trees)) {
            double score = progress(tree);
            if (score <= highest) continue;
            highest = score;
            best = tree;
        }
        return best;
    }

    private double progress(Tree tree) {
        if (journey != null) {
            return journey.distance(animal.getX(), animal.getZ()) - journey.distance(tree.middleX, tree.middleZ);
        }
        return (tree.middleX - animal.getX()) * onward[0] + (tree.middleZ - animal.getZ()) * onward[1];
    }

    double[] intoTheOpen() {
        double length = journey == null ? OPEN_WAY : Math.min(OPEN_WAY, journey.distance(animal.getX(), animal.getZ()));
        return new double[] { animal.getX() + onward[0] * length, animal.getZ() + onward[1] * length };
    }

    private double[] towardsGoal() {
        double angle = Math.atan2(journey.z - animal.getZ(), journey.x - animal.getX());
        // Only turned off after something was in the way
        angle += Math.toRadians(patience.failures() * TURN);
        return new double[] { Math.cos(angle), Math.sin(angle) };
    }

    private double[] awayFromOthers(List<double[]> homes) {
        List<double[]> others = new ArrayList<>();
        for (Member other : company.herd()) if (other != company.member) others.add(new double[] { other.x, other.z });
        return Drift.direction(animal.getX(), animal.getZ(), own, others, homes, homeless ? onward : null, twist);
    }

    private List<double[]> homes() {
        return animal.level()
            .dimension() != Level.OVERWORLD ? new ArrayList<>()
                : HomesData.of(animal.level())
                    .middles();
    }

    // How it went ------------------------------------------------------------------------------

    void reachedTree() {
        patience.arrived(animal.getX(), animal.getZ());
        if (journey != null) return;
        settledUntil = animal.tickCount + SETTLED_TICKS;
        foundRoom();
    }

    void gotAway() {
        patience.arrived(animal.getX(), animal.getZ());
    }

    void failed() {
        twist += TURN;
        patience.failed(animal.getX(), animal.getZ(), animal.tickCount);
    }

    @Override
    public String toString() {
        return (homeless ? " homeless" : "")
            + (journey == null ? "" : String.format(" to %.0f %.0f", journey.x, journey.z));
    }
}
