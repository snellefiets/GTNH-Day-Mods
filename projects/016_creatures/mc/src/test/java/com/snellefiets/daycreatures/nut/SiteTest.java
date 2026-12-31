package com.snellefiets.daycreatures.nut;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.DrawnWorld;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;

class SiteTest {

    private static final int FEET = DrawnWorld.FEET;

    private final DrawnWorld world = new DrawnWorld();
    private final List<double[]> homes = new ArrayList<>();
    private final Site site = new Site(world, homes);

    private boolean suits() {
        return site.suits(0, FEET, 0);
    }

    @Test
    void anOpenMeadowIsFine() {
        assertTrue(suits());
    }

    @Test
    void notCloseToATree() {
        world.oak(8, 0, 5);
        assertTrue(suits());
        world.oak(-5, 0, 5);
        assertFalse(suits());
    }

    @Test
    void notBesideAnotherSeedling() {
        world.seedlings.add("3 " + FEET + " 3");
        assertFalse(suits());
    }

    @Test
    void notUnderARoofOfLeaves() {
        world.set(0, FEET + 12, 0, Kind.LEAVES);
        assertFalse(suits());
    }

    @Test
    void notWhereSomebodyHasBuilt() {
        world.set(9, FEET, 0, Kind.SOLID);
        assertTrue(suits());
        world.set(7, FEET, 7, Kind.SOLID);
        assertFalse(suits());
    }

    @Test
    void notCloseToAHome() {
        homes.add(new double[] { 70, 0 });
        assertTrue(suits());
        homes.add(new double[] { 0, 50 });
        assertFalse(suits());
    }

    @Test
    void whatIsNotLoadedCouldBeAGarden() {
        assertTrue(site.isInSight(0, 0));
        world.unloaded = true;
        assertFalse(site.isInSight(0, 0));
    }

    @Test
    void notInWater() {
        world.set(0, FEET - 1, 0, Kind.LIQUID);
        assertFalse(suits());
    }
}
