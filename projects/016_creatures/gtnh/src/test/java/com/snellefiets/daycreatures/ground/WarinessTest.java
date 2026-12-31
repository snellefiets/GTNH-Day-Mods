package com.snellefiets.daycreatures.ground;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.ground.Wariness.Pace;
import com.snellefiets.daycreatures.ground.Wariness.Reaction;

class WarinessTest {

    private static final double SHY = Wariness.courage(0, 1);
    private static final double BOLD = Wariness.courage(1, 1);

    private static Reaction hare(double distance, Pace pace, double courage) {
        return Manners.HARE.wariness.to(distance, pace, courage);
    }

    private static Reaction fox(double distance, Pace pace, double courage) {
        return Manners.FOX.wariness.to(distance, pace, courage);
    }

    private static Reaction mouse(double distance, Pace pace) {
        return Manners.MOUSE.wariness.to(distance, pace, SHY);
    }

    @Test
    void aHareWatchesThenDucksThenRuns() {
        assertEquals(Reaction.NONE, hare(30, Pace.WALKING, SHY));
        assertEquals(Reaction.WATCH, hare(18, Pace.WALKING, SHY));
        assertEquals(Reaction.DUCK, hare(12, Pace.WALKING, SHY));
        assertEquals(Reaction.FLEE, hare(7, Pace.WALKING, SHY));
    }

    @Test
    void evenTheBoldestOneRunsFromSomebodyWhoRuns() {
        assertEquals(Reaction.FLEE, hare(10, Pace.RUNNING, BOLD));
        assertTrue(hare(9, Pace.WALKING, BOLD) != Reaction.FLEE);
    }

    @Test
    void whoSneaksGetsClose() {
        assertTrue(hare(5, Pace.SNEAKING, SHY) != Reaction.FLEE);
        assertEquals(Reaction.FLEE, hare(3, Pace.SNEAKING, SHY));
    }

    @Test
    void whoStandsStillIsOnlyWatched() {
        assertEquals(Reaction.WATCH, hare(5, Pace.STANDING, SHY));
        assertEquals(Reaction.FLEE, hare(3, Pace.STANDING, SHY));
    }

    @Test
    void aHungryOneLetsAHumanComeCloser() {
        double starving = Wariness.courage(0, 0);
        assertEquals(Reaction.FLEE, hare(8, Pace.WALKING, SHY));
        assertEquals(Reaction.DUCK, hare(8, Pace.WALKING, starving));
    }

    @Test
    void aMouseNeverSitsAndStares() {
        assertEquals(Reaction.NONE, mouse(12, Pace.WALKING));
        assertEquals(Reaction.DUCK, mouse(6, Pace.WALKING));
        assertEquals(Reaction.FLEE, mouse(4, Pace.WALKING));
        assertEquals(Reaction.NONE, mouse(5, Pace.STANDING));
    }

    @Test
    void aFoxNeverLetsAnybodyWalkCloserThanTenBlocks() {
        assertEquals(Reaction.WATCH, fox(24, Pace.WALKING, SHY));
        assertEquals(Reaction.FLEE, fox(10, Pace.WALKING, BOLD));
        assertTrue(fox(7, Pace.SNEAKING, SHY) != Reaction.FLEE);
    }

    @Test
    void paceOfAHuman() {
        assertEquals(Pace.STANDING, Pace.of(0, false, false));
        assertEquals(Pace.WALKING, Pace.of(0.2, false, false));
        assertEquals(Pace.SNEAKING, Pace.of(0.06, false, true));
        assertEquals(Pace.RUNNING, Pace.of(0.27, true, false));
        assertEquals(Pace.RUNNING, Pace.of(0.6, false, false), "riding");
    }
}
