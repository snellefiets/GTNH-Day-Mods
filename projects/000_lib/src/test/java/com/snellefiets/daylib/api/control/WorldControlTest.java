package com.snellefiets.daylib.api.control;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class WorldControlTest {

    private double speed = 1.5;

    @AfterEach
    void nobodyWatches() {
        WorldControl.watch(null);
    }

    @Test
    void whoWatchesHearsWhatHappens() {
        List<String> heard = new ArrayList<>();
        WorldControl.watch((modId, event, thing, data) -> heard.add(modId + " " + event + " " + thing + " " + data));
        assertTrue(WorldControl.isWatched());
        WorldControl.tell("daycreatures", "hurt", "deer-1", "by", "player-1", "health", 12);
        assertEquals("[daycreatures hurt deer-1 {by=player-1, health=12}]", heard.toString());
    }

    @Test
    void nobodyHasToWatch() {
        assertFalse(WorldControl.isWatched());
        WorldControl.tell("daycreatures", "hurt", "deer-1");
    }

    @Test
    void aSettingKnowsHowItWas() {
        WorldSetting setting = new WorldSetting("speed", "blocks a second", () -> speed, to -> speed = to)
            .between(0.5, 3);
        setting.set(3);
        assertEquals(3, setting.value());
        assertThrows(IllegalArgumentException.class, () -> setting.set(3.1));
        assertThrows(IllegalArgumentException.class, () -> setting.set(Double.NaN));
        assertEquals(3, speed);
        setting.reset();
        assertEquals(1.5, speed);
    }
}
