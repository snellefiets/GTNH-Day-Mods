package com.snellefiets.daycreatures.mind;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

/** The rules alone in a drawn wood: twenty animals in one place, everybody runs straight to its tree. */
class SpreadTest {

    private static final double SPEED = 0.2;

    private static final class Animal {

        Member member;
        double[] own;
        double[] onward;
        double twist;
        double[] target;
        int waits;
        int moves;
    }

    private static List<Animal> run(long seed, double startX, double startZ, List<double[]> homes, int minutes) {
        Random random = new Random(seed);
        List<double[]> trees = new ArrayList<>();
        for (int i = 0; i < 900; i++) {
            trees.add(
                new double[] { startX + (random.nextDouble() - 0.5) * 256,
                    startZ + (random.nextDouble() - 0.5) * 256 });
        }
        List<Animal> animals = new ArrayList<>();
        List<Member> herd = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            Animal one = new Animal();
            one.member = new Member(i);
            one.member.moved(startX, 64, startZ, 0, 8);
            double angle = random.nextDouble() * Math.PI * 2;
            one.own = new double[] { Math.cos(angle), Math.sin(angle) };
            one.twist = (random.nextDouble() * 2 - 1) * Weights.TWIST;
            animals.add(one);
            herd.add(one.member);
        }
        for (int tick = 1; tick <= minutes * 1200; tick++) {
            for (Animal one : animals) {
                Member me = one.member;
                if (one.target != null) {
                    double dx = one.target[0] - me.x;
                    double dz = one.target[1] - me.z;
                    double distance = Math.hypot(dx, dz);
                    if (distance <= SPEED) {
                        one.target = null;
                        me.stay();
                        one.waits = 400;
                    } else {
                        me.moved(me.x + dx / distance * SPEED, 64, me.z + dz / distance * SPEED, tick, 8);
                    }
                }
                if (one.target != null || one.waits-- > 0 || tick % 10 != 0) continue;
                if (!Neighbours.tooMany(me, herd, 8, 2)) continue;
                List<double[]> others = new ArrayList<>();
                for (Member other : herd) if (other != me) others.add(new double[] { other.x, other.z });
                double[] way = Drift.direction(me.x, me.z, one.own, others, homes, one.onward, one.twist);
                double furthest = Double.NEGATIVE_INFINITY;
                for (double[] tree : trees) {
                    if (Drift.closerToHome(me.x, me.z, tree[0], tree[1], homes)) continue;
                    double score = (tree[0] - me.x) * way[0] + (tree[1] - me.z) * way[1];
                    if (Math.hypot(tree[0] - me.x, tree[1] - me.z) > 24 || score <= furthest) continue;
                    if (!Neighbours.room(me, herd, tree[0], tree[1], 8, 2)) continue;
                    furthest = score;
                    one.target = tree;
                }
                if (one.target == null) one.target = new double[] { me.x + way[0] * 16, me.z + way[1] * 16 };
                one.onward = way;
                one.moves++;
                me.setOut(one.target[0], one.target[1], tick);
            }
        }
        return animals;
    }

    private static int most(List<Animal> animals) {
        int most = 0;
        for (Animal one : animals) {
            int together = 0;
            for (Animal other : animals) {
                if (Math.hypot(one.member.x - other.member.x, one.member.z - other.member.z) <= 8) together++;
            }
            // A circle around one of three in a row holds all three, although only the last one is too many
            boolean settled = Neighbours.tooMany(one.member, membersOf(animals), 8, 2);
            if (settled) most = Math.max(most, together);
        }
        return most;
    }

    private static List<Member> membersOf(List<Animal> animals) {
        List<Member> members = new ArrayList<>();
        for (Animal one : animals) members.add(one.member);
        return members;
    }

    @Test
    void twentyInOnePlaceSpreadInAllDirections() {
        for (int seed = 0; seed < 20; seed++) {
            // In the middle of a chunk and right on a corner
            double start = seed % 2 == 0 ? 1000 * 16 + 8.5 : 1000 * 16;
            List<Animal> animals = run(seed, start, start, Collections.emptyList(), 5);
            assertEquals(0, most(animals), "nobody is one too many, seed " + seed);
            int[] quarters = new int[4];
            int stayed = 0;
            for (Animal one : animals) {
                double x = one.member.x - start;
                double z = one.member.z - start;
                if (Math.hypot(x, z) < 8) stayed++;
                else quarters[Math.abs(x) > Math.abs(z) ? x > 0 ? 0 : 1 : z > 0 ? 2 : 3]++;
                assertTrue(one.moves <= 8, one.moves + " moves, seed " + seed);
            }
            assertEquals(2, stayed, "a pair stays, seed " + seed);
            int used = 0;
            for (int quarter : quarters) if (quarter > 0) used++;
            assertTrue(used >= 3, used + " directions, seed " + seed);
        }
    }

    @Test
    void awayFromTheBase() {
        for (int seed = 0; seed < 20; seed++) {
            double[] home = { 512, 512 };
            for (Animal one : run(seed, 520, 512, Collections.singletonList(home), 5)) {
                if (one.moves == 0) continue;
                assertTrue(Math.hypot(one.member.x - 512, one.member.z - 512) > 8, "seed " + seed);
            }
        }
    }
}
