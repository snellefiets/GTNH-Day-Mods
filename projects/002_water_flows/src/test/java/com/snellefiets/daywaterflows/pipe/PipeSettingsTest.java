package com.snellefiets.daywaterflows.pipe;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PipeSettingsTest {

    /** 2 L are 1 EU. Half an EU costs a whole one, otherwise the last liter would be free. */
    @Test
    void roundsUpToWholeEU() {
        assertEquals(0, PipeSettings.euFor(0));
        assertEquals(1, PipeSettings.euFor(1));
        assertEquals(1, PipeSettings.euFor(2));
        assertEquals(63, PipeSettings.euFor(125));
        assertEquals(64, PipeSettings.euFor(128));
    }
}
