package com.snellefiets.daywaterflows.pipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.block.BlockStaticLiquid;
import net.minecraft.init.Blocks;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.relauncher.ReflectionHelper;
import sun.misc.Unsafe;

class TankTest {

    private static final Fluid WATER = new Fluid("testwater");
    private static final Fluid CREOSOTE = new Fluid("testcreosote");
    private static final Fluid OIL = new Fluid("testoil");

    /**
     * The first time, Forge's list asks for the block of water and lava and then which mod is loading right now.
     * Without the game neither exists, so it gets two empty blocks and an empty loader.
     */
    @BeforeAll
    static void register() throws Exception {
        Field field = Unsafe.class.getDeclaredField("theUnsafe");
        field.setAccessible(true);
        Unsafe unsafe = (Unsafe) field.get(null);
        ReflectionHelper
            .setPrivateValue(Loader.class, null, (Loader) unsafe.allocateInstance(Loader.class), "instance");
        List<Field> empty = new ArrayList<>();
        for (Field block : new Field[] { Blocks.class.getField("water"), Blocks.class.getField("lava") }) {
            if (block.get(null) == null) {
                empty.add(block);
                set(unsafe, block, unsafe.allocateInstance(BlockStaticLiquid.class));
            }
        }
        try {
            for (Fluid fluid : new Fluid[] { WATER, CREOSOTE, OIL }) {
                FluidRegistry.registerFluid(fluid);
            }
        } finally {
            for (Field block : empty) {
                set(unsafe, block, null);
            }
        }
    }

    private static void set(Unsafe unsafe, Field field, Object value) {
        unsafe.putObjectVolatile(unsafe.staticFieldBase(field), unsafe.staticFieldOffset(field), value);
    }

    private static Tank at(Device device) {
        return new Tank(device, ForgeDirection.UP, Arrays.asList(WATER, CREOSOTE));
    }

    @Test
    void alwaysExactly125Liters() {
        Device full = new Device(WATER, 1000);
        assertEquals("testwater", at(full).offers(null));
        assertEquals(1000, full.liters, "Asking changes nothing");
        assertTrue(at(full).give("testwater"));
        assertEquals(875, full.liters);
        Device empty = new Device(null, 0);
        assertTrue(at(empty).fits("testcreosote"));
        assertTrue(at(empty).accept("testcreosote"));
        assertEquals(125, empty.liters);
        assertEquals(CREOSOTE, empty.fluid);
    }

    @Test
    void hundredLitersStay() {
        Device almost = new Device(WATER, 100);
        assertNull(at(almost).offers(null));
        assertFalse(at(almost).give("testwater"));
        assertEquals(100, almost.liters);
    }

    @Test
    void roomForHundredIsNotEnough() {
        Device almost = new Device(WATER, 900);
        assertFalse(at(almost).fits("testwater"));
        assertFalse(at(almost).fits(null));
        assertFalse(at(almost).accept("testwater"));
        assertEquals(900, almost.liters);
    }

    @Test
    void onlyWhatIsOnTheList() {
        Device oil = new Device(OIL, 1000);
        assertNull(at(oil).offers(null));
        assertFalse(at(oil).give("testoil"));
        assertFalse(at(new Device(null, 0)).accept("testoil"));
    }

    @Test
    void onlyTheLiquidInTheTank() {
        Device creosote = new Device(CREOSOTE, 500);
        assertNull(at(creosote).offers("testwater"));
        assertEquals("testcreosote", at(creosote).offers("testcreosote"));
        assertFalse(at(creosote).fits("testwater"));
        assertTrue(at(creosote).fits(null));
    }

    @Test
    void onlyAtTheSideTowardsTheOpening() {
        Device device = new Device(WATER, 500);
        Tank bottom = new Tank(device, ForgeDirection.DOWN, Arrays.asList(WATER));
        assertNull(bottom.offers(null));
        assertFalse(bottom.fits(null));
    }

    @Test
    void brokenPromise() {
        Device stingy = new Device(WATER, 1000);
        stingy.actualMax = 40;
        assertFalse(at(stingy).give("testwater"));
        assertEquals(1000, stingy.liters, "The little goes back");
        stingy.liters = 0;
        assertFalse(at(stingy).accept("testwater"));
        assertEquals(0, stingy.liters, "In the other direction too");
    }

    /** Holds 1,000 L and only has a connection at the top. */
    private static final class Device implements IFluidHandler {

        Fluid fluid;
        int liters;
        int actualMax = Integer.MAX_VALUE;

        Device(Fluid fluid, int liters) {
            this.fluid = fluid;
            this.liters = liters;
        }

        @Override
        public int fill(ForgeDirection side, FluidStack resource, boolean doFill) {
            if (side != ForgeDirection.UP || liters > 0 && resource.getFluid() != fluid) {
                return 0;
            }
            int amount = Math.min(resource.amount, 1000 - liters);
            if (doFill) {
                amount = Math.min(amount, actualMax);
                fluid = resource.getFluid();
                liters += amount;
            }
            return amount;
        }

        @Override
        public FluidStack drain(ForgeDirection side, FluidStack resource, boolean doDrain) {
            return resource.getFluid() == fluid ? drain(side, resource.amount, doDrain) : null;
        }

        @Override
        public FluidStack drain(ForgeDirection side, int max, boolean doDrain) {
            int amount = Math.min(max, liters);
            if (side != ForgeDirection.UP || amount == 0) {
                return null;
            }
            if (doDrain) {
                amount = Math.min(amount, actualMax);
                liters -= amount;
            }
            return new FluidStack(fluid, amount);
        }

        @Override
        public boolean canFill(ForgeDirection side, Fluid resource) {
            return true;
        }

        @Override
        public boolean canDrain(ForgeDirection side, Fluid resource) {
            return true;
        }

        @Override
        public FluidTankInfo[] getTankInfo(ForgeDirection side) {
            return new FluidTankInfo[0];
        }
    }
}
