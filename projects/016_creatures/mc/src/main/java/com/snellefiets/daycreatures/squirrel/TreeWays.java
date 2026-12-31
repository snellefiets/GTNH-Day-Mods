package com.snellefiets.daycreatures.squirrel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.snellefiets.daycreatures.tree.Lane;
import com.snellefiets.daycreatures.tree.Tree;

/** How it gets into another tree. As soon as it sets out the others know which one it takes. */
final class TreeWays {

    // In blocks
    private static final double AT_THE_FOOT = 0.7;
    private static final double CLOSE_TO_THE_FOOT = ClimbStep.MOUNT - 0.5;

    private final SquirrelMind mind;
    private final EntitySquirrel animal;
    private final Company company;
    private final Grip grip;
    private final Setbacks setbacks;
    /** The tree it takes up room at while it is on its way there. */
    private Tree claimed;

    TreeWays(SquirrelMind mind, Company company, Setbacks setbacks) {
        this.mind = mind;
        this.company = company;
        this.setbacks = setbacks;
        animal = mind.animal;
        grip = mind.grip;
    }

    void setOut(Tree next) {
        setbacks.setOut(next);
        claimed = next;
        company.member.setOut(
            next.middleX,
            next.middleZ,
            animal.level()
                .getGameTime());
    }

    /** It does not go there any more. */
    void giveUp() {
        claimed = null;
        company.member.stay();
    }

    void arrived(Tree tree) {
        if (claimed != null && claimed.sameAs(tree)) giveUp();
    }

    /** Through the crowns, or down and up again. */
    List<Step> to(Tree next) {
        setOut(next);
        Step cross = grip.inCrown() ? CrownStep.into(mind, next) : null;
        if (cross != null) return Collections.singletonList(cross);
        List<Step> steps = down();
        double angle = mind.random()
            .nextDouble() * Math.PI
            * 2;
        Lane lane = next.laneAwayFrom(next.middleX + Math.cos(angle), next.middleZ + Math.sin(angle));
        steps.addAll(up(next, lane, WalkStep.STROLL));
        return steps;
    }

    /** Nothing if it is on the ground. */
    List<Step> down() {
        List<Step> steps = new ArrayList<>();
        if (grip.tree() != null) steps.add(ClimbStep.down(mind));
        return steps;
    }

    /** Over the ground and up. Who plans this has to {@link #setOut} when it begins. */
    List<Step> up(Tree next, Lane lane, double speed) {
        double[] foot = { lane.x + 0.5, lane.z + 0.5 };
        List<Step> steps = new ArrayList<>();
        steps.add(new WalkStep(mind, () -> foot, speed, AT_THE_FOOT, CLOSE_TO_THE_FOOT));
        steps.add(speed == WalkStep.HURRY ? ClimbStep.hurryUp(mind, next, lane) : ClimbStep.up(mind, next, lane));
        return steps;
    }

    /** To a crown it can reach, if there is one. Otherwise it stays where it is. */
    List<Step> toACrown() {
        if (grip.inCrown()) return Collections.emptyList();
        Tree tree = grip.tree();
        if (tree != null && tree.reachesCrown() && grip.lane().reachesCrown) {
            return Collections.singletonList(ClimbStep.up(mind, tree, grip.lane()));
        }
        List<Tree> trees = mind.treesInReach();
        trees.removeIf(mind::failedLately);
        double[] here = { animal.getX(), animal.getZ() };
        Tree crown = TreeChoice.crown(trees, here, mind.random(), this::crowd);
        return crown == null ? down() : to(crown);
    }

    private double crowd(Tree tree) {
        return company.hasRoom(tree.middleX, tree.middleZ) ? 0 : SquirrelMind.TREE_RANGE;
    }
}
