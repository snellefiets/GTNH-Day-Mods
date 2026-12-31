package com.snellefiets.daycreatures.squirrel;

import static com.snellefiets.daycreatures.DrawnWorld.FEET;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.DrawnWorld;
import com.snellefiets.daycreatures.tree.Tree;
import com.snellefiets.daycreatures.tree.TreeReader;

class SetbacksTest {

    private static final int NOW = 100;

    private final DrawnWorld wood = new DrawnWorld().oak(0, 0, 5)
        .oak(12, 0, 5);
    private final Tree home = TreeReader.from(wood, 0, FEET, 0);
    private final Tree other = TreeReader.from(wood, 12, FEET, 0);
    private final Setbacks setbacks = new Setbacks();

    @Test
    void aTreeItDidNotGetToIsAvoidedForAWhile() {
        setbacks.setOut(other);
        setbacks.failed(NOW);
        assertTrue(setbacks.avoids(other, NOW + Setbacks.UNREACHABLE_TICKS - 1));
        assertFalse(setbacks.avoids(other, NOW + Setbacks.UNREACHABLE_TICKS));
        assertFalse(setbacks.avoids(home, NOW));
    }

    /** It only sets out for its home once it has been where it wanted to go. */
    @Test
    void aVisitThatFailsIsNotTheFaultOfItsHome() {
        setbacks.setOut(home);
        setbacks.forget();
        setbacks.failed(NOW);
        assertFalse(setbacks.avoids(home, NOW));
    }

    @Test
    void onlyFourInARowAreTooMany() {
        for (int i = 0; i < 20; i++) {
            for (int failures = 1; failures < Setbacks.MOST; failures++) setbacks.failed(NOW);
            assertFalse(setbacks.areTooMany());
            setbacks.gotOn();
        }
        for (int failures = 1; failures <= Setbacks.MOST; failures++) setbacks.failed(NOW);
        assertTrue(setbacks.areTooMany());
    }
}
