package com.snellefiets.daycreatures.bird;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Random;

import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.Test;

class NatureTest {

    private static Nature reload(Nature nature) {
        NBTTagCompound tag = new NBTTagCompound();
        nature.write(tag);
        Nature again = new Nature(new Random(99));
        again.read(tag);
        return again;
    }

    @Test
    void staysTheSameAfterLoading() {
        Nature nature = new Nature(new Random(1));
        nature.settle(-12.5, 300.25);
        Nature again = reload(nature);
        assertEquals(nature.temperament().boldness, again.temperament().boldness);
        assertEquals(nature.temperament().curiousness, again.temperament().curiousness);
        assertArrayEquals(new double[] { -12.5, 300.25 }, again.home());
    }

    @Test
    void aWildOneHasNoHome() {
        assertNull(reload(new Nature(new Random(1))).home());
    }
}
