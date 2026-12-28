package com.snellefiets.daywaterflows.leveling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import org.junit.jupiter.api.Test;

class AreaWalkTest {

    private final AreaWalk walk = new AreaWalk();
    private final List<String> visited = new ArrayList<>();
    /** This many blocks still fit into this tick. */
    private int time;

    private void tick(int blocks) {
        time = blocks;
        walk.goOn(() -> time-- == 0, (x, y, z) -> visited.add(x + " " + y + " " + z));
    }

    @Test
    void withoutABeginningThereIsNothingToDo() {
        assertTrue(walk.isDone());
        tick(10);
        assertTrue(visited.isEmpty());
    }

    @Test
    void everyBlockGetsExactlyOneTurnOverSeveralTicks() {
        walk.begin(-3, 60, 100, 2);
        for (int tick = 1; tick <= 12; tick++) {
            tick(10);
            assertEquals(10 * tick, visited.size());
            assertFalse(walk.isDone());
        }
        tick(10);
        assertTrue(walk.isDone());
        assertEquals(125, visited.size());
        assertEquals(125, new HashSet<>(visited).size());
        for (String corner : new String[] { "-5 58 98", "-1 62 102", "-3 60 100", "-5 62 98" }) {
            assertTrue(visited.contains(corner), corner);
        }
        tick(10);
        assertEquals(125, visited.size());
    }

    @Test
    void aNewAreaReplacesTheOldOne() {
        walk.begin(0, 60, 0, 8);
        tick(1000);
        walk.begin(50, 60, 0, 1);
        visited.clear();
        tick(1000);
        assertEquals(27, visited.size());
        assertTrue(visited.contains("49 59 -1") && visited.contains("51 61 1"));
    }
}
