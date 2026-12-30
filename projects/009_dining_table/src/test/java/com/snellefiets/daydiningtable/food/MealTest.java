package com.snellefiets.daydiningtable.food;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;

import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.snellefiets.daydiningtable.GameStandIn;

/** Whole meals, without player and world. */
class MealTest {

    private static final int LONG_ENOUGH = 40 * FakeDiner.BITE_TICKS;

    private final InventoryBasic table = new InventoryBasic("table", false, 27);
    private final FakeDiner diner = new FakeDiner();
    private EatingHabits habits = EatingHabits.DEFAULT;
    private final Meal meal = new Meal(table, diner, () -> habits);

    @BeforeAll
    static void startGame() {
        GameStandIn.start();
    }

    @Test
    void eatsUntilFull() {
        put(0, new ItemStack(Items.apple, 30));
        meal.start();
        pass(LONG_ENOUGH);
        assertEquals(MealState.FULL, meal.state());
        assertEquals(10, amount(0));
        assertEquals(
            20,
            meal.eaten()
                .get(0).stackSize);
        assertNull(meal.bite());
    }

    @Test
    void doesNotStartWhenFull() {
        diner.hunger = Chooser.FULL;
        put(0, new ItemStack(Items.apple, 3));
        meal.start();
        assertEquals(MealState.FULL, meal.state());
        assertEquals(3, amount(0));
    }

    @Test
    void emptyTableSaysSo() {
        meal.start();
        assertEquals(MealState.EMPTY, meal.state());
    }

    @Test
    void stopsWhenTheRestWouldBeWasted() {
        diner.hunger = 18;
        diner.points.put(Items.bread, 6);
        put(0, new ItemStack(Items.bread, 3));
        meal.start();
        assertEquals(MealState.TOO_BIG, meal.state());
        assertEquals(3, amount(0));
    }

    @Test
    void theBiteStaysInTheTableUntilItIsSwallowed() {
        put(0, new ItemStack(Items.apple, 3));
        meal.start();
        pass(FakeDiner.BITE_TICKS - 1);
        assertEquals(3, amount(0));
        pass(1);
        assertEquals(2, amount(0));
        assertEquals(1, diner.hunger);
    }

    @Test
    void stopInTheMiddleOfABiteCostsNothing() {
        put(0, new ItemStack(Items.apple, 3));
        meal.start();
        pass(20);
        meal.stop();
        pass(LONG_ENOUGH);
        assertEquals(MealState.IDLE, meal.state());
        assertEquals(3, amount(0));
        assertEquals(0, diner.hunger);
    }

    @Test
    void foodTakenAwayInTheMiddleOfABiteDoesNotCount() {
        put(0, new ItemStack(Items.apple));
        put(1, new ItemStack(Items.bread));
        meal.start();
        pass(20);
        put(0, null);
        pass(1);
        assertEquals(
            Items.bread,
            meal.bite()
                .getItem());
        pass(LONG_ENOUGH);
        assertEquals(Collections.singletonList(Items.bread), diner.swallowed);
    }

    @Test
    void severalCallsPerTickCountOnce() {
        put(0, new ItemStack(Items.apple, 3));
        meal.start();
        for (int tick = 0; tick < FakeDiner.BITE_TICKS; tick++) {
            diner.now++;
            meal.tick();
            meal.tick();
        }
        assertEquals(1, diner.hunger);
        assertEquals(6, diner.chewingSounds);
    }

    @Test
    void forbiddenFoodEndsTheMeal() {
        diner.forbidden = Items.apple;
        put(0, new ItemStack(Items.apple, 3));
        meal.start();
        assertEquals(MealState.NOTHING_HELPS, meal.state());
        assertEquals(3, amount(0));
    }

    // region Leftovers

    @Test
    void theBowlGoesToTheDiner() {
        diner.leftovers.put(Items.mushroom_stew, new ItemStack(Items.bowl));
        put(0, new ItemStack(Items.mushroom_stew));
        meal.start();
        pass(LONG_ENOUGH);
        assertNull(table.getStackInSlot(0));
        assertEquals(1, diner.taken.size());
        assertEquals(
            Items.bowl,
            diner.taken.get(0)
                .getItem());
    }

    @Test
    void foodForSeveralBitesGoesBackIntoItsSlot() {
        diner.leftovers.put(Items.golden_carrot, new ItemStack(Items.golden_carrot, 1, 1));
        put(4, new ItemStack(Items.golden_carrot));
        meal.start();
        pass(FakeDiner.BITE_TICKS);
        assertEquals(
            1,
            table.getStackInSlot(4)
                .getItemDamage());
        assertTrue(diner.taken.isEmpty());
    }

    @Test
    void whatIsNotUsedUpGoesBackOntoItsStack() {
        diner.leftovers.put(Items.apple, new ItemStack(Items.apple));
        put(0, new ItemStack(Items.apple, 5));
        meal.start();
        pass(LONG_ENOUGH);
        assertEquals(MealState.FULL, meal.state());
        assertEquals(5, amount(0));
    }

    // endregion

    // region Food without effect

    @Test
    void foodWithoutEffectCostsOnePieceNoMatterHowManySlotsHoldIt() {
        diner.withoutEffect.add(Items.apple);
        for (int slot = 0; slot < 3; slot++) put(slot, new ItemStack(Items.apple, 5));
        meal.start();
        pass(LONG_ENOUGH);
        assertEquals(MealState.NOTHING_HELPS, meal.state());
        assertEquals(14, amount(0) + amount(1) + amount(2));
        assertTrue(SameFood.isAnyOf(new ItemStack(Items.apple), meal.ineffective()));
    }

    @Test
    void otherFoodInTheSameSlotIsEaten() {
        diner.withoutEffect.add(Items.apple);
        put(0, new ItemStack(Items.apple, 2));
        put(1, new ItemStack(Items.cookie, 1));
        meal.start();
        pass(FakeDiner.BITE_TICKS);
        put(0, new ItemStack(Items.bread, 1));
        pass(LONG_ENOUGH);
        assertEquals(Arrays.<Item>asList(Items.apple, Items.cookie, Items.bread), diner.swallowed);
    }

    @Test
    void wornFoodWithoutEffectIsSkippedToo() {
        diner.withoutEffect.add(Items.golden_carrot);
        diner.leftovers.put(Items.golden_carrot, new ItemStack(Items.golden_carrot, 1, 1));
        put(0, new ItemStack(Items.golden_carrot));
        meal.start();
        pass(LONG_ENOUGH);
        assertEquals(1, diner.swallowed.size());
        assertEquals(MealState.NOTHING_HELPS, meal.state());
    }

    @Test
    void foodWithOtherSavedDataIsOtherFood() {
        diner.withoutEffect.add(Items.apple);
        ItemStack special = new ItemStack(Items.apple);
        special.setTagCompound(new NBTTagCompound());
        special.getTagCompound()
            .setInteger("Sweetness", 3);
        put(0, new ItemStack(Items.apple));
        put(1, special);
        meal.start();
        pass(LONG_ENOUGH);
        assertEquals(2, diner.swallowed.size());
    }

    @Test
    void theNextRoundTriesItAgain() {
        diner.withoutEffect.add(Items.apple);
        put(0, new ItemStack(Items.apple, 5));
        meal.start();
        pass(LONG_ENOUGH);
        diner.withoutEffect.clear();
        meal.start();
        assertEquals(MealState.EATING, meal.state());
        assertTrue(
            meal.ineffective()
                .isEmpty());
        assertTrue(
            meal.eaten()
                .isEmpty());
    }

    // endregion

    @Test
    void newsOnlyWhenSomethingChanges() {
        assertFalse(meal.hasNews());
        put(0, new ItemStack(Items.apple, 3));
        meal.start();
        assertTrue(meal.hasNews());
        meal.newsSent();
        pass(FakeDiner.BITE_TICKS - 1);
        assertFalse(meal.hasNews());
        pass(1);
        assertTrue(meal.hasNews());
    }

    @Test
    void repeatsEveryFoodUntilItGivesLess() {
        habits = new EatingHabits(Rotation.REPEAT_EACH, Ranking.STRONGEST);
        diner.bitesUntilTired = 3;
        diner.points.put(Items.carrot, 2);
        diner.points.put(Items.bread, 3);
        put(0, new ItemStack(Items.carrot, 10));
        // In two slots: it is the food that counts, not the slot
        put(1, new ItemStack(Items.bread, 2));
        put(2, new ItemStack(Items.bread, 8));
        meal.start();
        pass(6 * FakeDiner.BITE_TICKS);
        assertEquals(
            Arrays.asList(Items.bread, Items.bread, Items.bread, Items.carrot, Items.carrot, Items.carrot),
            diner.swallowed);
    }

    @Test
    void newHabitsCountFromTheNextBite() {
        diner.points.put(Items.bread, 5);
        put(0, new ItemStack(Items.apple, 10));
        put(1, new ItemStack(Items.bread, 10));
        meal.start();
        pass(10);
        habits = new EatingHabits(Rotation.ONE_OF_EACH, Ranking.WEAKEST);
        pass(2 * FakeDiner.BITE_TICKS);
        assertEquals(Arrays.asList(Items.bread, Items.apple), diner.swallowed);
    }

    private void put(int slot, ItemStack stack) {
        table.setInventorySlotContents(slot, stack);
    }

    private int amount(int slot) {
        return table.getStackInSlot(slot).stackSize;
    }

    private void pass(int ticks) {
        for (int tick = 0; tick < ticks; tick++) {
            diner.now++;
            meal.tick();
        }
    }
}
