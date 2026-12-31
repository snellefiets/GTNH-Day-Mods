package com.snellefiets.daycreatures.squirrel;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.place.Homes;
import com.snellefiets.daycreatures.place.HomesData;
import com.snellefiets.daycreatures.place.Shelter;
import com.snellefiets.daycreatures.place.Wildlife;
import com.snellefiets.daycreatures.tree.BlockLook;
import com.snellefiets.daycreatures.tree.Tree;

/** Whom or what a squirrel could go and see. Once a day is enough. */
final class Visits {

    // In blocks
    /** Visits end this far from the last tree. */
    private static final int RANGE = 48;
    private static final double AT_A_HOME = 2;
    private static final double AT_A_HUMAN = 4.5;
    /** From here on it need not get any closer if there is no way. */
    private static final double SEES_A_HUMAN = 16;
    private static final double NEXT_TO_HOME = 8;
    private static final String LAST_DAY = "LastVisitDay";

    /** A human outdoors, or the middle of a home. */
    private static final class Destination {

        /** {@code null} for a home. */
        final Player player;
        final double x;
        final double z;

        Destination(Player player, double x, double z) {
            this.player = player;
            this.x = x;
            this.z = z;
        }
    }

    private final SquirrelMind mind;
    private final EntitySquirrel animal;
    private final Company company;
    private long lastDay = -1;

    Visits(SquirrelMind mind, Company company) {
        this.mind = mind;
        this.company = company;
        animal = mind.animal;
    }

    boolean isPossible() {
        return lastDay != animal.life()
            .today() && !company.member.small && find() != null;
    }

    private void done() {
        lastDay = animal.life()
            .today();
        mind.needs.curiosity = 0;
        company.member.stay();
    }

    /** {@code null} if there is nobody and nothing. */
    private Destination find() {
        Level world = animal.level();
        double[] from = mind.grip.lastPlace();
        List<Destination> found = new ArrayList<>();
        for (Player player : world.players()) {
            boolean suits = Wildlife.isNoticed(player) && isOutdoors(player, from)
                && company.hasRoom(player.getX(), player.getZ());
            if (suits) found.add(new Destination(player, player.getX(), player.getZ()));
        }
        if (found.isEmpty() && world.dimension() == Level.OVERWORLD) {
            for (double[] home : homes(from)) found.add(new Destination(null, home[0], home[1]));
        }
        return found.isEmpty() ? null
            : found.get(
                mind.random()
                    .nextInt(found.size()));
    }

    /** There, a look around, and home again. Nothing if there is nobody to see any more. */
    List<Step> steps(TreeWays ways) {
        List<Step> steps = new ArrayList<>();
        Destination to = find();
        if (to == null) return steps;
        double[] from = mind.grip.lastPlace();
        Tree home = mind.grip.tree() != null ? mind.grip.tree()
            : TreeChoice.nearest(mind.wildlife().atlas.near(from[0], from[1], NEXT_TO_HOME), from);
        steps.addAll(ways.down());
        steps.add(to.player == null ? walkTo(to) : follow(to.player, from));
        steps.add(new ThenStep(mind, this::done));
        SitStep look = SitStep.seconds(mind, Pose.SIT, 10, 20);
        steps.add(to.player == null ? look : look.watch(to.player));
        if (home != null) {
            // Only from then on it is on its way home, and only then it is the fault of that tree if it fails
            steps.add(new ThenStep(mind, () -> ways.setOut(home)));
            steps.addAll(ways.up(home, home.laneAwayFrom(animal.getX(), animal.getZ()), WalkStep.STROLL));
        }
        company.member.setOut(
            to.x,
            to.z,
            animal.level()
                .getGameTime());
        return steps;
    }

    private WalkStep walkTo(Destination home) {
        double[] there = { home.x, home.z };
        return new WalkStep(mind, () -> there, WalkStep.STROLL, AT_A_HOME, Homes.REACH);
    }

    private WalkStep follow(Player player, double[] from) {
        return new WalkStep(mind, () -> {
            if (!isOutdoors(player, from)) return null;
            company.member.follow(player.getX(), player.getZ());
            return new double[] { player.getX(), player.getZ() };
        }, WalkStep.STROLL, AT_A_HUMAN, SEES_A_HUMAN);
    }

    private List<double[]> homes(double[] from) {
        List<double[]> found = new ArrayList<>();
        for (double[] home : HomesData.of(animal.level())
            .middles()) {
            if (isInReach(from, home[0], home[1]) && company.hasRoom(home[0], home[1])) found.add(home);
        }
        return found;
    }

    private static boolean isInReach(double[] from, double x, double z) {
        return (from[0] - x) * (from[0] - x) + (from[1] - z) * (from[1] - z) <= RANGE * RANGE;
    }

    private boolean isOutdoors(Player player, double[] from) {
        if (player.isRemoved() || player.level() != animal.level() || !isInReach(from, player.getX(), player.getZ())) {
            return false;
        }
        int x = (int) Math.floor(player.getX());
        int y = (int) Math.floor(player.getY() + 0.1);
        int z = (int) Math.floor(player.getZ());
        int ground = Shelter.surface(mind.wildlife().look, x, z);
        return ground >= BlockLook.BOTTOM && Math.abs(ground - y) <= 3
            && !Shelter.covered(mind.wildlife().look, x, y + 1, z);
    }

    void write(CompoundTag tag) {
        tag.putLong(LAST_DAY, lastDay);
    }

    void read(CompoundTag tag) {
        if (tag.contains(LAST_DAY)) lastDay = tag.getLongOr(LAST_DAY, 0);
    }
}
