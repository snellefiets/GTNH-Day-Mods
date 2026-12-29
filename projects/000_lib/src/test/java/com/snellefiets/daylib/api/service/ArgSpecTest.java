package com.snellefiets.daylib.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;

import org.junit.jupiter.api.Test;

class ArgSpecTest {

    private static final ArgSpec FLEE = new ArgSpec().text("from", 10, "whom")
        .whole("blocks", 1, 64, "how far")
        .optional("blocks")
        .word("way", "which way", "away", "open")
        .optional("way");

    private static Args check(ArgSpec spec, Object... namesAndValues) {
        return spec.check(ServiceMessages.of(namesAndValues));
    }

    private static String refused(ArgSpec spec, Object... namesAndValues) {
        return assertThrows(IllegalArgumentException.class, () -> check(spec, namesAndValues)).getMessage();
    }

    @Test
    void takesWhatFits() {
        Args args = check(FLEE, "from", "player-1", "blocks", 24.0, "way", "open");
        assertEquals("player-1", args.text("from"));
        assertEquals(24, args.whole("blocks"));
        assertEquals("open", args.text("way"));
        assertFalse(check(FLEE, "from", "fox-1").has("blocks"));
    }

    @Test
    void saysWhatDoesNotFit() {
        assertEquals("missing: from", refused(FLEE, "blocks", 3));
        assertEquals("unknown: speed", refused(FLEE, "from", "a", "speed", 3));
        assertEquals("blocks is out of range, from 1 to 64", refused(FLEE, "from", "a", "blocks", 65));
        assertEquals("blocks is not a whole number", refused(FLEE, "from", "a", "blocks", 1.5));
        assertEquals("way is none of [away, open]", refused(FLEE, "from", "a", "way", "up"));
        assertEquals("from has the wrong length, from 1 to 10", refused(FLEE, "from", ""));
        assertEquals("from is not a text", refused(FLEE, "from", 7));
    }

    @Test
    void onlyOneOfTheGroupsAndThatOneComplete() {
        ArgSpec target = new ArgSpec().text("player", 10, null)
            .position()
            .oneOf("player")
            .oneOf("x", "y", "z");
        check(target, "player", "a");
        check(target, "x", 1, "y", 2, "z", 3);
        refused(target, "x", 1, "y", 2);
        refused(target, "x", 1, "y", 2, "z", 3, "player", "a");
    }

    @Test
    @SuppressWarnings("unchecked")
    void describesItselfAsASchema() {
        Map<String, Object> properties = (Map<String, Object>) FLEE.schema()
            .get("properties");
        assertEquals(
            "{type=string, description=whom, minLength=1, maxLength=10}",
            String.valueOf(properties.get("from")));
        assertEquals(
            "{type=integer, description=how far, minimum=1, maximum=64}",
            String.valueOf(properties.get("blocks")));
        assertEquals("{type=string, description=which way, enum=[away, open]}", String.valueOf(properties.get("way")));
        assertEquals(
            "[from]",
            String.valueOf(
                FLEE.schema()
                    .get("required")));
    }
}
