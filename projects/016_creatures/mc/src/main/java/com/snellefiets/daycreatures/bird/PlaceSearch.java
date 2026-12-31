package com.snellefiets.daycreatures.bird;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;

import net.minecraft.world.entity.player.Player;

import com.snellefiets.daycreatures.mind.Goal;
import com.snellefiets.daycreatures.mind.Neighbours;
import com.snellefiets.daycreatures.place.Hunters;
import com.snellefiets.daycreatures.seat.Seat;
import com.snellefiets.daycreatures.seat.SeatReader;
import com.snellefiets.daycreatures.tree.Tree;

/** Finds the next place to land for one bird. */
final class PlaceSearch {

    // All distances in blocks
    private static final double AROUND_ITSELF = 28;
    private static final double AROUND_HUMAN = 32;
    /** Further away than this it comes back to the human. */
    private static final double TOO_FAR = 40;
    private static final double AT_HOME = 48;
    private static final double SHORTEST_WAY = 3;
    private static final double ESCAPE = 17;
    private static final double LONGEST_ESCAPE = 40;
    private static final double TREES_AROUND = 48;
    /** A visitor comes at most this much closer to a human than it has to. */
    private static final double VISIT = 1.7;
    /** So many blocks it goes down beside a lookout. */
    private static final int GOOD_VIEW = 3;
    private static final int TRIES = 24;
    private static final int TREE_TRIES = 12;

    private final EntityWinged bird;
    private final Aviary aviary;
    private final Humans humans;
    private final Random random;
    /** x and z of the place it never leaves, {@code null} for a wild bird. */
    private double[] home;

    PlaceSearch(EntityWinged bird, Aviary aviary, Humans humans) {
        this.bird = bird;
        this.aviary = aviary;
        this.humans = humans;
        random = bird.dice();
    }

    void stayAround(double[] home) {
        this.home = home;
    }

    /** Whoever stands still in the open nearby, {@code null} if there is nobody. */
    Player host() {
        Player player = humans.nearest(AROUND_HUMAN);
        return player != null && humans.isStanding(player) ? player : null;
    }

    /** Somewhere else, wherever it feels like. */
    Seat next(Goal goal) {
        Seat visit = goal == Goal.VISIT ? besideHost() : null;
        if (visit != null) return visit;
        double[] centre = centre();
        double radius = centre[0] == bird.getX() ? bird.kind.looksAround() : AROUND_HUMAN;
        List<Seat> near = known(centre, radius);
        Seat.Kind wish = Taste.wish(
            goal,
            near.stream()
                .anyMatch(seat -> seat.kind == Seat.Kind.BUILT),
            random);
        return find(near, wish, centre, seat -> seat.distance(centre[0], centre[2]) <= radius);
    }

    /** Close to where the first one of the troop went. */
    Seat beside(Seat place) {
        double[] centre = { place.x, place.y, place.z };
        double radius = bird.kind.distance();
        Seat near = place.kind == Seat.Kind.CROWN ? crown(centre)
            : find(known(centre, radius), place.kind, centre, seat -> seat.distance(place.x, place.z) <= radius);
        return near != null ? near : next(Goal.EXPLORE);
    }

    /** Away from whoever is there, and far enough. */
    Seat refuge(double[] danger, Seat place) {
        double x = bird.getX() - danger[0];
        double z = bird.getZ() - danger[2];
        double length = Math.max(0.1, Math.hypot(x, z));
        double[] centre = { bird.getX() + x / length * AROUND_ITSELF, bird.getY(),
            bird.getZ() + z / length * AROUND_ITSELF };
        Predicate<Seat> isFar = seat -> seat.distance(bird.getX(), bird.getZ()) >= ESCAPE
            && seat.distance(danger[0], danger[2]) >= ESCAPE;
        double radius = bird.kind.distance();
        if (place != null) {
            Seat beside = find(
                known(new double[] { place.x, place.y, place.z }, radius),
                place.kind,
                new double[] { place.x, place.y, place.z },
                isFar.and(seat -> seat.distance(place.x, place.z) <= radius));
            if (beside != null) return beside;
        }
        Seat seat = find(known(centre, AROUND_ITSELF), Seat.Kind.BUILT, centre, isFar);
        return seat != null ? seat : anywhere(isFar);
    }

    /** High up with a good view, on a treetop or a roof. {@code null} if there is nothing like that. */
    Seat lookout() {
        double[] centre = centre();
        for (Seat seat : Taste.sorted(bird.kind, known(centre, AROUND_HUMAN), here(), random)) {
            if (seat.drop >= GOOD_VIEW && suits(seat)) return seat;
        }
        return null;
    }

    Seat crownOrElsewhere() {
        Seat crown = crown();
        return crown == null ? next(Goal.EXPLORE) : crown;
    }

    /** In the leaves of a tree, where it is dry and nobody sees it. */
    Seat crown() {
        return crown(here());
    }

    private Seat crown(double[] centre) {
        aviary.wildlife.atlas.ready(centre[0], centre[2], (int) TREES_AROUND);
        List<Tree> trees = new ArrayList<>(aviary.wildlife.atlas.near(centre[0], centre[2], TREES_AROUND));
        Collections.sort(trees, Comparator.comparingDouble(tree -> tree.distance(centre[0], centre[2])));
        for (Tree tree : trees.subList(0, Math.min(TREE_TRIES, trees.size()))) {
            for (int i = 0; i < TREE_TRIES; i++) {
                Seat seat = SeatReader
                    .crown(aviary.look, tree.x + random.nextInt(5) - 2, tree.z + random.nextInt(5) - 2);
                if (seat != null && suits(seat)) return seat;
            }
        }
        return null;
    }

    private double[] here() {
        return new double[] { bird.getX(), bird.getY(), bird.getZ() };
    }

    /** It keeps near the human it has come to, or near its home. */
    private double[] centre() {
        if (home != null) {
            boolean isHome = Math.hypot(bird.getX() - home[0], bird.getZ() - home[1]) <= AT_HOME;
            return isHome ? here() : new double[] { home[0], bird.getY(), home[1] };
        }
        Player player = humans.nearest(-1);
        if (player == null) return here();
        if (Math.hypot(player.getX() - bird.getX(), player.getZ() - bird.getZ()) <= TOO_FAR) return here();
        return new double[] { player.getX(), player.getY(), player.getZ() };
    }

    private List<Seat> known(double[] centre, double radius) {
        aviary.seats.ready(centre[0], centre[2], (int) radius);
        return aviary.seats.near(centre[0], centre[2], radius);
    }

    private Seat find(List<Seat> known, Seat.Kind wish, double[] centre, Predicate<Seat> also) {
        Seat ground = wish == Seat.Kind.GROUND ? ground(centre, also) : null;
        if (ground != null) return ground;
        List<Seat> sorted = Taste.sorted(bird.kind, known, here(), random);
        for (Seat seat : sorted) if (seat.kind == wish && also.test(seat) && suits(seat)) return seat;
        for (Seat seat : sorted) if (seat.kind != wish && also.test(seat) && suits(seat)) return seat;
        return wish == Seat.Kind.GROUND ? null : ground(centre, also);
    }

    private Seat ground(double[] centre, Predicate<Seat> also) {
        for (int i = 0; i < TRIES; i++) {
            double[] point = around(centre, 0, AROUND_ITSELF);
            // More of them close to the middle, they do not have to go far to eat
            double part = random.nextDouble();
            int x = (int) Math.floor(centre[0] + (point[0] - centre[0]) * part);
            int z = (int) Math.floor(centre[2] + (point[1] - centre[2]) * part);
            Seat seat = SeatReader.ground(aviary.look, x, z);
            if (seat != null && also.test(seat) && suits(seat)) return seat;
        }
        return null;
    }

    private Seat anywhere(Predicate<Seat> also) {
        for (int i = 0; i < TRIES; i++) {
            double[] point = around(here(), ESCAPE, LONGEST_ESCAPE);
            Seat seat = SeatReader.anything(aviary.look, (int) Math.floor(point[0]), (int) Math.floor(point[1]));
            if (seat != null && also.test(seat) && suits(seat)) return seat;
        }
        return null;
    }

    private Seat besideHost() {
        Player host = host();
        if (host == null) return null;
        double least = bird.kind.keepsAway + Humans.SPARE;
        for (int i = 0; i < TRIES; i++) {
            double[] point = around(new double[] { host.getX(), host.getY(), host.getZ() }, least, least + VISIT);
            int x = (int) Math.floor(point[0]);
            int z = (int) Math.floor(point[1]);
            Seat edge = SeatReader.edge(aviary.look, x, z);
            Seat seat = edge != null ? edge : SeatReader.ground(aviary.look, x, z);
            if (seat == null || Math.sqrt(host.distanceToSqr(seat.x, seat.y, seat.z)) > least + VISIT) continue;
            if (suits(seat)) return seat;
        }
        return null;
    }

    /** @return x and z of a point this far away in any direction */
    private double[] around(double[] centre, double least, double most) {
        double angle = random.nextDouble() * 2 * Math.PI;
        double distance = least + random.nextDouble() * (most - least);
        return new double[] { centre[0] + Math.cos(angle) * distance, centre[2] + Math.sin(angle) * distance };
    }

    private boolean suits(Seat seat) {
        boolean isElsewhere = seat.distance(bird.getX(), bird.getZ()) >= SHORTEST_WAY;
        boolean isAllowed = home == null || seat.distance(home[0], home[1]) <= AT_HOME;
        return isElsewhere && isAllowed
            && humans.isCalm(seat)
            && !isBesideFox(seat)
            && hasRoom(seat)
            && !aviary.isTaken(bird.member(), seat.x, seat.z)
            && SeatReader.holds(aviary.look, seat);
    }

    /** On the ground, higher up a fox does not matter. */
    private boolean isBesideFox(Seat seat) {
        return seat.kind == Seat.Kind.GROUND && Hunters.isFoxNear(aviary.wildlife, seat.x, seat.z, Feast.FEARS_FOXES);
    }

    private boolean hasRoom(Seat seat) {
        return home != null || Neighbours.room(
            bird.member(),
            aviary.herd(bird.kind)
                .members(),
            seat.x,
            seat.z,
            bird.kind.distance(),
            bird.kind.maxTogether());
    }
}
