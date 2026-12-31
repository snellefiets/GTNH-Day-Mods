package com.snellefiets.daycreatures.place;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.UUID;

import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.Bootstrap;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class HomesDataTest {

    @BeforeAll
    static void startMinecraft() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void everythingComesBack() {
        HomesData homes = new HomesData();
        UUID one = new UUID(5, -7);
        UUID other = new UUID(-1, 1);
        for (int i = 0; i < 90; i++) homes.second(one, 100.5, -200.5);
        for (int i = 0; i < 30; i++) homes.second(one, 5000, 0);
        homes.second(other, -40, 12);
        CompoundTag saved = new CompoundTag();
        homes.write(saved);

        HomesData again = new HomesData();
        // What was in there before does not stay
        again.second(new UUID(9, 9), 0, 0);
        again.read(saved);
        CompoundTag copy = new CompoundTag();
        again.write(copy);
        assertEquals(saved, copy);
        int places = 0;
        for (Homes home : again.all()) places += home.places.size();
        assertEquals(3, places);
    }
}
