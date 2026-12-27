package com.snellefiets.daylib.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;

import net.minecraft.block.Block;
import net.minecraft.world.World;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.liquid.TestBlocks;

class WorldLiquidTest {

    private static final String WATER = WorldLiquid.WATER;
    private static final String CREOSOTE = WorldLiquid.CREOSOTE;

    private final Block waterBlock = TestBlocks.add(WATER);
    private final Block creosoteBlock = TestBlocks.add(CREOSOTE);
    private final TestWorld world = TestWorld.of(waterBlock);
    private final SingleBlock mod = new SingleBlock(WATER, 5);

    @BeforeEach
    void nobodyIsRegistered() throws ReflectiveOperationException {
        Field field = WorldLiquid.class.getDeclaredField("handler");
        field.setAccessible(true);
        field.set(null, null);
    }

    @Test
    void nothingChangesWithoutAHandler() {
        checkRefused(WATER);
    }

    @Test
    void nothingChangesIfTheHandlerRefuses() {
        register();
        mod.supported = false;
        checkRefused(WATER);
    }

    @Test
    void nothingChangesOnTheClient() {
        register();
        world.isRemote = true;
        checkRefused(WATER);
    }

    @Test
    void nothingIsReadOutsideLoadedChunks() {
        register();
        world.loaded = false;
        assertTrue(measure().isEmpty());
        assertTrue(take(8).isEmpty());
        assertEquals(5, mod.steps);
    }

    @Test
    void unknownLiquidDoesNotExist() {
        register();
        assertNull(WorldLiquid.block("lava"));
        assertNull(WorldLiquid.block(null));
        assertFalse(WorldLiquid.isSupported(world, 0, 0, 0, "lava"));
        assertEquals(3, WorldLiquid.insert(world, 0, 0, 0, "lava", 3));
        assertEquals(3, WorldLiquid.release(world, 0, 0, 0, "lava", 3));
        world.block = TestBlocks.create();
        assertNull(WorldLiquid.name(world.block));
        assertTrue(measure().isEmpty());
        assertTrue(take(8).isEmpty());
        assertEquals(0, mod.calls);
    }

    @Test
    void blockAndNameBelongTogether() {
        assertSame(waterBlock, WorldLiquid.block(WATER));
        assertSame(creosoteBlock, WorldLiquid.block(CREOSOTE));
        assertEquals(WATER, WorldLiquid.name(waterBlock));
        assertEquals(CREOSOTE, WorldLiquid.name(creosoteBlock));
    }

    @Test
    void theFirstOneStays() {
        SingleBlock second = new SingleBlock(WATER, 1);
        assertTrue(WorldLiquid.register("first", mod));
        assertFalse(WorldLiquid.register("second", second));
        assertEquals(5, measure().steps());
        assertEquals(0, second.calls);
    }

    /** Criteria 5 and 6 of the spec, here only that the calls are passed on. */
    @Test
    void takeReportsWhatReallyCame() {
        register();
        assertEquals(3, take(3).steps());
        assertEquals(2, measure().steps());
        assertEquals(2, take(8).steps());
        assertTrue(measure().isEmpty());
        assertNull(take(8).name());
    }

    /** Criterion 7. */
    @Test
    void insertReturnsTheRest() {
        register();
        mod.steps = 6;
        assertEquals(2, WorldLiquid.insert(world, 0, 0, 0, WATER, 4));
        assertEquals(8, measure().steps());
        assertEquals(WATER, measure().name());
    }

    @Test
    void zeroOrFewerStepsChangeNothing() {
        register();
        for (int steps : new int[] { 0, -1, Integer.MIN_VALUE }) {
            assertTrue(take(steps).isEmpty());
            assertEquals(0, WorldLiquid.insert(world, 0, 0, 0, WATER, steps));
            assertEquals(0, WorldLiquid.release(world, 0, 0, 0, WATER, steps));
        }
        assertEquals(5, mod.steps);
        assertEquals(0, mod.calls);
    }

    @Test
    void aFullBlockIsOneBucket() {
        assertEquals(1000, WorldLiquid.STEPS_PER_BLOCK * WorldLiquid.LITERS_PER_STEP);
        assertEquals(
            1000,
            LiquidAmount.of(WATER, 8)
                .liters());
        assertEquals(
            125,
            LiquidAmount.of(WATER, 1)
                .liters());
        assertEquals(0, LiquidAmount.EMPTY.liters());
        assertSame(LiquidAmount.EMPTY, LiquidAmount.of(WATER, 0));
        assertSame(LiquidAmount.EMPTY, LiquidAmount.of(null, 3));
    }

    private void register() {
        assertTrue(WorldLiquid.register("test", mod));
    }

    private LiquidAmount measure() {
        return WorldLiquid.measure(world, 0, 0, 0);
    }

    private LiquidAmount take(int max) {
        return WorldLiquid.take(world, 0, 0, 0, max);
    }

    /** All five methods, and afterwards everything is still where it was. */
    private void checkRefused(String name) {
        assertFalse(WorldLiquid.isSupported(world, 0, 0, 0, name));
        assertTrue(measure().isEmpty());
        assertTrue(take(8).isEmpty());
        assertEquals(7, WorldLiquid.insert(world, 0, 0, 0, name, 7));
        assertEquals(7, WorldLiquid.release(world, 0, 0, 0, name, 7));
        assertEquals(5, mod.steps);
        assertEquals(0, mod.calls);
    }

    /** The mod in charge of a world made of a single block. */
    private static final class SingleBlock implements IWorldLiquid {

        private final String liquid;
        int steps;
        boolean supported = true;
        /** How often something was measured or changed. Asking whether it is supported does not count. */
        int calls;

        SingleBlock(String liquid, int steps) {
            this.liquid = liquid;
            this.steps = steps;
        }

        @Override
        public boolean isSupported(World world, int x, int y, int z, String name) {
            return supported;
        }

        @Override
        public int measure(World world, int x, int y, int z, String name) {
            calls++;
            return steps;
        }

        @Override
        public int take(World world, int x, int y, int z, String name, int max) {
            calls++;
            int taken = Math.min(steps, max);
            steps -= taken;
            return taken;
        }

        @Override
        public int insert(World world, int x, int y, int z, String name, int amount) {
            calls++;
            int fits = name.equals(liquid) ? Math.min(WorldLiquid.STEPS_PER_BLOCK - steps, amount) : 0;
            steps += fits;
            return amount - fits;
        }

        @Override
        public int release(World world, int x, int y, int z, String name, int amount) {
            calls++;
            return 0;
        }
    }
}
