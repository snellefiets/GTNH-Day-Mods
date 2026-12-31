package com.snellefiets.daycreatures.tree;

import static com.snellefiets.daycreatures.DrawnWorld.FEET;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.DrawnWorld;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;

class TreeAtlasTest {

    private static final int GONE_AFTER = 10 * 60 * 20;

    /** A narrow crown, two blocks to each side and without its corners, like that of a spruce. */
    private static void spruce(DrawnWorld world, int x, int z) {
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            if (Math.abs(dx) + Math.abs(dz) == 4) continue;
            for (int y = 3; y <= 6; y++) world.set(x + dx, FEET + y, z + dz, Kind.LEAVES);
        }
        world.fill(x, FEET, z, x, FEET + 5, z, Kind.WOOD);
    }

    private static TreeAtlas finished(DrawnWorld world, int x, int z, int radius) {
        TreeAtlas atlas = new TreeAtlas(world);
        for (int time = 1; !atlas.ready(x, z, radius); time++) {
            assertTrue(time < 1000, "never finished");
            atlas.tick(time);
        }
        return atlas;
    }

    @Test
    void aNarrowTreeIsFoundWhereverItStands() {
        for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) {
            DrawnWorld world = new DrawnWorld();
            spruce(world, x, z);
            List<Tree> trees = finished(world, x, z, 8).near(x, z, 4);
            assertEquals(1, trees.size(), "tree at " + x + " " + z);
            assertEquals(x, trees.get(0).x);
            assertEquals(z, trees.get(0).z);
        }
    }

    /** Trunks of any size, on the borders of chunks too. */
    @Test
    void aThickTreeCountsOnceAndKeepsItsName() {
        for (int thick = 1; thick <= 5; thick++) {
            for (int x = 10; x <= 17; x++) {
                DrawnWorld world = new DrawnWorld();
                world.fill(x - 3, FEET + 5, x - 3, x + thick + 2, FEET + 9, x + thick + 2, Kind.LEAVES);
                world.fill(x, FEET, x, x + thick - 1, FEET + 7, x + thick - 1, Kind.WOOD);
                List<Tree> trees = finished(world, x, x, 24).near(x, x, 24);
                assertEquals(1, trees.size(), thick + " thick at " + x);
                assertEquals(x, trees.get(0).x);
                for (int log = 0; log < thick; log++) {
                    Tree tree = TreeReader.from(world, x + log, FEET + 1, x + thick - 1);
                    assertTrue(tree.x == x && tree.z == x, "found from log " + log);
                }
            }
        }
    }

    @Test
    void twoThickTreesSideBySide() {
        DrawnWorld world = new DrawnWorld();
        world.fill(-3, FEET + 5, -3, 10, FEET + 9, 5, Kind.LEAVES);
        world.fill(0, FEET, 0, 2, FEET + 7, 2, Kind.WOOD);
        world.fill(5, FEET, 0, 7, FEET + 7, 2, Kind.WOOD);
        assertEquals(
            2,
            finished(world, 4, 1, 24).near(4, 1, 24)
                .size());
    }

    /** On a slope its logs begin at different heights. */
    @Test
    void aThickTreeOnASlope() {
        DrawnWorld world = new DrawnWorld();
        world.fill(1, FEET, -9, 9, FEET, 9, Kind.SOIL);
        world.fill(-3, FEET + 5, -3, 5, FEET + 9, 5, Kind.LEAVES);
        world.fill(0, FEET, 0, 2, FEET + 7, 2, Kind.WOOD);
        for (int x = 0; x <= 2; x++) {
            Tree tree = TreeReader.from(world, x, FEET + 2, 2);
            assertTrue(tree.x == 0 && tree.z == 0, "found from " + x);
        }
    }

    @Test
    void anOakCountsOnceEvenOnTheBorderOfFourChunks() {
        DrawnWorld world = new DrawnWorld().oak(16, 16, 5)
            .oak(-5, 3, 4);
        assertEquals(
            2,
            finished(world, 8, 8, 24).near(8, 8, 24)
                .size());
    }

    @Test
    void aFelledTreeIsForgottenByAll() {
        DrawnWorld world = new DrawnWorld().oak(5, 5, 5);
        TreeAtlas atlas = finished(world, 5, 5, 8);
        Tree tree = atlas.near(5, 5, 4)
            .get(0);
        world.fill(5, FEET, 5, 5, FEET + 5, 5, Kind.FREE);
        assertNull(atlas.again(tree));
        assertTrue(
            atlas.near(5, 5, 4)
                .isEmpty());
    }

    @Test
    void nobodyFellsAWoodByLeavingTooEarly() {
        DrawnWorld world = new DrawnWorld().oak(5, 5, 5);
        TreeAtlas atlas = finished(world, 5, 5, 8);
        // It wants to look again, but the player is already gone
        int time = GONE_AFTER * 3 / 2;
        atlas.tick(time);
        assertFalse(atlas.ready(5, 5, 8));
        world.unloaded = true;
        for (int i = 1; i < 100; i++) atlas.tick(time + i);
        assertEquals(
            1,
            atlas.near(5, 5, 4)
                .size(),
            "still remembered");
        world.unloaded = false;
        assertFalse(atlas.ready(5, 5, 8), "it has not seen it again yet");
        for (int i = 100; !atlas.ready(5, 5, 8); i++) atlas.tick(time + i);
        assertEquals(
            1,
            atlas.near(5, 5, 4)
                .size());
    }

    @Test
    void aNewTreeIsNoticedLater() {
        DrawnWorld world = new DrawnWorld();
        TreeAtlas atlas = finished(world, 5, 5, 8);
        world.oak(5, 5, 5);
        atlas.tick(GONE_AFTER / 2);
        assertTrue(atlas.ready(5, 5, 8));
        assertTrue(
            atlas.near(5, 5, 4)
                .isEmpty());
        atlas.tick(GONE_AFTER * 3 / 2);
        assertFalse(atlas.ready(5, 5, 8));
        for (int i = 1; !atlas.ready(5, 5, 8); i++) atlas.tick(GONE_AFTER * 3 / 2 + i);
        assertEquals(
            1,
            atlas.near(5, 5, 4)
                .size());
    }
}
