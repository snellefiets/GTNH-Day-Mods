package com.snellefiets.daylib.glass.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.util.ChunkCoordinates;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.api.Inspection;
import com.snellefiets.daylib.glass.network.GlassReply;

class GlassLookTest {

    private static final ChunkCoordinates WHEAT = new ChunkCoordinates(1, 64, 1);
    private static final ChunkCoordinates CARROT = new ChunkCoordinates(2, 64, 1);

    private final List<ChunkCoordinates> asked = new ArrayList<>();
    private long millis;
    private final GlassLook look = new GlassLook(asked::add, () -> millis * 1_000_000);

    private static GlassReply about(ChunkCoordinates at) {
        return new GlassReply(at, Collections.singletonList(new Inspection(null)));
    }

    @Test
    void asksTwiceASecond() {
        for (millis = 0; millis < 2000; millis += 10) look.lookAt(new ChunkCoordinates(1, 64, 1));
        assertEquals(4, asked.size());
    }

    @Test
    void asksAtOnceAboutTheNextBlock() {
        look.lookAt(WHEAT);
        millis = 10;
        look.lookAt(CARROT);
        assertEquals(CARROT, asked.get(1));
    }

    @Test
    void showsNothingBeforeTheAnswer() {
        look.lookAt(WHEAT);
        assertTrue(
            look.seen()
                .isEmpty());
        look.receive(about(WHEAT));
        assertFalse(
            look.seen()
                .isEmpty());
    }

    @Test
    void theOldAnswerStaysForAMoment() {
        look.lookAt(WHEAT);
        look.receive(about(WHEAT));
        millis = 5000;
        look.lookAt(CARROT);
        millis = 5200;
        assertFalse(
            look.seen()
                .isEmpty());
        millis = 5300;
        assertTrue(
            look.seen()
                .isEmpty());
    }

    @Test
    void lookingAwayForgetsEverything() {
        look.lookAt(WHEAT);
        look.receive(about(WHEAT));
        look.lookAway();
        assertTrue(
            look.seen()
                .isEmpty());
        look.lookAt(CARROT);
        assertTrue(
            look.seen()
                .isEmpty());
    }

    @Test
    void onlyAnAnswerAboutThisBlockSaysThatNothingIsThere() {
        look.lookAt(WHEAT);
        assertFalse(look.isNothingThere());
        look.receive(new GlassReply(CARROT, Collections.emptyList()));
        assertFalse(look.isNothingThere());
        look.receive(new GlassReply(WHEAT, Collections.emptyList()));
        assertTrue(look.isNothingThere());
    }
}
