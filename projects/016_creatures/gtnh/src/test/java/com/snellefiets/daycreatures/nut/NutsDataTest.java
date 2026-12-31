package com.snellefiets.daycreatures.nut;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.Test;

class NutsDataTest {

    private static final Seedling BIRCH = new Seedling("minecraft:sapling", 2);

    @Test
    void everythingComesBack() {
        NutsData nuts = new NutsData("test");
        nuts.nuts.round = 12;
        Nut young = new Nut(1, 64, -3, BIRCH);
        Nut old = new Nut(-200, 70, 900, BIRCH);
        old.age = 5;
        old.sprouts = true;
        nuts.bury(young);
        nuts.bury(old);
        NBTTagCompound saved = new NBTTagCompound();
        nuts.writeToNBT(saved);

        NutsData again = new NutsData("test");
        again.readFromNBT(saved);
        NBTTagCompound copy = new NBTTagCompound();
        again.writeToNBT(copy);
        assertEquals(saved, copy);
        assertEquals(12, again.nuts.round);
        int nutsThere = 0;
        for (Nut nut : again.nuts.all()) {
            nutsThere++;
            assertEquals(nut.x == old.x, nut.sprouts);
        }
        assertEquals(2, nutsThere);
    }

    @Test
    void aNutIsTakenOnlyOnce() {
        NutsData nuts = new NutsData("test");
        Nut nut = new Nut(1, 64, -3, BIRCH);
        nuts.bury(nut);
        assertTrue(nuts.remove(nut));
        assertFalse(nuts.remove(nut));
    }
}
