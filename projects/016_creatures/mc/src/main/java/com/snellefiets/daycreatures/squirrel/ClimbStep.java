package com.snellefiets.daycreatures.squirrel;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import com.snellefiets.daycreatures.place.Result;
import com.snellefiets.daycreatures.tree.Lane;
import com.snellefiets.daycreatures.tree.StraightWay;
import com.snellefiets.daycreatures.tree.Tree;
import com.snellefiets.daycreatures.tree.WayOut;

/** Up a trunk into the crown, or head first down again. */
final class ClimbStep extends RailStep {

    /** From here it gets to the trunk by itself, even through low leaves. */
    static final double MOUNT = 3.5;

    private static final double MOUNT_HEIGHT = 2.5;

    private Tree tree;
    private Lane lane;
    private final boolean up;
    private boolean hurried;

    /** @param tree {@code null} to get down from where it is */
    private ClimbStep(SquirrelMind mind, Tree tree, Lane lane) {
        super(mind);
        this.tree = tree;
        this.lane = lane;
        up = tree != null;
    }

    static ClimbStep up(SquirrelMind mind, Tree tree, Lane lane) {
        return new ClimbStep(mind, tree, lane);
    }

    /** The same without a rest on the way. */
    static ClimbStep hurryUp(SquirrelMind mind, Tree tree, Lane lane) {
        ClimbStep step = up(mind, tree, lane);
        step.hurried = true;
        return step;
    }

    static ClimbStep down(SquirrelMind mind) {
        return new ClimbStep(mind, null, null);
    }

    /** Where the animal is on this lane, pressed against the bark. */
    static double barkX(Lane lane, EntitySquirrel animal) {
        return lane.x + 0.5 + lane.toTrunkX * (0.5 - animal.barkDistance());
    }

    static double barkZ(Lane lane, EntitySquirrel animal) {
        return lane.z + 0.5 + lane.toTrunkZ * (0.5 - animal.barkDistance());
    }

    @Override
    boolean plan() {
        if (!up) {
            tree = mind.grip.tree();
            lane = mind.grip.lane();
        }
        // The tree may have been felled or built up in the meantime
        tree = tree == null ? null : mind.wildlife().atlas.again(tree);
        if (tree == null) return false;
        Lane now = same(tree, lane);
        // The foot of this lane may be built up, from the crown any other one will do
        if (!up && mind.grip.inCrown() && (now == null || wayOut(now) == null)) now = nearestFromCrown();
        lane = now;
        if (lane == null) return false;
        return up ? planUp() : planDown();
    }

    private static Lane same(Tree tree, Lane lane) {
        for (Lane other : tree.lanes) {
            if (other.x == lane.x && other.z == lane.z
                && other.toTrunkX == lane.toTrunkX
                && other.toTrunkZ == lane.toTrunkZ) {
                return other;
            }
        }
        return null;
    }

    private Lane nearestFromCrown() {
        Lane best = null;
        double shortest = Double.MAX_VALUE;
        for (Lane other : tree.lanes) {
            double distance = Math.abs(other.x + 0.5 - animal.getX()) + Math.abs(other.z + 0.5 - animal.getZ());
            if (!other.reachesCrown || distance >= shortest || wayOut(other) == null) continue;
            shortest = distance;
            best = other;
        }
        return best;
    }

    private boolean planUp() {
        if (animal.isAttached()) {
            if (mind.grip.inCrown()) return true;
            if (hurried) hide();
        } else if (!mount()) {
            return false;
        }
        mind.holdBark(tree, lane);
        Leg climb = bark(lane, lane.exit, Pose.CLIMB_UP);
        climb.bursts = !hurried;
        if (lane.aside) leaf(lane.seatX + 0.5, lane.exit, lane.seatZ + 0.5);
        if (lane.reachesCrown) leaf(lane.seatX + 0.5, lane.seatY, lane.seatZ + 0.5);
        return true;
    }

    private List<int[]> wayOut(Lane lane) {
        return WayOut.find(mind.wildlife().look, lane);
    }

    private boolean planDown() {
        List<int[]> way = wayOut(lane);
        if (way == null) return false;
        if (mind.grip.inCrown()) {
            if (lane.aside) leaf(lane.seatX + 0.5, lane.exit, lane.seatZ + 0.5);
            leaf(barkX(lane, animal), lane.exit, barkZ(lane, animal));
            mind.holdBark(tree, lane);
        }
        bark(lane, lane.bottom, Pose.CLIMB_DOWN).bursts = true;
        // Off the trunk, and out of the low leaves if there are any
        for (int[] at : way) leaf(at[0] + 0.5, lane.bottom, at[1] + 0.5).leaves = way.size() > 1;
        return true;
    }

    private Leg bark(Lane lane, double y, Pose pose) {
        Leg leg = new Leg(barkX(lane, animal), y, barkZ(lane, animal), hurried ? HURRIED_SPEED : CLIMB_SPEED, pose);
        leg.trunkX = lane.toTrunkX;
        leg.trunkZ = lane.toTrunkZ;
        legs.add(leg);
        return leg;
    }

    /** From the ground to the foot of the trunk. */
    private boolean mount() {
        double x = lane.x + 0.5;
        double z = lane.z + 0.5;
        double dx = x - animal.getX();
        double dz = z - animal.getZ();
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (distance > MOUNT || Math.abs(animal.getY() - lane.bottom) > MOUNT_HEIGHT) return false;
        double height = Math.max(animal.getY(), lane.bottom);
        double[] from = { animal.getX(), animal.getZ() };
        double[] foot = { x, z };
        if (!StraightWay.isFree(mind.wildlife().look, (int) Math.floor(height + 0.1), from, foot)) return false;
        double speed = hurried ? 0.3 : 0.2;
        if (distance > 0.3) legs.add(new Leg(x, height, z, speed, Pose.RUN));
        if (height > lane.bottom + 0.1) legs.add(new Leg(x, lane.bottom, z, speed, Pose.RUN));
        legs.add(new Leg(barkX(lane, animal), lane.bottom, barkZ(lane, animal), speed, Pose.RUN));
        return true;
    }

    /** Around the trunk to the side away from the danger. */
    private void hide() {
        double[] danger = mind.dangers.place();
        Lane best = tree.laneAwayFrom(danger[0], danger[1]);
        if (best == null || best == lane) return;
        List<Lane> way = wayAround(best, (int) Math.floor(animal.getY() + 0.1));
        if (way.isEmpty()) return;
        around(way);
        lane = best;
    }

    /** From lane to lane at this height, empty if there is no way. */
    private List<Lane> wayAround(Lane goal, int y) {
        Map<Lane, Lane> before = new HashMap<>();
        Deque<Lane> open = new ArrayDeque<>();
        before.put(lane, null);
        open.add(lane);
        while (!open.isEmpty() && !before.containsKey(goal)) {
            Lane at = open.remove();
            for (Lane next : tree.lanes) {
                if (before.containsKey(next) || !beside(at, next, y)) continue;
                before.put(next, at);
                open.add(next);
            }
        }
        LinkedList<Lane> way = new LinkedList<>();
        if (!before.containsKey(goal)) return way;
        for (Lane at = goal; at != null; at = before.get(at)) way.addFirst(at);
        return way;
    }

    private void around(List<Lane> way) {
        for (int i = 1; i < way.size(); i++) {
            Lane from = way.get(i - 1);
            Lane to = way.get(i);
            if (from.toTrunkX != to.toTrunkX || from.toTrunkZ != to.toTrunkZ) {
                Leg corner = new Leg(
                    from.toTrunkX != 0 ? barkX(from, animal) : barkX(to, animal),
                    animal.getY(),
                    from.toTrunkX != 0 ? barkZ(to, animal) : barkZ(from, animal),
                    HURRIED_SPEED,
                    Pose.CLIMB_UP);
                corner.trunkX = from.toTrunkX;
                corner.trunkZ = from.toTrunkZ;
                legs.add(corner);
            }
            bark(to, animal.getY(), Pose.CLIMB_UP);
        }
    }

    /** Can it change from one lane to the other at this height? */
    private boolean beside(Lane a, Lane b, int y) {
        if (y < b.bottom || y > b.exit) return false;
        int dx = b.x - a.x;
        int dz = b.z - a.z;
        if (a.toTrunkX == b.toTrunkX && a.toTrunkZ == b.toTrunkZ) return Math.abs(dx) + Math.abs(dz) == 1;
        if (Math.abs(dx) != 1 || Math.abs(dz) != 1) return false;
        // The corner cell is beside both lanes, the other one is the trunk
        int cornerX = a.toTrunkX != 0 ? a.x : b.x;
        int cornerZ = a.toTrunkX != 0 ? b.z : a.z;
        return mind.wildlife().look.kind(cornerX, y, cornerZ)
            .passable();
    }

    @Override
    Result arrive() {
        if (!up) {
            mind.letGo();
        } else if (lane.reachesCrown) {
            mind.holdCrown(tree, lane);
        }
        return Result.DONE;
    }
}
