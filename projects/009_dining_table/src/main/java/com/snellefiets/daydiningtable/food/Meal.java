package com.snellefiets.daydiningtable.food;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

/**
 * Someone eats at the table, bite by bite, until nothing more fits. Runs on the server only, and only while the window
 * is open.
 */
public final class Meal {

    /** The chewing is heard like from the hand: only in the last 25 ticks, and every fourth of those. */
    private static final int CHEW_FROM = 25;
    private static final int CHEW_INTERVAL = 4;

    private final IInventory table;
    private final Diner diner;
    private final Supplier<EatingHabits> habits;
    private final Random random = new Random();

    private MealState state = MealState.IDLE;
    /** One entry per kind, the stack size says how many there were. */
    private final List<ItemStack> eaten = new ArrayList<>();
    /** Food that did not fill anyone up in this round, although AppleCore gives it points. */
    private final List<ItemStack> ineffective = new ArrayList<>();

    /** What is being eaten right now. Until it is swallowed, it is still in the table. */
    @Nullable
    private ItemStack bite;
    private int slot;
    private int duration;
    private long startTime;

    private long lastTick;
    private boolean hasNews;

    /** Asks for the habits before every bite, so they may change during the meal. */
    public Meal(IInventory table, Diner diner, Supplier<EatingHabits> habits) {
        this.table = table;
        this.diner = diner;
        this.habits = habits;
    }

    public MealState state() {
        return state;
    }

    @Nullable
    public ItemStack bite() {
        return bite;
    }

    /** In ticks, for the current bite. */
    public int duration() {
        return duration;
    }

    public List<ItemStack> eaten() {
        return Collections.unmodifiableList(eaten);
    }

    public List<ItemStack> ineffective() {
        return Collections.unmodifiableList(ineffective);
    }

    /** Does the window show something outdated? */
    public boolean hasNews() {
        return hasNews;
    }

    public void newsSent() {
        hasNews = false;
    }

    public void start() {
        if (state == MealState.EATING) return;
        eaten.clear();
        ineffective.clear();
        next();
    }

    /** The bite that was started stays in the table. */
    public void stop() {
        if (state == MealState.EATING) end(MealState.IDLE);
    }

    /** May be called several times per tick, it only calculates once. */
    public void tick() {
        long now = diner.time();
        if (state != MealState.EATING || now == lastTick) return;
        lastTick = now;
        chew(duration - (int) (now - startTime));
    }

    private void chew(int ticksLeft) {
        if (!SameFood.isSame(table.getStackInSlot(slot), bite)) {
            next();
        } else if (ticksLeft <= 0) {
            swallow();
            next();
        } else if (ticksLeft <= CHEW_FROM && ticksLeft % CHEW_INTERVAL == 0) {
            diner.playChewingSound(bite);
        }
    }

    private void next() {
        if (!diner.isHungry()) {
            end(MealState.FULL);
            return;
        }
        List<Dish> menu = menu();
        Dish choice = Chooser.choose(menu, diner.hunger(), habits.get(), random);
        if (choice == null) {
            end(Chooser.whyNot(menu));
        } else {
            startBite(choice.slot);
        }
    }

    private List<Dish> menu() {
        List<Dish> menu = diner.menu(table);
        menu.replaceAll(this::inThisMeal);
        return menu;
    }

    private Dish inThisMeal(Dish dish) {
        ItemStack food = table.getStackInSlot(dish.slot);
        if (SameFood.isAnyOf(food, ineffective)) return dish.withoutEffect();
        return SameFood.isSame(food, bite) ? dish.afterEatingIt() : dish;
    }

    private void startBite(int chosenSlot) {
        ItemStack chosen = table.getStackInSlot(chosenSlot)
            .copy();
        chosen.stackSize = 1;
        int ticks = diner.startBite(chosen);
        if (ticks <= 0) {
            end(MealState.NOTHING_HELPS);
            return;
        }
        state = MealState.EATING;
        bite = chosen;
        slot = chosenSlot;
        duration = ticks;
        startTime = diner.time();
        lastTick = startTime;
        hasNews = true;
    }

    private void end(MealState reason) {
        state = reason;
        bite = null;
        duration = 0;
        hasNews = true;
    }

    private void swallow() {
        int hungerBefore = diner.hunger();
        ItemStack leftover = diner.swallow(table.decrStackSize(slot, 1));
        remember();
        if (leftover != null && leftover.stackSize > 0) putAway(leftover);
        if (diner.hunger() <= hungerBefore) skipFromNowOn();
    }

    private void remember() {
        for (ItemStack kind : eaten) {
            if (!kind.isItemEqual(bite)) continue;
            kind.stackSize++;
            return;
        }
        eaten.add(bite.copy());
    }

    /** Food for several bites comes back worn, so it no longer looks like the bite. */
    private void skipFromNowOn() {
        ineffective.add(bite);
        ItemStack there = table.getStackInSlot(slot);
        if (there != null && !SameFood.isSame(there, bite)) ineffective.add(there.copy());
    }

    /**
     * What lasts for several bites goes back into its slot, and so does what does not get less in creative mode. An
     * empty bowl goes to whoever ate.
     */
    private void putAway(ItemStack leftover) {
        ItemStack there = table.getStackInSlot(slot);
        if (fitsOnto(there, leftover)) {
            there.stackSize += leftover.stackSize;
            table.markDirty();
        } else if (there == null && leftover.getItem() == bite.getItem()) {
            table.setInventorySlotContents(slot, leftover);
        } else {
            diner.takeLeftover(leftover);
        }
    }

    private static boolean fitsOnto(@Nullable ItemStack there, ItemStack leftover) {
        return SameFood.isSame(there, leftover) && there.stackSize + leftover.stackSize <= there.getMaxStackSize();
    }
}
