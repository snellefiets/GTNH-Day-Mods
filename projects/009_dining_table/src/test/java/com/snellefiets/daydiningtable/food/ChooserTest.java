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
            choose(10, dish(0, 5, new Familiarity(3, 0, false)), dish(1, 1, new Familiarity(2, 19, false))));
    }

    @Test
    void newBeforeEatenLongAgo() {
        assertEquals(
            1,
            choose(10, dish(0, 5, new Familiarity(0, NEVER, false)), dish(1, 1, new Familiarity(0, NEVER, true))));
    }

    @Test
    void olderWhenEverythingElseIsEqual() {
        assertEquals(1, choose(10, dish(0, 5, new Familiarity(2, 9, false)), dish(1, 5, new Familiarity(2, 4, false))));
    }

    @Test
    void otherwiseMorePointsAndThenTheFirstSlot() {
        assertEquals(
            1,
            choose(10, dish(0, 2, new Familiarity(0, NEVER, true)), dish(1, 6, new Familiarity(0, NEVER, true))));
        assertEquals(
            3,
            choose(10, dish(5, 2, new Familiarity(0, NEVER, true)), dish(3, 2, new Familiarity(0, NEVER, true))));
    }

    @Test
    void exactFit() {
        assertEquals(0, choose(18, dish(0, 2, new Familiarity(0, NEVER, true))));
        assertNull(choice(18, dish(0, 3, new Familiarity(0, NEVER, true))));
    }

    @Test
    void hugeOnlyOnAnEmptyStomach() {
        List<Dish> menu = Collections.singletonList(dish(0, 30, new Familiarity(0, NEVER, true)));
        assertNull(choice(1, menu.get(0)));
        assertEquals(0, choose(0, menu.get(0)));
    }

    @Test
    void saysWhyNot() {
        Dish useless = dish(0, 0, new Familiarity(9, 19, false));
        Dish big = dish(1, 6, new Familiarity(0, NEVER, true));
        assertEquals(MealState.EMPTY, Chooser.whyNot(Collections.emptyList()));
        assertEquals(MealState.NOTHING_HELPS, Chooser.whyNot(Collections.singletonList(useless)));
        assertEquals(MealState.TOO_BIG, Chooser.whyNot(Arrays.asList(useless, big)));
        assertNull(choice(18, useless, big));
    }

    private static int choose(int hunger, Dish... menu) {
        return choice(hunger, menu).slot;
    }

    private static Dish choice(int hunger, Dish... menu) {
        return Chooser.choose(Arrays.asList(menu), hunger, EatingHabits.DEFAULT, new Random(1));
    }

    /** Food that still gives everything. */
    private static Dish dish(int slot, int points, Familiarity familiarity) {
        return new Dish(slot, points, points, familiarity);
    }

    private static int chooseAs(Rotation rotation, Ranking ranking, Dish... menu) {
        return Chooser.choose(Arrays.asList(menu), 0, new EatingHabits(rotation, ranking), new Random(1)).slot;
    }

    // endregion

    // region Habits

    @Test
    void rankingDecidesAmongEquallyRare() {
        Dish weak = dish(0, 1, new Familiarity(1, 3, false));
        Dish middle = dish(1, 4, new Familiarity(1, 0, false));
        Dish strong = dish(2, 8, new Familiarity(1, 9, false));
        assertEquals(2, chooseAs(Rotation.ONE_OF_EACH, Ranking.STRONGEST, weak, middle, strong));
        assertEquals(0, chooseAs(Rotation.ONE_OF_EACH, Ranking.WEAKEST, weak, middle, strong));
    }

    @Test
    void rareStaysFirstWhateverTheRanking() {
        Dish rare = dish(0, 4, new Familiarity(0, NEVER, false));
        Dish weak = dish(1, 1, new Familiarity(1, 0, false));
        Dish strong = dish(2, 8, new Familiarity(1, 1, false));
        for (Ranking ranking : Ranking.values()) {
            assertEquals(0, chooseAs(Rotation.ONE_OF_EACH, ranking, strong, weak, rare), ranking.name());
        }
    }

    @Test
    void repeatStaysWithTheSameFoodWhateverTheRanking() {
        Dish same = dish(1, 4, new Familiarity(3, 9, false)).afterEatingIt();
        Dish weak = dish(0, 1, new Familiarity(0, NEVER, true));
        Dish strong = dish(2, 8, new Familiarity(0, NEVER, true));
        for (Ranking ranking : Ranking.values()) {
            assertEquals(1, chooseAs(Rotation.REPEAT_EACH, ranking, strong, weak, same), ranking.name());
        }
    }

    @Test
    void repeatGoesOnAsSoonAsTheFoodGivesLess() {
        Dish same = new Dish(1, 7, 8, new Familiarity(5, 9, false)).afterEatingIt();
        Dish weak = dish(0, 1, new Familiarity(4, 0, false));
        Dish middle = dish(2, 3, new Familiarity(4, 0, false));
        assertEquals(2, chooseAs(Rotation.REPEAT_EACH, Ranking.STRONGEST, same, weak, middle));
        assertEquals(0, chooseAs(Rotation.REPEAT_EACH, Ranking.WEAKEST, same, weak, middle));
    }

    @Test
    void repeatDoesNotStayWhenEverythingIsWeakened() {
        Dish same = new Dish(0, 3, 8, new Familiarity(7, 9, false)).afterEatingIt();
        Dish other = new Dish(1, 5, 6, new Familiarity(5, 4, false));
        assertEquals(1, chooseAs(Rotation.REPEAT_EACH, Ranking.STRONGEST, same, other));
        assertEquals(0, chooseAs(Rotation.REPEAT_EACH, Ranking.WEAKEST, same, other));
    }

    @Test
    void repeatLeavesWhatNoLongerFits() {
        Dish same = dish(0, 6, new Familiarity(2, 9, false)).afterEatingIt();
        Dish small = dish(1, 2, new Familiarity(2, 1, false));
        EatingHabits habits = new EatingHabits(Rotation.REPEAT_EACH, Ranking.STRONGEST);
        assertEquals(1, Chooser.choose(Arrays.asList(same, small), 16, habits, new Random(1)).slot);
    }

    @Test
    void randomTakesEveryEqualFoodAboutEquallyOften() {
        List<Dish> menu = new ArrayList<>();
        for (int slot = 0; slot < 4; slot++) menu.add(dish(slot, 1 + slot, new Familiarity(1, slot, false)));
        Random random = new Random(5);
        for (Rotation rotation : Rotation.values()) {
            int[] taken = new int[4];
            EatingHabits habits = new EatingHabits(rotation, Ranking.RANDOM);
            for (int i = 0; i < 4000; i++) taken[Chooser.choose(menu, 0, habits, random).slot]++;
            for (int times : taken) assertEquals(1000, times, 150, () -> Arrays.toString(taken));
        }
    }

    // endregion

    // region Whole meals, with the formula from the config of the pack

    /** A player with hunger and the last 20 meals, plus food in any amount. */
    private static final class Eater {

        final int[] values;
        final int[] eaten;
        final Deque<Integer> history = new ArrayDeque<>();
        final boolean[] eatenBefore;
        final List<Integer> order = new ArrayList<>();
        final Random random = new Random(3);
        EatingHabits habits = EatingHabits.DEFAULT;
        int last;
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
                Dish dish = new Dish(i, points(i), values[i], familiarity);
                menu.add(i == last ? dish.afterEatingIt() : dish);
            }
            return menu;
        }

        MealState eat() {
            last = -1;
            while (hunger < Chooser.FULL) {
                List<Dish> menu = menu();
                Dish choice = Chooser.choose(menu, hunger, habits, random);
                if (choice == null) return Chooser.whyNot(menu);
                wasted += Math.max(0, hunger + choice.points - Chooser.FULL);
                hunger = Math.min(Chooser.FULL, hunger + choice.points);
                eaten[choice.slot]++;
                order.add(choice.slot);
                last = choice.slot;
                eatenBefore[choice.slot] = true;
                history.addLast(choice.slot);
                if (history.size() > 20) history.removeFirst();
            }
            return MealState.FULL;
        }
    }

    @Test
    void repeatEatsEveryFoodUntilItGivesLess() {
        // At the end only two points are missing. The three no longer fit, so the weakened two finishes
        Eater eater = new Eater(1, 3, 2);
        eater.habits = new EatingHabits(Rotation.REPEAT_EACH, Ranking.WEAKEST);
        eater.eat();
        assertEquals(Arrays.asList(0, 0, 0, 0, 0, 2, 2, 2, 2, 2, 1, 2, 2), eater.order);
    }

    @Test
    void strongestFirstRepeats() {
        Eater eater = new Eater(1, 2, 3);
        eater.habits = new EatingHabits(Rotation.REPEAT_EACH, Ranking.STRONGEST);
        eater.eat();
        assertEquals(Arrays.asList(2, 2, 2, 2, 2, 1, 1, 0), eater.order);
    }

    @Test
    void fiveBerriesAlwaysFillAndRunDownEvenly() {
        for (Ranking ranking : new Ranking[] { Ranking.STRONGEST, Ranking.WEAKEST }) {
            Eater eater = new Eater(1, 1, 1, 1, 1);
            eater.habits = new EatingHabits(Rotation.ONE_OF_EACH, ranking);
            for (int day = 1; day <= 50; day++) {
                eater.hunger = 0;
                assertEquals(MealState.FULL, eater.eat());
                for (int count : eater.eaten) assertEquals(4 * day, count);
            }
        }
    }

    /** By chance a food can come twice before another one, but none falls behind for good. */
    @Test
    void fiveBerriesInRandomOrderStayNearlyEven() {
        Eater eater = new Eater(1, 1, 1, 1, 1);
        eater.habits = new EatingHabits(Rotation.ONE_OF_EACH, Ranking.RANDOM);
        for (int day = 1; day <= 50; day++) {
            eater.hunger = 0;
            assertEquals(MealState.FULL, eater.eat());
            for (int count : eater.eaten) assertEquals(4 * day, count, 8, () -> Arrays.toString(eater.eaten));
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
            eater.habits = EatingHabits.fromNumber(round % 6);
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
