package com.snellefiets.daylift.ride;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

import net.minecraft.util.MathHelper;

import com.snellefiets.daylift.track.StopPoint;

/**
 * The route that the platform drives on, as a line: a position is a number and says how far along it is. It drives both
 * ways, with a heading of 1 towards larger numbers and of -1 towards smaller ones. If the route changes on the way,
 * every place keeps its number, so nothing jumps on the screen.
 */
public final class Route {

    /** This many stop points stay behind it, for rolling back and for a client that lags behind. */
    private static final int BEHIND = 16;

    private final double cornerLength;
    private final List<Stop> stops;
    private final boolean[] snaps;
    private final double[] positions;
    private final int[] blocks;
    /** Up to there the rider has turned by this much at wall corners. */
    private final double[] viewTurn;
    /** Up to there the cart has turned by this much on the floor towards a wall. */
    private final double[] footTurn;

    /** A stop whose place is known already. All others follow from it. */
    private static final class Anchor {

        final int index;
        final double position;
        final double viewTurn;

        Anchor(int index, double position, double viewTurn) {
            this.index = index;
            this.position = position;
            this.viewTurn = viewTurn;
        }
    }

    /** Where the platform is while its route changes. */
    static final class Change {

        final double position;
        final int heading;
        /** Number of the stop after which it goes on differently. */
        final int anchor;

        Change(double position, int heading, int anchor) {
            this.position = position;
            this.heading = heading;
            this.anchor = anchor;
        }
    }

    private Route(double cornerLength, List<Stop> stops, boolean[] snaps, Anchor anchor) {
        this.cornerLength = cornerLength;
        this.stops = stops;
        this.snaps = snaps;
        positions = new double[stops.size()];
        blocks = new int[stops.size()];
        viewTurn = new double[stops.size()];
        footTurn = new double[stops.size()];
        positions[anchor.index] = anchor.position;
        viewTurn[anchor.index] = anchor.viewTurn;
        for (int i = anchor.index + 1; i < stops.size(); i++) {
            positions[i] = positions[i - 1] + length(i - 1);
            blocks[i] = blocks[i - 1] + Step.blocks(stops.get(i - 1), stops.get(i));
            viewTurn[i] = viewTurn[i - 1] + viewTurn(i - 1);
            footTurn[i] = footTurn[i - 1] + footTurn(i - 1);
        }
        for (int i = anchor.index - 1; i >= 0; i--) {
            positions[i] = positions[i + 1] - length(i);
            blocks[i] = blocks[i + 1] - Step.blocks(stops.get(i), stops.get(i + 1));
            viewTurn[i] = viewTurn[i + 1] - viewTurn(i);
            footTurn[i] = footTurn[i + 1] - footTurn(i);
        }
    }

    private double length(int i) {
        return Step.length(stops.get(i), stops.get(i + 1), cornerLength);
    }

    private double viewTurn(int i) {
        Stop a = stops.get(i);
        Stop b = stops.get(i + 1);
        return Step.isWallCorner(a.point, b.point) ? Step.rotation(a, b) : 0;
    }

    private double footTurn(int i) {
        Stop a = stops.get(i);
        Stop b = stops.get(i + 1);
        return Step.isWallCorner(a.point, b.point) ? 0 : Step.rotation(a, b);
    }

    /** It stands at this stop, the position is 0. */
    static Route standing(Stop stop, double cornerLength) {
        return new Route(cornerLength, Collections.singletonList(stop), new boolean[1], new Anchor(0, 0, 0));
    }

    /** The way it arrives at the client. */
    static Route received(double cornerLength, List<Stop> stops, boolean[] snaps, double firstPosition) {
        return new Route(cornerLength, stops, snaps, new Anchor(0, firstPosition, 0));
    }

    /**
     * From here on it goes differently. What lies behind it stays.
     *
     * @param after   all stops after the anchor
     * @param snapsAt where it snaps after releasing
     */
    Route changed(Change change, List<Stop> after, double newCornerLength, Predicate<StopPoint> snapsAt) {
        int anchor = change.anchor;
        List<Stop> all = new ArrayList<>();
        int newAnchor;
        if (change.heading > 0) {
            int from = Math.max(0, Math.min(anchor, back(change.position)) - BEHIND);
            all.addAll(stops.subList(from, anchor + 1));
            newAnchor = anchor - from;
            all.addAll(after);
        } else {
            all.addAll(after);
            Collections.reverse(all);
            newAnchor = all.size();
            int to = Math.min(stops.size(), Math.max(anchor, front(change.position)) + BEHIND + 1);
            all.addAll(stops.subList(anchor, to));
        }
        boolean[] snapsThere = new boolean[all.size()];
        for (int i = 0; i < snapsThere.length; i++) snapsThere[i] = snapsAt.test(all.get(i).point);
        Anchor samePlace = new Anchor(newAnchor, positions[anchor], viewTurn[anchor]);
        return new Route(newCornerLength, all, snapsThere, samePlace);
    }

    double cornerLength() {
        return cornerLength;
    }

    // region Stops at a position

    int count() {
        return stops.size();
    }

    public Stop stop(int index) {
        return stops.get(index);
    }

    public double position(int index) {
        return positions[index];
    }

    boolean snapsAt(int index) {
        return snaps[index];
    }

    /** The end of the route with this heading. */
    double end(int heading) {
        return positions[heading > 0 ? positions.length - 1 : 0];
    }

    /** The first stop that it has not yet left behind going forwards. If it stands at one, it is this one. */
    int front(double position) {
        int i = 0;
        while (i < positions.length - 1 && positions[i] < position - RideRules.TOLERANCE) i++;
        return i;
    }

    /**
     * The same going backwards. If two stops are at the same place, this is the second one, {@link #front} the first.
     */
    int back(double position) {
        int i = positions.length - 1;
        while (i > 0 && positions[i] > position + RideRules.TOLERANCE) i--;
        return i;
    }

    /** The foremost stop whose block it already reaches into when driving with this heading. */
    public int foremost(double position, int heading) {
        return heading > 0 ? front(position) : back(position);
    }

    boolean standsAtStop(double position) {
        return front(position) <= back(position);
    }

    /** The next stop with this heading where it is not yet, -1 if there is none left. */
    int next(double position, int heading) {
        int i = heading > 0 ? back(position) + 1 : front(position) - 1;
        return i < stops.size() ? i : -1;
    }

    // endregion
    // region Stopping

    /**
     * Where it rolls after releasing: to the nearest button or junction, also back, otherwise to the next stop.
     *
     * @param start      the ride began here. What lies there and behind it does not count, otherwise one could never
     *                   leave a button with a short tap
     * @param snapBlocks it may be at most this many blocks away
     */
    double stopAfterRelease(double position, double start, int heading, double snapBlocks) {
        double shortest = snapBlocks + RideRules.TOLERANCE;
        double here = blocks(position);
        double found = Double.NaN;
        double first = end(heading);
        for (int i = 0; i < positions.length; i++) {
            if ((positions[i] - start) * heading <= RideRules.TOLERANCE) continue;
            if ((first - positions[i]) * heading > 0) first = positions[i];
            double distance = Math.abs(blocks[i] - here);
            if (snaps[i] && distance <= shortest) {
                shortest = distance;
                found = positions[i];
            }
        }
        if (!Double.isNaN(found)) return found;
        double next = positions[foremost(position, heading)];
        return heading > 0 ? Math.max(next, first) : Math.min(next, first);
    }

    private double blocks(double position) {
        int a = back(position);
        int b = front(position);
        if (b <= a) return blocks[a];
        return blocks[a] + (blocks[b] - blocks[a]) * (position - positions[a]) / (positions[b] - positions[a]);
    }

    // endregion
    // region Pose and view

    double clamp(double position) {
        return Math.max(positions[0], Math.min(positions[positions.length - 1], position));
    }

    public Pose pose(double position) {
        double clamped = clamp(position);
        int a = back(clamped);
        int b = front(clamped);
        if (b > a) return Step.pose(stops.get(a), stops.get(b), clamped - positions[a], positions[b] - positions[a]);
        // At the foot of a wall it stands in front of both rails at once, then the wall counts
        for (int i = b; i <= a; i++) if (!stops.get(i).point.inFloor()) return Step.pose(stops.get(i));
        return Step.pose(stops.get(b));
    }

    /** Up to here a rider who turns along has turned by this much at wall corners. */
    double viewTurn(double position) {
        return turned(viewTurn, position);
    }

    private double turned(double[] turns, double position) {
        double clamped = clamp(position);
        int a = back(clamped);
        int b = front(clamped);
        if (b <= a || turns[a] == turns[b]) return turns[a];
        return turns[a] + MathHelper.wrapAngleTo180_double(pose(clamped).yaw - Step.yaw(stops.get(a).cartFacing));
    }

    /** Does the cart first turn towards the wall on the floor at this position? */
    boolean turnsAtFoot(double position) {
        double clamped = clamp(position);
        int a = back(clamped);
        int b = front(clamped);
        return b > a && footTurn[a] != footTurn[b];
    }

    /**
     * Does the cart turn towards the wall between these positions, and does the rider look there too if they turn
     * along?
     */
    boolean willFaceWall(double from, double to, float yaw) {
        int b = front(clamp(Math.max(from, to)));
        for (int i = back(clamp(Math.min(from, to))); i < b; i++) {
            Stop target = stops.get(to > from ? i + 1 : i);
            if (footTurn[i] == footTurn[i + 1] || target.point.inFloor()) continue;
            float rest = MathHelper.wrapAngleTo180_float(Step.yaw(target.cartFacing) - pose(from).yaw);
            return KeyRules.facing(yaw + rest) == target.cartFacing.getOpposite();
        }
        return false;
    }

    /**
     * The view of the rider turns along by this much between two positions. At wall corners always like the cart.
     *
     * @param atFoot also where it first turns towards the wall on the floor
     */
    float turnAlong(double from, double to, boolean atFoot) {
        double rotation = viewTurn(to) - viewTurn(from);
        if (atFoot) rotation += turned(footTurn, to) - turned(footTurn, from);
        return (float) rotation;
    }

    // endregion
}
