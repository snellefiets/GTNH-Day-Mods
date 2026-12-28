package com.snellefiets.daylib.glass;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

import net.minecraft.world.World;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.api.IInspector;
import com.snellefiets.daylib.api.Inspection;

class InspectorsTest {

    /** Knows the blocks at one height. */
    private static final class AtHeight implements IInspector {

        private final String topic;
        private final int height;
        private final Inspection answer;

        AtHeight(String topic, int height, Inspection answer) {
            this.topic = topic;
            this.height = height;
            this.answer = answer;
        }

        @Override
        public String topic() {
            return topic;
        }

        @Override
        public boolean knows(World world, int x, int y, int z) {
            return y == height;
        }

        @Override
        public Inspection inspect(World world, int x, int y, int z) {
            return answer;
        }
    }

    private static final class Broken implements IInspector {

        @Override
        public String topic() {
            throw new NoSuchMethodError("topic");
        }

        @Override
        public boolean knows(World world, int x, int y, int z) {
            throw new IllegalStateException("knows");
        }

        @Override
        public Inspection inspect(World world, int x, int y, int z) {
            throw new IllegalStateException("inspect");
        }
    }

    private final Inspectors inspectors = new Inspectors();
    private final Inspection crop = new Inspection(null);
    private final Inspection pipe = new Inspection(null);

    @Test
    void withoutModsNothingIsKnown() {
        assertTrue(inspectors.isEmpty());
        assertFalse(inspectors.knows(null, 0, 5, 0));
        assertTrue(
            inspectors.inspect(null, 0, 5, 0)
                .isEmpty());
    }

    @Test
    void onlyWhoKnowsTheBlockIsAsked() {
        inspectors.put("crops", new AtHeight("Crops", 5, crop));
        inspectors.put("pipes", new AtHeight("Pipes", 6, pipe));
        assertFalse(inspectors.isEmpty());
        assertTrue(inspectors.knows(null, 0, 5, 0));
        assertFalse(inspectors.knows(null, 0, 7, 0));
        List<Inspection> seen = inspectors.inspect(null, 0, 6, 0);
        assertEquals(1, seen.size());
        assertSame(pipe, seen.get(0));
    }

    @Test
    void severalModsComeInAlphabeticalOrder() {
        inspectors.put("pipes", new AtHeight("Pipes", 5, pipe));
        inspectors.put("crops", new AtHeight("Crops", 5, crop));
        List<Inspection> seen = inspectors.inspect(null, 0, 5, 0);
        assertSame(crop, seen.get(0));
        assertSame(pipe, seen.get(1));
        assertEquals(Arrays.asList("Crops", "Pipes"), inspectors.topics());
    }

    @Test
    void nothingToSayAfterAll() {
        inspectors.put("crops", new AtHeight("Crops", 5, null));
        assertTrue(
            inspectors.inspect(null, 0, 5, 0)
                .isEmpty());
    }

    @Test
    void aBrokenModDoesNotDisturbTheOthers() {
        inspectors.put("broken", new Broken());
        inspectors.put("crops", new AtHeight("Crops", 5, crop));
        assertTrue(inspectors.knows(null, 0, 5, 0));
        assertFalse(inspectors.knows(null, 0, 6, 0));
        assertSame(
            crop,
            inspectors.inspect(null, 0, 5, 0)
                .get(0));
        assertEquals(Arrays.asList("Crops"), inspectors.topics());
    }
}
