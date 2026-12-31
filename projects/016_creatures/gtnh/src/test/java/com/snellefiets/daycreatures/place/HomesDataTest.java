package com.snellefiets.daycreatures.place;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.UUID;

import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.Test;

class HomesDataTest {

    @Test
    void everythingComesBack() {
        HomesData homes = new HomesData("test");
        UUID one = new UUID(5, -7);
        UUID other = new UUID(-1, 1);
        for (int i = 0; i < 90; i++) homes.second(one, 100.5, -200.5);
        for (int i = 0; i < 30; i++) homes.second(one, 5000, 0);
        homes.second(other, -40, 12);
        NBTTagCompound saved = new NBTTagCompound();
        homes.writeToNBT(saved);

        HomesData again = new HomesData("test");
        // What was in there before does not stay
        again.second(new UUID(9, 9), 0, 0);
        again.readFromNBT(saved);
        NBTTagCompound copy = new NBTTagCompound();
        again.writeToNBT(copy);
        assertEquals(saved, copy);
        int places = 0;
        for (Homes home : again.all()) places += home.places.size();
        assertEquals(3, places);
    }
}
