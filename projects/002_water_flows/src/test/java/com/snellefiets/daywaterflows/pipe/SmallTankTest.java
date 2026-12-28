package com.snellefiets.daywaterflows.pipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.Test;

class SmallTankTest {

    private static final String WATER = "water";

    /** The names are in every world in which someone has placed a pipe end. */
    private static NBTTagCompound file(String liquid, int liters) {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setInteger("Liters", liters);
        nbt.setString("Liquid", liquid);
        return nbt;
    }

    private static SmallTank read(NBTTagCompound nbt) {
        SmallTank tank = new SmallTank();
        tank.read(nbt);
        return tank;
    }

    @Test
    void readAndWrittenIsTheSame() {
        for (int liters : new int[] { 1, 125, 999, SmallTank.CAPACITY }) {
            SmallTank tank = read(file(WATER, liters));
            assertEquals(liters, tank.liters());
            assertEquals(WATER, tank.liquid());
            NBTTagCompound written = new NBTTagCompound();
            tank.write(written);
            assertEquals(file(WATER, liters), written);
        }
    }

    @Test
    void anEmptyOneLeavesNoTrace() {
        SmallTank tank = read(file(WATER, 500));
        tank.empty();
        NBTTagCompound written = new NBTTagCompound();
        tank.write(written);
        assertTrue(written.hasNoTags());
        assertNull(read(written).liquid());
        assertEquals(0, read(written).liters());
    }

    @Test
    void whatCannotBeBecomesEmptyOrFull() {
        for (NBTTagCompound nonsense : new NBTTagCompound[] { file("", 500), file(WATER, -3), file(WATER, 0) }) {
            assertEquals(0, read(nonsense).liters());
            assertNull(read(nonsense).liquid());
        }
        assertEquals(SmallTank.CAPACITY, read(file(WATER, 5000)).liters());
    }

    /** A pipe end is broken. Only whole eighths can stay in the world. */
    @Test
    void onlyWholeStepsCanStandInTheWorld() {
        assertEquals(0, read(file(WATER, 124)).wholeSteps());
        assertEquals(1, read(file(WATER, 125)).wholeSteps());
        assertEquals(7, read(file(WATER, 999)).wholeSteps());
        assertEquals(8, read(file(WATER, SmallTank.CAPACITY)).wholeSteps());
    }
}
