package com.snellefiets.daylib.powerunit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

import org.junit.jupiter.api.Test;

class PowerUnitSidesTest {

    private static final ForgeDirection[] ALL = ForgeDirection.VALID_DIRECTIONS;
    private static final ForgeDirection[] PLAYER_SIDES = { ForgeDirection.NORTH, ForgeDirection.SOUTH,
        ForgeDirection.WEST, ForgeDirection.EAST };

    @Test
    void gaugeIsOppositeTheMountSide() {
        for (ForgeDirection mountSide : ALL) {
            for (ForgeDirection player : PLAYER_SIDES) {
                assertEquals(mountSide.getOpposite(), PowerUnitSides.whenPlaced(mountSide, player).gauge);
            }
        }
    }

    @Test
    void ventPointsUpOrElseToThePlayer() {
        for (ForgeDirection mountSide : ALL) {
            for (ForgeDirection player : PLAYER_SIDES) {
                ForgeDirection vent = PowerUnitSides.whenPlaced(mountSide, player).vent;
                assertEquals(mountSide.offsetY == 0 ? ForgeDirection.UP : player, vent);
            }
        }
    }

    @Test
    void ventAndGaugeSwapWhenTheyMeet() {
        PowerUnitSides before = PowerUnitSides.whenPlaced(ForgeDirection.SOUTH, ForgeDirection.NORTH);
        PowerUnitSides after = before.turned(ForgeDirection.NORTH);
        assertEquals(ForgeDirection.NORTH, after.vent);
        assertEquals(ForgeDirection.UP, after.gauge);
    }

    /**
     * However often and wherever the vent is turned: It ends up where it should, and the gauge is never on its side.
     */
    @Test
    void ventTurnsToAllSixSides() {
        for (ForgeDirection against : ALL) {
            for (ForgeDirection player : PLAYER_SIDES) {
                PowerUnitSides start = PowerUnitSides.whenPlaced(against, player);
                check(start);
                for (ForgeDirection first : ALL) {
                    for (ForgeDirection second : ALL) {
                        PowerUnitSides once = start.turned(first);
                        PowerUnitSides twice = once.turned(second);
                        assertEquals(first, once.vent);
                        assertEquals(second, twice.vent);
                        check(once);
                        check(twice);
                    }
                }
            }
        }
    }

    @Test
    void savedAndLoadedTheSidesAreTheSame() {
        for (ForgeDirection vent : ALL) {
            for (ForgeDirection gauge : ALL) {
                NBTTagCompound nbt = new NBTTagCompound();
                new PowerUnitSides(vent, gauge).writeToNBT(nbt);
                PowerUnitSides loaded = PowerUnitSides.readFromNBT(nbt);
                assertEquals(vent, loaded.vent);
                assertEquals(gauge, loaded.gauge);
            }
        }
    }

    @Test
    void namesInTheSaveFileStayTheSame() {
        NBTTagCompound nbt = new NBTTagCompound();
        new PowerUnitSides(ForgeDirection.UP, ForgeDirection.NORTH).writeToNBT(nbt);
        assertEquals(ForgeDirection.UP.ordinal(), nbt.getByte("Abzug"));
        assertEquals(ForgeDirection.NORTH.ordinal(), nbt.getByte("Anzeige"));
    }

    @Test
    void unitFromBeforeVentsExistedHasNoSides() {
        assertNull(PowerUnitSides.readFromNBT(new NBTTagCompound()));
    }

    private static void check(PowerUnitSides sides) {
        assertNotEquals(sides.vent, sides.gauge);
        assertTrue(sides.vent != ForgeDirection.UNKNOWN && sides.gauge != ForgeDirection.UNKNOWN);
    }
}
