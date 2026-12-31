package com.snellefiets.daycreatures.life;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import java.util.UUID;

import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.mind.Weights;

class VitalsTest {

    private final Random random = new Random(3);

    private static NBTTagCompound saved(Vitals vitals) {
        NBTTagCompound tag = new NBTTagCompound();
        vitals.write(tag);
        return tag;
    }

    @Test
    void everythingComesBack() {
        Vitals vitals = Vitals.settler(Species.DEER, 4000, random)
            .child(new UUID(3, 4), Species.DEER, 5000, random);
        vitals.age = 3;
        vitals.fed = 0.25F;
        vitals.crowded = 2;
        vitals.round = 77;
        vitals.due = Decision.YOUNG;
        vitals.dueDay = 12;
        vitals.litter = 3;
        NBTTagCompound saved = saved(vitals);
        Vitals again = Vitals.read(saved, Species.DEER, 0, random);
        assertEquals(saved, saved(again));
        assertEquals(new UUID(3, 4), again.parent);
        assertEquals(3, again.litter);
    }

    @Test
    void anAnimalFromTheFirstVersionGetsAnAge() {
        for (int i = 0; i < 100; i++) {
            Vitals vitals = Vitals.read(new NBTTagCompound(), Species.SQUIRREL, 0, random);
            assertTrue(vitals.age >= Weights.ADULT && vitals.age < vitals.lifespan);
        }
    }

    @Test
    void brokenValuesDoNoHarm() {
        NBTTagCompound saved = saved(Vitals.newborn(Species.HARE, 0, random));
        saved.setByte("Due", (byte) 99);
        saved.setString("Parent", "nobody");
        Vitals vitals = Vitals.read(saved, Species.HARE, 0, random);
        assertEquals(Decision.STAY, vitals.due);
        assertNull(vitals.parent);
        assertEquals(1, vitals.litter);
    }
}
