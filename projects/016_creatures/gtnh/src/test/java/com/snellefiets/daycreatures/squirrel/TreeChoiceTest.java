package com.snellefiets.daycreatures.squirrel;

import static com.snellefiets.daycreatures.DrawnWorld.FEET;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.DrawnWorld;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;
import com.snellefiets.daycreatures.tree.Tree;
import com.snellefiets.daycreatures.tree.TreeReader;

/** The squirrel stands at 0, 0. */
class TreeChoiceTest {

    private static final double[] HERE = { 0, 0 };

    private final DrawnWorld world = new DrawnWorld();
    private final Random random = new Random(4);

    private Tree oak(int x, int z) {
        world.oak(x, z, 5);
        return TreeReader.from(world, x, FEET, z);
    }

    /** Without leaves beside its trunk, so nobody gets into its crown. */
    private Tree bare(int x, int z) {
        world.fill(x, FEET, z, x, FEET + 40, z, Kind.WOOD);
        world.fill(x - 1, FEET + 41, z - 1, x + 1, FEET + 41, z + 1, Kind.LEAVES);
        return TreeReader.from(world, x, FEET, z);
    }

    private static Tree refuge(double dangerX, Tree... trees) {
        return TreeChoice.refuge(Arrays.asList(trees), HERE, new double[] { dangerX, 0 }, tree -> false);
    }

    @Test
    void fleesToTheClosestButNotPastTheDanger() {
        Tree close = oak(6, 0);
        Tree far = oak(-9, 0);
        assertSame(close, refuge(-30, close, far));
        assertSame(far, refuge(5, close, far));
        assertNull(refuge(5));
    }

    @Test
    void ratherIntoACrown() {
        Tree bare = bare(0, 6);
        Tree oak = oak(0, -10);
        assertSame(oak, refuge(40, bare, oak));
        assertSame(bare, refuge(40, bare, oak(0, -20)));
    }

    @Test
    void notWhereItJustFailed() {
        Tree close = oak(6, 0);
        Tree far = oak(-20, 0);
        double[] danger = { 40, 0 };
        assertSame(far, TreeChoice.refuge(Arrays.asList(close, far), HERE, danger, tree -> tree == close));
        assertSame(close, TreeChoice.refuge(Arrays.asList(close), HERE, danger, tree -> true), "better than none");
    }

    @Test
    void restsInACrownWhereItIsNotCrowded() {
        Tree close = oak(6, 0);
        Tree far = oak(14, 0);
        List<Tree> trees = Arrays.asList(bare(0, 3), close, far);
        for (int i = 0; i < 50; i++) {
            assertSame(close, TreeChoice.crown(trees, HERE, random, tree -> 0));
            assertSame(far, TreeChoice.crown(trees, HERE, random, tree -> tree == close ? 24 : 0));
        }
        assertNull(TreeChoice.crown(Arrays.asList(bare(0, 3)), HERE, random, tree -> 0));
    }

    @Test
    void nextComesOneOfTheClosestItDoesNotKnowYet() {
        List<Tree> wood = new ArrayList<>();
        for (int i = 1; i <= 9; i++) wood.add(oak(i * 6, 0));
        TreeMemory known = new TreeMemory();
        known.add(wood.get(0));
        known.add(wood.get(2));
        List<Tree> fresh = TreeChoice.fresh(wood, known, HERE);
        assertEquals(7, fresh.size());
        assertSame(wood.get(1), fresh.get(0));
        for (int i = 0; i < 50; i++) {
            Tree next = TreeChoice.oneOfTheClosest(fresh, random);
            assertTrue(fresh.indexOf(next) < 5, "not past half the wood");
        }
    }

    @Test
    void whereItKnowsAllItGoesToTheOldest() {
        List<Tree> wood = Arrays.asList(oak(6, 0), oak(12, 0), oak(18, 0));
        TreeMemory known = new TreeMemory();
        for (int i : new int[] { 1, 0, 2 }) known.add(wood.get(i));
        assertTrue(
            TreeChoice.fresh(wood, known, HERE)
                .isEmpty());
        assertSame(wood.get(1), known.oldestOf(wood));
    }

    @Test
    void theNearestToWhereItWas() {
        Tree near = oak(12, 0);
        assertSame(near, TreeChoice.nearest(Arrays.asList(oak(0, 0), near), new double[] { 10, 0 }));
    }
}
