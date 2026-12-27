package com.snellefiets.daylift.platform;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.api.IPowerUnit;
import com.snellefiets.daylift.DayLiftConfig;
import com.snellefiets.daylift.DefaultConfig;
import com.snellefiets.daylift.FakePowerUnit;

/** 80 L/s, so 2 EU per tick and 40 EU per second. */
class SteamSupplyTest {

    private final List<IPowerUnit> atTheTrack = new ArrayList<>();
    private int searches;
    private final SteamSupply supply = new SteamSupply(() -> {
        searches++;
        return new ArrayList<>(atTheTrack);
    });

    @BeforeEach
    void setDefaults() {
        DefaultConfig.set();
    }

    @Test
    void oneAfterTheOther() {
        FakePowerUnit first = new FakePowerUnit(4);
        FakePowerUnit second = new FakePowerUnit(100);
        atTheTrack.addAll(Arrays.asList(first, second));
        supply.startAnew();
        for (int i = 0; i < 3; i++) assertTrue(supply.pay());
        assertEquals(0, first.availableEU());
        assertEquals(98, second.availableEU());
        // Searching the track every tick would be expensive
        assertEquals(1, searches);
    }

    @Test
    void goesOnOnlyWithEnoughForASecond() {
        FakePowerUnit unit = new FakePowerUnit(2);
        atTheTrack.add(unit);
        supply.startAnew();
        assertTrue(supply.pay());
        assertFalse(supply.pay());
        assertTrue(supply.hasRunOut());
        unit.fill(39);
        supply.checkAgain(1);
        assertTrue(supply.hasRunOut());
        unit.fill(1);
        supply.checkAgain(2);
        assertFalse(supply.hasRunOut());
    }

    /** Somebody puts a new one beside the track while the platform waits. */
    @Test
    void findsANewOneWithinASecond() {
        supply.startAnew();
        assertFalse(supply.pay());
        atTheTrack.add(new FakePowerUnit(1000));
        for (int tick = 1; tick < 20; tick++) supply.checkAgain(tick);
        assertTrue(supply.hasRunOut());
        supply.checkAgain(20);
        assertFalse(supply.hasRunOut());
        assertTrue(supply.pay());
    }

    @Test
    void whoeverUsesNothingNeedsNothing() {
        DayLiftConfig.Ride.steamLitersPerSecond = 0;
        supply.startAnew();
        assertTrue(supply.pay());
        assertEquals(0, SteamSupply.neededFor(63));
    }

    /** Per tick only one of them pays, so 1 EU left over in each is of no use. */
    @Test
    void smallRestsDoNotCount() {
        assertEquals(12, SteamSupply.available(Arrays.asList(new FakePowerUnit(9), new FakePowerUnit(5))));
    }

    /** The whole column takes 147 ticks. */
    @Test
    void demandForACall() {
        assertEquals(294, SteamSupply.neededFor(63));
        assertEquals(0, SteamSupply.neededFor(0));
    }
}
