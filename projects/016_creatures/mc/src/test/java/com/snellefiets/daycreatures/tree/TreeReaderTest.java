package com.snellefiets.daycreatures.tree;

import static com.snellefiets.daycreatures.DrawnWorld.FEET;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.DrawnWorld;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;

class TreeReaderTest {

    private static Lane lane(Tree tree, int x, int z) {
        for (Lane lane : tree.lanes) if (lane.x == x && lane.z == z) return lane;
        return null;
    }

    @Test
    void oak() {
        DrawnWorld world = new DrawnWorld().oak(0, 0, 5);
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            Tree tree = TreeReader.under(world, x, z);
            assertNotNull(tree, "from column " + x + " " + z);
            assertEquals(0, tree.x);
            assertEquals(FEET, tree.y);
            assertEquals(0, tree.z);
            assertEquals(4, tree.lanes.size());
            assertTrue(tree.reachesCrown());
        }
        Lane lane = lane(TreeReader.under(world, 1, 1), 1, 0);
        assertEquals(-1, lane.toTrunkX);
        assertEquals(FEET, lane.bottom);
        assertEquals(FEET + 5, lane.top);
        assertEquals(1, lane.seatX);
        assertEquals(FEET + 6, lane.seatY, "on top of the highest leaves");
        assertNull(TreeReader.under(world, 3, 0), "no leaves above this column");
    }

    @Test
    void noWayDownIntoTheMud() {
        DrawnWorld world = new DrawnWorld().oak(0, 0, 5);
        world.set(0, FEET - 1, 0, Kind.SOFT);
        world.set(1, FEET - 1, 0, Kind.SOFT);
        assertEquals(3, TreeReader.under(world, 0, 0).lanes.size());
    }

    @Test
    void branchesOnAllSides() {
        DrawnWorld world = new DrawnWorld();
        world.fill(-3, FEET + 5, -3, 3, FEET + 9, 3, Kind.LEAVES);
        world.fill(-3, FEET + 6, 0, 3, FEET + 6, 0, Kind.WOOD);
        world.fill(0, FEET + 6, -3, 0, FEET + 6, 3, Kind.WOOD);
        world.fill(0, FEET, 0, 0, FEET + 8, 0, Kind.WOOD);
        Tree tree = TreeReader.under(world, 2, 2);
        assertNotNull(tree);
        assertEquals(4, tree.lanes.size());
        for (Lane lane : tree.lanes) {
            assertTrue(lane.reachesCrown);
            assertTrue(lane.aside, "the branch is right above the lane");
            assertEquals(FEET + 5, lane.exit);
            assertEquals(FEET + 10, lane.seatY);
            assertEquals(1, Math.abs(lane.seatX - lane.x) + Math.abs(lane.seatZ - lane.z));
            for (int y = lane.exit; y < lane.seatY; y++)
                assertEquals(Kind.LEAVES, world.kind(lane.seatX, y, lane.seatZ), "nothing in the way up");
            assertEquals(Kind.FREE, world.kind(lane.seatX, lane.seatY, lane.seatZ));
        }
    }

    @Test
    void anOakIsClimbedWithoutDetour() {
        for (Lane lane : TreeReader.under(new DrawnWorld().oak(0, 0, 5), 0, 0).lanes) {
            assertFalse(lane.aside);
            assertEquals(lane.top + 1, lane.exit);
        }
    }

    @Test
    void spruceWithBareTop() {
        DrawnWorld world = new DrawnWorld();
        for (int y = 3; y <= 9; y++) {
            int r = y % 2 == 0 ? 1 : 2;
            world.fill(-r, FEET + y, -r, r, FEET + y, r, Kind.LEAVES);
        }
        world.set(0, FEET + 11, 0, Kind.LEAVES);
        world.fill(0, FEET, 0, 0, FEET + 10, 0, Kind.WOOD);
        Tree tree = TreeReader.under(world, 2, 2);
        assertNotNull(tree);
        Lane lane = lane(tree, 0, 1);
        assertTrue(lane.reachesCrown);
        assertEquals(0, lane.seatX);
        assertEquals(FEET + 12, lane.seatY, "on top of the trunk, there are no leaves beside it");
        assertEquals(0, lane.seatZ);
    }

    @Test
    void thickTrunks() {
        for (int thick = 2; thick <= 5; thick++) {
            DrawnWorld world = new DrawnWorld();
            world.fill(-3, FEET + 12, -3, thick + 2, FEET + 16, thick + 2, Kind.LEAVES);
            world.fill(0, FEET, 0, thick - 1, FEET + 14, thick - 1, Kind.WOOD);
            Tree tree = TreeReader.under(world, -3, -3);
            assertNotNull(tree, thick + " thick");
            assertEquals(4 * thick, tree.lanes.size());
            assertEquals(thick / 2.0, tree.middleX, 0.001);
            Lane away = tree.laneAwayFrom(-20, thick / 2.0);
            assertEquals(thick, away.x, "on the far side");
            assertEquals(-1, away.toTrunkX);
        }
    }

    @Test
    void notATree() {
        DrawnWorld stump = new DrawnWorld();
        stump.fill(0, FEET, 0, 0, FEET + 5, 0, Kind.WOOD);
        assertNull(TreeReader.from(stump, 0, FEET, 0), "trunk without leaves");

        DrawnWorld cabin = new DrawnWorld();
        cabin.fill(-3, FEET, -3, 3, FEET + 3, 3, Kind.WOOD);
        cabin.fill(-2, FEET, -2, 2, FEET + 2, 2, Kind.FREE);
        assertNull(TreeReader.under(cabin, 0, 0));
        assertNull(TreeReader.from(cabin, -3, FEET, 0), "log cabin");

        DrawnWorld roof = new DrawnWorld().oak(0, 0, 5);
        roof.set(0, FEET - 1, 0, Kind.SOLID);
        assertNull(TreeReader.under(roof, 0, 0), "trunk on stone");

        DrawnWorld bush = new DrawnWorld();
        bush.fill(-1, FEET, -1, 1, FEET + 1, 1, Kind.LEAVES);
        bush.set(0, FEET, 0, Kind.WOOD);
        assertNull(TreeReader.under(bush, 1, 1), "too low to climb");

        DrawnWorld hedge = new DrawnWorld();
        hedge.fill(-3, FEET, 0, 3, FEET + 2, 0, Kind.LEAVES);
        assertNull(TreeReader.under(hedge, 0, 0), "leaves only");
    }

    @Test
    void leaningTrunk() {
        DrawnWorld world = new DrawnWorld();
        world.fill(0, FEET, 0, 0, FEET + 3, 0, Kind.WOOD);
        world.fill(1, FEET + 4, 0, 1, FEET + 4, 0, Kind.WOOD);
        world.fill(2, FEET + 5, 0, 2, FEET + 5, 0, Kind.WOOD);
        world.fill(0, FEET + 6, -2, 4, FEET + 6, 2, Kind.LEAVES);
        assertNull(TreeReader.under(world, 3, 0), "the straight part ends below the leaves");
    }

    @Test
    void oneSideIsBuiltUp() {
        DrawnWorld world = new DrawnWorld().oak(0, 0, 6);
        world.fill(1, FEET, -1, 1, FEET + 3, 1, Kind.SOLID);
        Tree tree = TreeReader.under(world, 0, 2);
        assertNotNull(tree);
        assertEquals(3, tree.lanes.size());
        assertNull(lane(tree, 1, 0));
        world.fill(-1, FEET, 0, -1, FEET, 0, Kind.LIQUID);
        assertEquals(2, TreeReader.under(world, 0, 2).lanes.size(), "nor out of the water");
    }

    @Test
    void branchEndsALane() {
        DrawnWorld world = new DrawnWorld().oak(0, 0, 8);
        world.set(1, FEET + 4, 0, Kind.WOOD);
        Lane lane = lane(TreeReader.under(world, 0, 0), 1, 0);
        assertFalse(lane.reachesCrown);
        assertEquals(FEET + 3, lane.top);
    }

    @Test
    void giantTree() {
        DrawnWorld world = new DrawnWorld();
        world.fill(-4, FEET + 36, -4, 4, FEET + 42, 4, Kind.LEAVES);
        world.fill(0, FEET, 0, 0, FEET + 40, 0, Kind.WOOD);
        Tree tree = TreeReader.under(world, 4, 4);
        assertNotNull(tree);
        assertFalse(tree.reachesCrown());
        for (Lane lane : tree.lanes) assertEquals(FEET + 24, lane.top);
    }

    @Test
    void slope() {
        DrawnWorld world = new DrawnWorld().oak(0, 0, 6);
        world.fill(1, FEET, -9, 9, FEET, 9, Kind.SOIL);
        world.fill(-9, FEET - 1, -9, -1, FEET - 1, 9, Kind.FREE);
        for (int x = -2; x <= 2; x++) {
            Tree tree = TreeReader.under(world, x, 2);
            assertNotNull(tree, "from column " + x);
            assertEquals(FEET + 1, lane(tree, 1, 0).bottom);
            assertEquals(FEET - 1, lane(tree, -1, 0).bottom);
        }
    }

    @Test
    void atlasFindsAWoodWithFewLooksPerTick() {
        DrawnWorld world = new DrawnWorld();
        int planted = 0;
        for (int x = -24; x <= 24; x += 8) for (int z = -24; z <= 24; z += 8) {
            world.oak(x, z, 5);
            planted++;
        }
        TreeAtlas atlas = new TreeAtlas(world);
        assertFalse(atlas.ready(0, 0, 28));
        int most = 0;
        int ticks = 0;
        while (!atlas.ready(0, 0, 28)) {
            world.looks = 0;
            atlas.tick(++ticks);
            most = Math.max(most, world.looks);
        }
        assertEquals(
            planted,
            atlas.near(0, 0, 40)
                .size());
        assertTrue(ticks <= 64, "took " + ticks + " ticks");
        assertTrue(most < 3000, most + " looks in one tick");

        Tree felled = atlas.near(8, 8, 2)
            .get(0);
        world.fill(felled.x, FEET, felled.z, felled.x, FEET + 5, felled.z, Kind.FREE);
        assertNull(atlas.again(felled));
        assertEquals(
            planted - 1,
            atlas.near(0, 0, 40)
                .size());
    }
}
