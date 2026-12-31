package com.snellefiets.daycreatures.squirrel;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.nbt.CompoundTag;

import com.snellefiets.daycreatures.life.Individual;
import com.snellefiets.daycreatures.mind.Journey;
import com.snellefiets.daycreatures.mind.Journey.Purpose;
import com.snellefiets.daycreatures.mind.Weights;
import com.snellefiets.daycreatures.tree.Tree;

/** Where a squirrel lives, and which tree it goes to next. Now and then it leaves its home for a visit. */
public final class Roaming {

    private static final String HOME_X = "HomeX";
    private static final String HOME_Z = "HomeZ";
    /** So far outside its home it turns back, in blocks. */
    private static final double OUTSIDE = Weights.HOME + 8;
    /** Further away than on any journey, in blocks: somebody carried it here. */
    private static final double CARRIED = 256;

    private final SquirrelMind mind;
    private final EntitySquirrel animal;
    private final Company company;
    private final Spreading spreading;
    /** The middle of its home as x and z, {@code null} until it has one. */
    private double[] home;
    /** Where the one lives that it visits, {@code null} if it does not. */
    private double[] host;
    private int visitUntil;

    Roaming(SquirrelMind mind, Company company, Spreading spreading) {
        this.mind = mind;
        this.company = company;
        this.spreading = spreading;
        animal = mind.animal;
    }

    // Home -------------------------------------------------------------------------------------

    /** As x and z. If it does not have one yet, it is right here. */
    public double[] home() {
        if (home == null) home = here();
        return home;
    }

    void setHome(double x, double z) {
        home = new double[] { x, z };
    }

    private double[] here() {
        return new double[] { animal.getX(), animal.getZ() };
    }

    private void settleHere() {
        home = here();
        animal.vitals().arrived = animal.level()
            .getGameTime();
    }

    private double distanceToHome() {
        return Math.hypot(animal.getX() - home()[0], animal.getZ() - home()[1]);
    }

    // Journeys ---------------------------------------------------------------------------------

    /** For good. */
    void moveTo(Individual decided) {
        host = null;
        setHome(decided.goalX, decided.goalZ);
        spreading.setOut(new Journey(Purpose.MOVE, here(), home));
    }

    void visit(Individual decided) {
        home();
        host = null;
        spreading.setOut(new Journey(Purpose.VISIT, here(), new double[] { decided.goalX, decided.goalZ }));
    }

    public boolean isVisiting() {
        return host != null;
    }

    /** It got there, or it gave up. */
    void ended(Journey journey) {
        if (journey.purpose == Purpose.VISIT) {
            boolean metSomebody = company.isClose() || journey.isThere(animal.getX(), animal.getZ());
            if (!metSomebody) return;
            host = new double[] { journey.x, journey.z };
            visitUntil = animal.tickCount + Weights.VISIT_TICKS;
        } else if (distanceToHome() > OUTSIDE) {
            settleHere();
        }
    }

    /** There were too many where it was, and now it is somewhere else. */
    void madeRoom() {
        if (isVisiting()) {
            host = null;
        } else if (distanceToHome() > OUTSIDE) {
            settleHere();
        }
    }

    /** Sends it home if it has nothing left to do out here. */
    void reconsider() {
        if (isVisiting() && animal.tickCount >= visitUntil) host = null;
        // Whoever is looking for room must not run back into the crowd
        if (spreading.isHomeless()) return;
        double distance = distanceToHome();
        if (distance > CARRIED) {
            settleHere();
        } else if (distance > OUTSIDE && !isVisiting() && !spreading.isUnderWay()) {
            spreading.setOut(new Journey(Purpose.RETURN, here(), home));
        }
    }

    // The next tree ----------------------------------------------------------------------------

    /** {@code null} if there is no other one. */
    Tree nextTree(TreeMemory known) {
        if (company.followsParent()) return company.besideParent();
        List<Tree> trees = mind.treesInReach();
        trees.removeIf(tree -> tree.sameAs(mind.grip.tree()) || mind.failedLately(tree) || spreading.leadsBack(tree));
        trees = company.withRoom(trees);
        trees = isVisiting() ? within(trees, host) : byItself(trees);
        List<Tree> fresh = TreeChoice.fresh(trees, known, here());
        return fresh.isEmpty() ? known.oldestOf(trees) : oneOf(fresh);
    }

    /** Those at home, if possible away from the others. */
    private List<Tree> byItself(List<Tree> trees) {
        List<Tree> atHome = within(trees, home());
        List<Tree> lonely = new ArrayList<>(atHome);
        lonely.removeIf(tree -> !company.isAlone(tree));
        return lonely.isEmpty() ? atHome : lonely;
    }

    /** Those that belong to this home, all of them if it is somewhere else. */
    private static List<Tree> within(List<Tree> trees, double[] home) {
        List<Tree> close = new ArrayList<>(trees);
        close.removeIf(tree -> tree.distance(home[0], home[1]) > Weights.HOME);
        return close.isEmpty() ? trees : close;
    }

    /** One of the closer ones. A guest stays with the one it visits. */
    private Tree oneOf(List<Tree> fresh) {
        Tree beside = isVisiting() ? company.oneBesideMate(fresh) : null;
        return beside != null ? beside : TreeChoice.oneOfTheClosest(fresh, mind.random());
    }

    // Saving -----------------------------------------------------------------------------------

    /** A visit is over when the world is saved and loaded, then it is on its way home. */
    void write(CompoundTag tag) {
        // It may be saved before it was put anywhere
        if (home == null) return;
        tag.putDouble(HOME_X, home[0]);
        tag.putDouble(HOME_Z, home[1]);
    }

    void read(CompoundTag tag) {
        if (tag.contains(HOME_X)) setHome(tag.getDoubleOr(HOME_X, 0), tag.getDoubleOr(HOME_Z, 0));
    }

    @Override
    public String toString() {
        return String.format(" home %.0f %.0f", home()[0], home()[1]) + (isVisiting() ? " visiting" : "");
    }
}
