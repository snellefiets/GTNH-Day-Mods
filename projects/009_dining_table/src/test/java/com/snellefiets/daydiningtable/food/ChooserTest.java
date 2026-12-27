package com.snellefiets.daydiningtable.food;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

class ChooserTest {

    private static final int NEVER = Familiarity.NOT_RECENTLY;

    // region Single rules

    @Test
    void rareFirst() {
        assertEquals(
            1,
            choose(10, new Dish(0, 5, new Familiarity(3, 0, false)), new Dish(1, 1, new Familiarity(2, 19, false))));
    }

    @Test
    void newBeforeEatenLongAgo() {
        assertEquals(
            1,
            choose(
                10,
                new Dish(0, 5, new Familiarity(0, NEVER, false)),
                new Dish(1, 1, new Familiarity(0, NEVER, true))));
    }

    @Test
    void olderWhenCountsAreEqual() {
        assertEquals(
            1,
            choose(10, new Dish(0, 5, new Familiarity(2, 9, false)), new Dish(1, 1, new Familiarity(2, 4, false))));
    }

    @Test
    void otherwiseMorePointsAndThenTheFirstSlot() {
        assertEquals(
            1,
            choose(
                10,
                new Dish(0, 2, new Familiarity(0, NEVER, true)),
                new Dish(1, 6, new Familiarity(0, NEVER, true))));
        assertEquals(
            3,
            choose(
                10,
                new Dish(5, 2, new Familiarity(0, NEVER, true)),
                new Dish(3, 2, new Familiarity(0, NEVER, true))));
    }

    @Test
    void exactFit() {
        assertEquals(0, choose(18, new Dish(0, 2, new Familiarity(0, NEVER, true))));
        assertNull(Chooser.choose(Collections.singletonList(new Dish(0, 3, new Familiarity(0, NEVER, true))), 18));
    }

    @Test
    void hugeOnlyOnAnEmptyStomach() {
        List<Dish> menu = Collections.singletonList(new Dish(0, 30, new Familiarity(0, NEVER, true)));
        assertNull(Chooser.choose(menu, 1));
        assertEquals(0, Chooser.choose(menu, 0).slot);
    }

    @Test
    void saysWhyNot() {
        Dish useless = new Dish(0, 0, new Familiarity(9, 19, false));
        Dish big = new Dish(1, 6, new Familiarity(0, NEVER, true));
        assertEquals(MealState.EMPTY, Chooser.whyNot(Collections.emptyList()));
        assertEquals(MealState.NOTHING_HELPS, Chooser.whyNot(Collections.singletonList(useless)));
        assertEquals(MealState.TOO_BIG, Chooser.whyNot(Arrays.asList(useless, big)));
        assertNull(Chooser.choose(Arrays.asList(useless, big), 18));
    }

    private static int choose(int hunger, Dish... menu) {
        return Chooser.choose(Arrays.asList(menu), hunger).slot;
    }

    // endregion

    // region Whole meals, with the formula from the config of the pack

    /** A player with hunger and the last 20 meals, plus food in any amount. */
    private static final class Eater {

        final int[] values;
        final int[] eaten;
        final Deque<Integer> history = new ArrayDeque<>();
        final boolean[] eatenBefore;
        int hunger;
        int wasted;

        Eater(int... values) {
            this.values = values;
            this.eaten = new int[values.length];
            this.eatenBefore = new boolean[values.length];
        }

        private int points(int kind) {
            int count = Collections.frequency(history, kind);
            int value = values[kind];
            double early = count >= 4 ? 1 - (count - 4) / 8.0 : 1;
            double late = count - 8 < value ? 1.0 / Math.max(value, 2) : 0;
            return (int) Math.floor((float) (value * (float) Math.max(early, late)));
        }

        private List<Dish> menu() {
            List<Dish> menu = new ArrayList<>();
            List<Integer> list = new ArrayList<>(history);
            for (int i = 0; i < values.length; i++) {
                Familiarity familiarity = new Familiarity(
                    Collections.frequency(list, i),
                    list.lastIndexOf(i),
                    !eatenBefore[i]);
                menu.add(new Dish(i, points(i), familiarity));
            }
            return menu;
        }

        MealState eat() {
            while (hunger < Chooser.FULL) {
                List<Dish> menu = menu();
                Dish choice = Chooser.choose(menu, hunger);
                if (choice == null) return Chooser.whyNot(menu);
                wasted += Math.max(0, hunger + choice.points - Chooser.FULL);
                hunger = Math.min(Chooser.FULL, hunger + choice.points);
                eaten[choice.slot]++;
                eatenBefore[choice.slot] = true;
                history.addLast(choice.slot);
                if (history.size() > 20) history.removeFirst();
            }
            return MealState.FULL;
        }
    }

    @Test
    void fiveBerriesAlwaysFillAndRunDownEvenly() {
        Eater eater = new Eater(1, 1, 1, 1, 1);
        for (int day = 1; day <= 50; day++) {
            eater.hunger = 0;
            assertEquals(MealState.FULL, eater.eat());
            for (int count : eater.eaten) assertEquals(4 * day, count);
        }
    }

    @Test
    void aSingleBerryHelpsFiveTimes() {
        Eater eater = new Eater(1);
        assertEquals(MealState.NOTHING_HELPS, eater.eat());
        assertEquals(5, eater.eaten[0]);
        assertEquals(5, eater.hunger);
    }

    @Test
    void neverWastes() {
        Random random = new Random(9);
        for (int round = 0; round < 2000; round++) {
            int[] values = new int[1 + random.nextInt(8)];
            for (int i = 0; i < values.length; i++) values[i] = 1 + random.nextInt(12);
            Eater eater = new Eater(values);
            for (int meal = 0; meal < 20; meal++) {
                eater.hunger = random.nextInt(Chooser.FULL);
                MealState end = eater.eat();
                assertTrue(end == MealState.FULL || end == MealState.NOTHING_HELPS || end == MealState.TOO_BIG);
            }
            assertEquals(0, eater.wasted, () -> Arrays.toString(values));
        }
    }

    /** Small things get their turn too, although big ones fill you up faster. */
    @Test
    void bigDoesNotPushOutSmall() {
        Eater eater = new Eater(1, 1, 8, 6, 3);
        for (int meal = 0; meal < 100; meal++) {
            eater.hunger = 0;
            eater.eat();
        }
        int least = Arrays.stream(eater.eaten)
            .min()
            .getAsInt();
        int most = Arrays.stream(eater.eaten)
            .max()
            .getAsInt();
        assertTrue(least * 2 >= most, () -> Arrays.toString(eater.eaten));
    }

    // endregion
}
