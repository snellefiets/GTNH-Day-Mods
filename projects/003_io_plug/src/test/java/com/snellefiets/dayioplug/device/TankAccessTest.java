package com.snellefiets.dayioplug.device;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.snellefiets.dayioplug.GameStandIn;

class TankAccessTest {

    private static final int CAPACITY = 1000;

    private final Machine machine = new Machine();
    private final TankAccess access = new TankAccess(machine, new CrashGuard(() -> "test tank"));

    @BeforeAll
    static void startGame() {
        GameStandIn.start();
    }

    /** Accepts at the top, gives at the bottom, crashes in the north and tells nothing everywhere else. */
    private static class Machine implements IFluidHandler {

        private final FluidTank tank = new FluidTank(CAPACITY);
        private boolean knowsOnlyAmounts;

        @Override
        public int fill(ForgeDirection side, FluidStack inflow, boolean doIt) {
            return side == ForgeDirection.UP ? tank.fill(inflow, doIt) : 0;
        }

        @Override
        public FluidStack drain(ForgeDirection side, FluidStack wanted, boolean doIt) {
            return knowsOnlyAmounts ? null : drain(side, wanted.amount, doIt);
        }

        @Override
        public FluidStack drain(ForgeDirection side, int amount, boolean doIt) {
            return side == ForgeDirection.DOWN ? tank.drain(amount, doIt) : null;
        }

        @Override
        public boolean canFill(ForgeDirection side, Fluid fluid) {
            return true;
        }

        @Override
        public boolean canDrain(ForgeDirection side, Fluid fluid) {
            return true;
        }

        @Override
        public FluidTankInfo[] getTankInfo(ForgeDirection side) {
            if (side == ForgeDirection.NORTH) throw new IllegalStateException();
            if (side != ForgeDirection.UP) return null;
            return new FluidTankInfo[] { null, new FluidTankInfo(null, 0), tank.getInfo() };
        }
    }

    @Test
    void onlyRealTanksCount() {
        assertEquals(1, access.tanks().length);
        assertNull(access.firstContents());
    }

    @Test
    void fillingFindsTheRightSide() {
        assertTrue(access.canInsert(FluidRegistry.WATER));
        assertEquals(0, machine.tank.getFluidAmount(), "A question must not fill anything");
        assertEquals(CAPACITY, access.fill(water(CAPACITY + 1), true));
        assertFalse(access.canInsert(FluidRegistry.WATER));
        assertEquals(CAPACITY, access.firstContents().amount);
    }

    @Test
    void drainingFindsTheRightSide() {
        machine.tank.setFluid(water(300));
        assertTrue(access.canExtract(water(1)));
        assertFalse(access.canExtract(new FluidStack(FluidRegistry.LAVA, 1)));
        assertEquals(300, machine.tank.getFluidAmount(), "A question must not take anything");
        assertEquals(200, access.take(water(200), true).amount);
        assertEquals(100, machine.tank.getFluidAmount());
    }

    /** Some devices do not understand which fluid is wanted. */
    @Test
    void drainingWorksByAmountToo() {
        machine.knowsOnlyAmounts = true;
        machine.tank.setFluid(water(300));
        assertEquals(200, access.take(water(200), true).amount);
        assertNull(access.take(new FluidStack(FluidRegistry.LAVA, 1), true));
        assertEquals(100, machine.tank.getFluidAmount());
    }

    private static FluidStack water(int liters) {
        return new FluidStack(FluidRegistry.WATER, liters);
    }
}
