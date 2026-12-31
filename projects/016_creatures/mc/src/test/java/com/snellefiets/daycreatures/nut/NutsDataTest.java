package com.snellefiets.daycreatures.nut;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.Bootstrap;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class NutsDataTest {

    private static final Seedling BIRCH = new Seedling("minecraft:birch_sapling");

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void everythingComesBack() {
        NutsData nuts = new NutsData();
        nuts.nuts.round = 12;
        Nut young = new Nut(1, 64, -3, BIRCH);
        Nut old = new Nut(-200, 70, 900, BIRCH);
        old.age = 5;
        old.sprouts = true;
        nuts.bury(young);
        nuts.bury(old);
        CompoundTag saved = new CompoundTag();
        nuts.write(saved);

        NutsData again = new NutsData();
        again.read(saved);
        CompoundTag copy = new CompoundTag();
        again.write(copy);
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
        NutsData nuts = new NutsData();
        Nut nut = new Nut(1, 64, -3, BIRCH);
        nuts.bury(nut);
        assertTrue(nuts.remove(nut));
        assertFalse(nuts.remove(nut));
    }
}
