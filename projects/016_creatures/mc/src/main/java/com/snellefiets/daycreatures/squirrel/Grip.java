package com.snellefiets.daycreatures.squirrel;

import net.minecraft.nbt.CompoundTag;

import com.snellefiets.daycreatures.tree.Foothold;
import com.snellefiets.daycreatures.tree.Lane;
import com.snellefiets.daycreatures.tree.Tree;

/** Where in a tree a squirrel holds on, and which trees it was in before. */
final class Grip {

    /** Saved worlds know it by this name, it must never change. */
    private static final String PERCHED = "Perched";

    private static final boolean BARK = false;
    private static final boolean CROWN = true;

    private final SquirrelMind mind;
    private final EntitySquirrel animal;
    final TreeMemory trees = new TreeMemory();
    /** {@code null} on the ground. */
    private Tree tree;
    private Lane lane;
    private boolean inCrown;
    private boolean perchedWhenSaved;

    Grip(SquirrelMind mind) {
        this.mind = mind;
        animal = mind.animal;
    }

    Tree tree() {
        return tree;
    }

    Lane lane() {
        return lane;
    }

    boolean inCrown() {
        return inCrown;
    }

    /** It holds on to the bark. */
    void holdBark(Tree tree, Lane lane) {
        hold(tree, lane, BARK);
    }

    /** It is in the leaves. */
    void holdCrown(Tree tree, Lane lane) {
        hold(tree, lane, CROWN);
        animal.attach(0, 0);
    }

    private void hold(Tree tree, Lane lane, boolean inCrown) {
        this.tree = tree;
        this.lane = lane;
        this.inCrown = inCrown;
        trees.add(tree);
    }

    void letGo() {
        tree = null;
        lane = null;
        inCrown = false;
        animal.detach();
        animal.setPose(Pose.RUN);
    }

    boolean stillHolds() {
        return Foothold.isAt(
            mind.wildlife().look,
            (int) Math.floor(animal.getX()),
            (int) Math.floor(animal.getY() + 0.1),
            (int) Math.floor(animal.getZ()));
    }

    /** Is the tree gone, or has somebody taken what it holds on to? */
    boolean isLost() {
        return tree == null || !stillHolds() || mind.wildlife().atlas.again(tree) == null;
    }

    /** Where it feels at home, as x and z. */
    double[] lastPlace() {
        if (tree != null) return new double[] { tree.middleX, tree.middleZ };
        int[] last = trees.last();
        if (last == null) return new double[] { animal.getX(), animal.getZ() };
        return new double[] { last[0] + 0.5, last[2] + 0.5 };
    }

    /**
     * After loading a world it is still where it was in its tree.
     *
     * @return what it goes on with, {@code null} if it just sits there
     */
    Step resume() {
        int[] last = trees.last();
        if (!perchedWhenSaved || last == null) return null;
        Perch perch = Perch.find(mind, last);
        if (perch == null) return null;
        if (perch.inCrown) {
            holdCrown(perch.tree, perch.lane);
            animal.setPose(Pose.SIT);
            return null;
        }
        holdBark(perch.tree, perch.lane);
        animal.attach(perch.lane.toTrunkX, perch.lane.toTrunkZ);
        animal.setPose(Pose.CLIMB_UP);
        return ClimbStep.up(mind, perch.tree, perch.lane);
    }

    void write(CompoundTag tag) {
        tag.putBoolean(PERCHED, tree != null);
        trees.write(tag);
    }

    void read(CompoundTag tag) {
        perchedWhenSaved = tag.getBooleanOr(PERCHED, false);
        trees.read(tag);
    }

    @Override
    public String toString() {
        return tree == null ? "" : " in " + tree;
    }
}
