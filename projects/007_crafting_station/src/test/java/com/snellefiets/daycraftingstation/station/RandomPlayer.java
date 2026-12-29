package com.snellefiets.daycraftingstation.station;

import static com.snellefiets.daycraftingstation.station.Clicks.CLICK;
import static com.snellefiets.daycraftingstation.station.Clicks.DOUBLE_CLICK;
import static com.snellefiets.daycraftingstation.station.Clicks.DRAG;
import static com.snellefiets.daycraftingstation.station.Clicks.DROP;
import static com.snellefiets.daycraftingstation.station.Clicks.LEFT;
import static com.snellefiets.daycraftingstation.station.Clicks.NUMBER_KEY;
import static com.snellefiets.daycraftingstation.station.Clicks.SHIFT_CLICK;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import com.snellefiets.daycraftingstation.storage.CombinedStorage;

/** Sets up a random station and does something random at it. What it did comes back as text. */
final class RandomPlayer {

    private static final int OUTSIDE = -999;
    /** What happens often is in here several times. */
    private static final int[] MODES = { CLICK, CLICK, CLICK, CLICK, SHIFT_CLICK, SHIFT_CLICK, SHIFT_CLICK, SHIFT_CLICK,
        NUMBER_KEY, DROP, DOUBLE_CLICK };

    private RandomPlayer() {}

    private static ItemStack randomStack(Random random) {
        int amount = 1 + random.nextInt(64);
        switch (random.nextInt(12)) {
            case 0:
                return new ItemStack(Items.gold_nugget, amount);
            case 1:
                return new ItemStack(Items.gold_ingot, amount);
            case 2:
                return new ItemStack(Blocks.gold_block, amount);
            case 3:
                return new ItemStack(Blocks.wool, amount, random.nextInt(3));
            case 4:
                return new ItemStack(Items.ender_pearl, 1 + random.nextInt(16));
            case 5:
                return new ItemStack(Items.iron_pickaxe, 1, random.nextInt(4));
            case 6:
                ItemStack named = new ItemStack(Items.coal, amount);
                if (random.nextBoolean()) return named;
                named.setTagCompound(new NBTTagCompound());
                named.getTagCompound()
                    .setInteger("test", random.nextInt(2));
                return named;
            case 7:
            case 8:
                return new ItemStack(Items.water_bucket);
            case 9:
                return new ItemStack(Items.clay_ball, amount);
            default:
                return new ItemStack(Blocks.cobblestone, amount);
        }
    }

    /** Chests, barrels and picky chests around the station, all with something in them. */
    static TestBench setUp(Random random) {
        TestBench p = new TestBench();
        int[][] places = { { 1, 0, 0 }, { 1, 1, 1 }, { -1, 0, 0 }, { 0, 1, -1 }, { -1, -1, -1 }, { 0, -1, 0 } };
        for (int[] place : places) {
            int kind = random.nextInt(5);
            if (kind == 0) addBarrel(p, place, random);
            else if (kind == 1) addPickyChest(p, place, random);
            else if (kind < 4) addChest(p, place, random);
        }
        for (int i = 0; i < 36; i++) {
            if (random.nextInt(3) == 0) p.server.inventory.mainInventory[i] = randomStack(random);
        }
        return p.open(random.nextBoolean());
    }

    private static void addBarrel(TestBench p, int[] place, Random random) {
        int capacity = 64 * (1 + random.nextInt(6));
        int compartments = 1 + random.nextInt(3);
        TestBarrel barrel = p.barrel(place[0], place[1], place[2], compartments, capacity);
        for (int i = 0; i < compartments; i++) {
            ItemStack what = randomStack(random);
            // Barrels accept tools too, but only stacks of one. Here the chest tests that
            if (what.getMaxStackSize() == 64 && random.nextInt(4) > 0) {
                barrel.fill(i, what, 1 + random.nextInt(capacity));
            }
        }
    }

    private static void addChest(TestBench p, int[] place, Random random) {
        ItemStack[] contents = new ItemStack[27];
        int filled = random.nextInt(28);
        for (int i = 0; i < filled; i++) contents[random.nextInt(27)] = randomStack(random);
        p.chest(place[0], place[1], place[2], contents);
    }

    /** Like the chests for bees: it only accepts one kind of item, and the client does not know that. */
    private static void addPickyChest(TestBench p, int[] place, Random random) {
        SidedChest chest = p.container(place[0], place[1], place[2], Blocks.brewing_stand, new SidedChest(20));
        Item only = Item.getItemFromBlock(Blocks.wool);
        chest.accepted = stack -> stack.getItem() == only;
        int filled = random.nextInt(21);
        for (int i = 0; i < filled; i++) {
            chest.setInventorySlotContents(
                random.nextInt(20),
                new ItemStack(only, 1 + random.nextInt(64), random.nextInt(3)));
        }
    }

    /** A slot that the player can see. */
    private static int slot(TestBench p, Random random) {
        if (random.nextInt(5) < 3 && p.onClient.logic.slotCount > 0) {
            List<Integer> visible = new ArrayList<>();
            for (int i = TestBench.LIST; i < p.onClient.inventorySlots.size(); i++) {
                if (((StorageSlot) p.onClient.getSlot(i)).isVisible()) visible.add(i);
            }
            return visible.get(random.nextInt(visible.size()));
        }
        return random.nextInt(3) == 0 ? 1 + random.nextInt(9) : 10 + random.nextInt(36);
    }

    static String click(TestBench p, Random random) {
        int chests = p.storage == null ? 0 : p.storage.storageCount();
        if (chests > 1 && random.nextInt(10) == 0) return choose(p, random, chests);
        if (random.nextInt(8) == 0) return bucketClick(p, random);
        int kind = random.nextInt(21);
        if (kind == 0) {
            p.pressButton();
            return "button";
        }
        ItemStack result = p.onServer.getSlot(0)
            .getStack();
        if (kind == 1 && isKnownResult(result)) return takeResult(p, random);
        if (kind == 2) return drag(p, random);
        int slot = slot(p, random);
        if (kind == 3 && slot >= TestBench.LIST) return shortcut(p, random, slot);
        return slotClick(p, random, slot);
    }

    private static String choose(TestBench p, Random random, int chests) {
        boolean tab = random.nextInt(3) > 0;
        // All together and no main chest come up more often than a single chest
        int number = random.nextInt(3) == 0 ? CombinedStorage.NONE : random.nextInt(chests);
        if (tab) p.selectTab(number);
        else p.selectMainChest(number);
        return (tab ? "tab " : "main chest ") + number;
    }

    private static String takeResult(TestBench p, Random random) {
        int mode = random.nextInt(2);
        p.click(0, 0, mode);
        return "result " + mode;
    }

    private static String drag(TestBench p, Random random) {
        StringBuilder path = new StringBuilder("drag");
        int mouseButton = random.nextInt(2);
        p.click(OUTSIDE, mouseButton << 2, DRAG);
        for (int i = 2 + random.nextInt(4); i > 0; i--) {
            int slot = slot(p, random);
            path.append(' ')
                .append(slot);
            p.click(slot, 1 | mouseButton << 2, DRAG);
        }
        p.click(OUTSIDE, 2 | mouseButton << 2, DRAG);
        return path.toString();
    }

    private static String shortcut(TestBench p, Random random, int slot) {
        if (random.nextBoolean()) {
            p.throwAway(slot);
            return "throw away " + slot;
        }
        p.takeOne(slot);
        return "take " + slot;
    }

    private static String slotClick(TestBench p, Random random, int slot) {
        int mode = MODES[random.nextInt(MODES.length)];
        int mouseButton = random.nextInt(mode == NUMBER_KEY ? 9 : 2);
        if (mode == DOUBLE_CLICK) {
            mouseButton = LEFT;
            // It always starts with a click
            p.click(slot, LEFT, CLICK);
        }
        p.click(slot, mouseButton, mode);
        return "slot " + slot + ", button " + mouseButton + ", mode " + mode;
    }

    /** Mostly the bucket recipe, otherwise it would never come about. */
    private static String bucketClick(TestBench p, Random random) {
        int action = random.nextInt(12);
        if (action == 0) {
            p.clearGrid();
            return "clear";
        }
        if (action < 3) {
            ItemStack result = p.onServer.getSlot(0)
                .getStack();
            return isKnownResult(result) ? takeResult(p, random) : "no result";
        }
        int target = 1 + random.nextInt(9);
        Item wanted = target % 2 == 1 ? Items.water_bucket : Items.clay_ball;
        for (int i = TestBench.INVENTORY; i < p.onClient.inventorySlots.size(); i++) {
            ItemStack stack = p.onClient.getSlot(i)
                .getStack();
            if (stack == null || stack.getItem() != wanted) continue;
            p.click(i, LEFT, CLICK);
            p.click(target, LEFT, CLICK);
            p.click(i, LEFT, CLICK);
            return "carry " + i + " to " + target;
        }
        return "nothing to carry";
    }

    private static boolean isKnownResult(ItemStack result) {
        return ItemCounter.gold(result) > 0 || result != null && result.getItem() == Items.brick;
    }
}
