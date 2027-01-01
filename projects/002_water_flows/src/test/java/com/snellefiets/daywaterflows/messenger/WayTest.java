package com.snellefiets.daywaterflows.messenger;

import static com.snellefiets.daywaterflows.flow.IRuleWorld.FULL;
import static com.snellefiets.daywaterflows.flow.IRuleWorld.WALL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.snellefiets.daywaterflows.flow.Surface;
import com.snellefiets.daywaterflows.flow.TestWorld;

class WayTest {

    /** One block wide, around three corners. */
    private static TestWorld windingDitch() {
        TestWorld world = new TestWorld(30, 2, 30);
        world.fill(0, 1, WALL);
        for (int i = 0; i < 20; i++) {
            world.set(i, 0, 0, 4);
            world.set(19, 0, i, 4);
            world.set(19 - i, 0, 19, 4);
        }
        return world;
    }

    @ParameterizedTest
    @EnumSource(Strategy.class)
    void getsAroundEveryCorner(Strategy strategy) {
        TestWorld world = windingDitch();
        IWay way = strategy.from(new Surface(world, 0), 0, 0);
        int blocks = 0;
        while ((way.x() != 0 || way.z() != 19) && blocks < 200) {
            assertTrue(way.goOn());
            assertTrue(world.level(way.x(), 0, way.z()) > 0);
            blocks++;
        }
        assertEquals(0, way.x());
        assertEquals(19, way.z());
    }

    /** The zigzag way does not waste its distance by going back and forth. */
    @Test
    void zigzagOnlyTurnsBackInADeadEnd() {
        IWay way = Strategy.ZIGZAG.from(new Surface(windingDitch(), 0), 0, 0);
        for (int i = 0; i < 57; i++) {
            assertTrue(way.goOn());
        }
        assertEquals(0, way.x());
        assertEquals(19, way.z());
        assertEquals(57, way.gone());
        assertTrue(way.goOn());
        assertEquals(1, way.x());
    }

    @ParameterizedTest
    @EnumSource(Strategy.class)
    void staysWhereItIsAlone(Strategy strategy) {
        TestWorld world = new TestWorld(3, 2, 3);
        world.fill(0, 1, WALL);
        world.set(1, 0, 1, 4);
        IWay way = strategy.from(new Surface(world, 0), 1, 1);
        assertFalse(way.goOn());
        assertEquals(0, way.gone());
    }

    /** What has liquid above it is not a surface, and an empty block is none either. */
    @ParameterizedTest
    @EnumSource(Strategy.class)
    void onlyGoesAlongTheSurface(Strategy strategy) {
        TestWorld world = new TestWorld(3, 2, 1);
        world.set(0, 0, 0, FULL);
        world.set(0, 1, 0, 1);
        world.set(1, 0, 0, 4);
        world.set(2, 0, 0, 0);
        assertFalse(
            strategy.from(new Surface(world, 0), 1, 0)
                .goOn());
    }

    /** From the shore it sees the middle of the lake, and that does not cost any distance. */
    @Test
    void shoreLooksOutIntoTheWater() {
        TestWorld lake = new TestWorld(41, 2, 41);
        lake.fill(0, 1, 4);
        IWay way = Strategy.SHORE.from(new Surface(lake, 0), 0, 0);
        int farthest = 0;
        int calls = 0;
        while (way.gone() < 200) {
            assertTrue(way.goOn());
            calls++;
            int toShore = Math.min(Math.min(way.x(), 40 - way.x()), Math.min(way.z(), 40 - way.z()));
            farthest = Math.max(farthest, toShore);
        }
        assertEquals(10, farthest);
        assertTrue(calls > 300, calls + " calls");
    }
}
