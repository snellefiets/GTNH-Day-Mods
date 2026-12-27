package com.snellefiets.daylib.powerunit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.Test;

class SteamTankTest {

    private int capacity = 2000;
    private int litersPerHiss = 400;
    private final SteamTank tank = newTank();

    private SteamTank newTank() {
        return new SteamTank(() -> capacity, () -> litersPerHiss);
    }

    /** Draws and hisses like the block does. */
    private boolean drawAndHiss(long eu) {
        tank.draw(eu);
        if (!tank.isHissDue()) return false;
        tank.hiss();
        return true;
    }

    private static NBTTagCompound saved(SteamTank tank) {
        NBTTagCompound nbt = new NBTTagCompound();
        tank.writeToNBT(nbt);
        return nbt;
    }

    @Test
    void fullTankTakesNothing() {
        tank.add(1500);
        assertEquals(300, tank.roomFor(300));
        assertEquals(500, tank.roomFor(800));
        tank.add(500);
        assertEquals(0, tank.roomFor(1));
        assertEquals(2000, tank.steam());
    }

    @Test
    void tooLittleSteamGivesNoEnergy() {
        assertEquals(0, tank.availableEU());
        tank.add(1);
        assertEquals(0, tank.availableEU());
        tank.add(1);
        assertEquals(1, tank.availableEU());
    }

    @Test
    void oddLiterStaysInTheTank() {
        tank.add(401);
        assertEquals(200, tank.availableEU());
        tank.draw(200);
        assertEquals(1, tank.steam());
        assertEquals(0, tank.availableEU());
        tank.add(1);
        assertEquals(1, tank.availableEU());
    }

    @Test
    void hissesAgainAfterEveryFullAmount() {
        tank.add(2000);
        int hisses = 0;
        for (int draws = 1; draws <= 20; draws++) {
            boolean hissed = drawAndHiss(50);
            assertEquals(draws % 4 == 0, hissed, "after " + draws * 100 + " L");
            if (hissed) hisses++;
        }
        assertEquals(5, hisses);
    }

    @Test
    void whatIsLeftCountsTowardsTheNextHiss() {
        tank.add(2000);
        assertTrue(drawAndHiss(250));
        assertFalse(drawAndHiss(149));
        assertTrue(drawAndHiss(1));
    }

    @Test
    void hissesOnlyOnceHoweverMuchIsDrawn() {
        tank.add(2000);
        assertTrue(drawAndHiss(1000));
        assertFalse(tank.isHissDue());
    }

    @Test
    void tankMadeSmallerWhilePlayingTakesNothingUntilThereIsRoom() {
        tank.add(2000);
        capacity = 1000;
        assertEquals(0, tank.roomFor(500));
        assertEquals(2000, tank.steam());
        tank.draw(600);
        assertEquals(200, tank.roomFor(500));
    }

    @Test
    void tankMadeSmallerLosesTheRestWhenLoading() {
        tank.add(2000);
        NBTTagCompound nbt = saved(tank);
        capacity = 1000;
        SteamTank loaded = newTank();
        loaded.readFromNBT(nbt);
        assertEquals(1000, loaded.steam());
    }

    @Test
    void savedAndLoadedEverythingIsTheSame() {
        tank.add(777);
        tank.draw(150);
        NBTTagCompound nbt = saved(tank);
        SteamTank loaded = newTank();
        loaded.readFromNBT(nbt);
        assertEquals(477, loaded.steam());
        assertEquals(nbt, saved(loaded));
        // 300 L were used before saving, 100 L are missing for a hiss
        loaded.draw(49);
        assertFalse(loaded.isHissDue());
        loaded.draw(1);
        assertTrue(loaded.isHissDue());
    }

    @Test
    void namesInTheSaveFileStayTheSame() {
        tank.add(777);
        tank.draw(150);
        NBTTagCompound nbt = saved(tank);
        assertEquals(477, nbt.getInteger("Dampf"));
        assertEquals(300, nbt.getInteger("Ablass"));
        assertEquals(
            2,
            nbt.func_150296_c()
                .size());
    }

    @Test
    void brokenSaveFileGivesAnEmptyTank() {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setInteger("Dampf", -5);
        tank.readFromNBT(nbt);
        assertEquals(0, tank.steam());
    }
}
