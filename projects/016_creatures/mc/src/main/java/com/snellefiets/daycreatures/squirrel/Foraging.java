package com.snellefiets.daycreatures.squirrel;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.snellefiets.daycreatures.life.Food;
import com.snellefiets.daycreatures.life.Habitat;
import com.snellefiets.daycreatures.life.LedgerData;
import com.snellefiets.daycreatures.life.LifeTask;
import com.snellefiets.daycreatures.mind.Weights;
import com.snellefiets.daycreatures.nut.Nut;
import com.snellefiets.daycreatures.nut.NutsData;
import com.snellefiets.daycreatures.nut.Seedling;
import com.snellefiets.daycreatures.nut.Site;
import com.snellefiets.daycreatures.place.HomesData;
import com.snellefiets.daycreatures.place.Shelter;
import com.snellefiets.daycreatures.tree.BlockLook;
import com.snellefiets.daycreatures.tree.Tree;

/** A meal on the ground: under its tree, or a nut from better times. If there is plenty, it buries one for later. */
final class Foraging {

    /** One out of so many meals it has a nut left. */
    private static final int ONE_LEFT = 4;
    private static final int TRIES = 6;
    // In blocks, from the tree
    private static final double CLOSEST = 2;
    private static final double SCATTER = 4;
    private static final double BURIES_CLOSEST = 7;
    private static final double BURIES_SCATTER = 10;
    /** One nut makes it so much fuller. */
    private static final float NUT = 0.15F;

    private final SquirrelMind mind;
    private final EntitySquirrel animal;

    Foraging(SquirrelMind mind) {
        this.mind = mind;
        animal = mind.animal;
    }

    /** @param tree the one it comes down from, {@code null} on the ground */
    List<Step> steps(Tree tree) {
        List<Step> steps = new ArrayList<>();
        double[] middle = tree == null ? new double[] { animal.getX(), animal.getZ() }
            : new double[] { tree.middleX, tree.middleZ };
        Nut nut = isShortOfFood() ? nuts().nuts.closest(middle[0], middle[1]) : null;
        if (nut == null) {
            nibble(steps, middle);
        } else {
            digUp(steps, nut);
        }
        if (tree != null && hasNutLeft()) bury(steps, tree);
        return steps;
    }

    private NutsData nuts() {
        return NutsData.of(animal.level());
    }

    private Random random() {
        return mind.random();
    }

    private void nibble(List<Step> steps, double[] middle) {
        for (int spots = 1 + random().nextInt(2); spots > 0; spots--) {
            double[] spot = null;
            for (int i = 0; i < TRIES && spot == null; i++) {
                double[] near = near(middle, CLOSEST, SCATTER);
                if (feet(near) >= BlockLook.BOTTOM) spot = near;
            }
            if (spot != null) steps.add(walkTo(spot, 0.8));
            steps.add(SitStep.seconds(mind, Pose.NIBBLE, 5, 10));
        }
    }

    private double[] near(double[] middle, double closest, double scatter) {
        double angle = random().nextDouble() * Math.PI * 2;
        double distance = closest + random().nextDouble() * scatter;
        return new double[] { middle[0] + Math.cos(angle) * distance, middle[1] + Math.sin(angle) * distance };
    }

    private int feet(double[] spot) {
        return Shelter.surface(mind.wildlife().look, (int) Math.floor(spot[0]), (int) Math.floor(spot[1]));
    }

    private WalkStep walkTo(double[] spot, double stop) {
        return new WalkStep(mind, () -> spot, WalkStep.STROLL, stop, 100);
    }

    // For bad times ----------------------------------------------------------------------------

    private boolean isShortOfFood() {
        if (!LifeTask.goesOn(animal.level())) return false;
        Habitat here = LedgerData.of(animal.level()).ledger.habitatAt(animal.getX(), animal.getZ());
        return animal.vitals().fed < Weights.HUNGRY || here != null && here.isShortOf(Food.NUTS);
    }

    private void digUp(List<Step> steps, Nut nut) {
        steps.add(new WalkStep(mind, () -> new double[] { nut.x + 0.5, nut.z + 0.5 }, WalkStep.STROLL, 0.6, 1.5));
        steps.add(new DigStep(mind, () -> {
            // Somebody else may have been faster
            if (nuts().remove(nut)) {
                animal.vitals()
                    .feed(NUT);
            }
        }));
        steps.add(SitStep.seconds(mind, Pose.NIBBLE, 6, 10));
    }

    private boolean hasNutLeft() {
        boolean isFull = LifeTask.goesOn(animal.level()) && animal.vitals().fed > Weights.WELL_FED;
        return isFull && !isShortOfFood() && random().nextInt(ONE_LEFT) == 0;
    }

    private void bury(List<Step> steps, Tree tree) {
        Seedling seedling = Seedling.of(animal.level(), tree);
        if (seedling == null) return;
        Site site = new Site(
            mind.wildlife().look,
            HomesData.of(animal.level())
                .middles());
        double[] middle = { tree.middleX, tree.middleZ };
        for (int i = 0; i < TRIES; i++) {
            double[] spot = near(middle, BURIES_CLOSEST, BURIES_SCATTER);
            int x = (int) Math.floor(spot[0]);
            int z = (int) Math.floor(spot[1]);
            int y = feet(spot);
            if (y < BlockLook.BOTTOM || !nuts().nuts.hasRoom(x, z) || !site.suits(x, y, z)) continue;
            steps.add(new WalkStep(mind, () -> new double[] { x + 0.5, z + 0.5 }, WalkStep.STROLL, 0.6, 1.5));
            steps.add(new DigStep(mind, () -> nuts().bury(new Nut(x, y, z, seedling))));
            return;
        }
    }
}
