package com.snellefiets.daycraftingstation.station;

import static com.snellefiets.daycraftingstation.station.Clicks.CLICK;
import static com.snellefiets.daycraftingstation.station.Clicks.LEFT;
import static com.snellefiets.daycraftingstation.station.Clicks.RIGHT;
import static com.snellefiets.daycraftingstation.station.Clicks.SHIFT_CLICK;
import static com.snellefiets.daycraftingstation.station.Stacks.cobblestone;
import static com.snellefiets.daycraftingstation.station.Stacks.contents;
import static com.snellefiets.daycraftingstation.station.Stacks.inventory;
import static com.snellefiets.daycraftingstation.station.Stacks.iron;
import static com.snellefiets.daycraftingstation.station.Stacks.named;
import static com.snellefiets.daycraftingstation.station.Stacks.shownItems;
import static com.snellefiets.daycraftingstation.station.Stacks.stick;
import static com.snellefiets.daycraftingstation.station.TestBench.INVENTORY;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.tileentity.TileEntityEnderChest;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.tileentity.TileEntityHopper;

import org.junit.jupiter.api.Test;

/** Which chests the station uses, and where things from the inventory end up in them. */
class ChestTest {

    @Test
    void allTwentySixPositions() {
        Item[] items = { Items.apple, Items.arrow, Items.bone, Items.book, Items.bowl, Items.bread, Items.brick,
            Items.clay_ball, Items.coal, Items.diamond, Items.egg, Items.emerald, Items.feather, Items.flint,
            Items.glass_bottle, Items.gold_ingot, Items.gunpowder, Items.iron_ingot, Items.leather, Items.paper,
            Items.quartz, Items.redstone, Items.stick, Items.string, Items.sugar, Items.wheat };
        TestBench p = new TestBench();
        int n = 0;
        for (int x = -1; x <= 1; x++) for (int y = -1; y <= 1; y++) for (int z = -1; z <= 1; z++) {
            // Two different chests in turn, otherwise they become double chests
            if (x == 0 && y == 0 && z == 0) continue;
            Block type = (x + z & 1) == 0 ? Blocks.chest : Blocks.trapped_chest;
            p.container(x, y, z, type, new TileEntityChest())
                .setInventorySlotContents(n, new ItemStack(items[n]));
            n++;
        }
        p.open();
        assertEquals(26, p.storage.storageCount());
        assertEquals(
            26,
            p.list()
                .size());
        assertEquals(26 * 27, p.storage.getSizeInventory());
    }

    @Test
    void oneBlockGapDoesNotCount() {
        TestBench p = new TestBench();
        p.chest(1, 0, 0, iron(1));
        p.chest(2, 1, 0, cobblestone(1));
        p.chest(0, -2, 0, cobblestone(1));
        p.open();
        assertEquals(1, p.storage.storageCount());
        assertEquals("[0: 1 minecraft:iron_ingot@0]", shownItems(p));
    }

    /** Only one half touches the station, then both count. */
    @Test
    void doubleChestIsOneStorage() {
        TestBench p = new TestBench();
        p.chest(-1, 0, 1, iron(5));
        p.chest(-2, 0, 1, cobblestone(7));
        p.open();
        assertEquals("[0: 7 minecraft:cobblestone@0, 27: 5 minecraft:iron_ingot@0]", shownItems(p));
        assertEquals(1, p.storage.storageCount());
        assertEquals(54, p.storage.getSizeInventory());

        p = new TestBench();
        p.chest(1, 0, 0, iron(5));
        p.chest(1, 0, 1, cobblestone(7));
        p.open();
        assertEquals(1, p.storage.storageCount());
        assertEquals(54, p.storage.getSizeInventory());
    }

    /** With a full stack: the rest goes into the same chest, not into the other one. */
    @Test
    void ironToIron() {
        TestBench p = new TestBench();
        TileEntityChest ores = p.chest(1, 0, 0, cobblestone(3));
        TileEntityChest metal = p.chest(-1, 1, 1, cobblestone(1), null, iron(60));
        p.open();
        p.give(9, iron(10));
        p.clickAndTick(INVENTORY, LEFT, SHIFT_CLICK);
        assertEquals("[0: 3 minecraft:cobblestone@0]", contents(ores));
        assertEquals(
            "[0: 1 minecraft:cobblestone@0, 1: 6 minecraft:iron_ingot@0, 2: 64 minecraft:iron_ingot@0]",
            contents(metal));
        assertEquals("[]", inventory(p));
        // The new stack is at the end of the list
        assertEquals(
            "6 minecraft:iron_ingot@0",
            p.list()
                .get(3));
    }

    @Test
    void unknownItemsStay() {
        TestBench p = new TestBench();
        TileEntityChest chest = p.chest(1, 0, 0, cobblestone(3));
        p.chest(-1, 0, 0);
        p.open();
        p.give(9, iron(10));
        p.clickAndTick(INVENTORY, LEFT, SHIFT_CLICK);
        assertEquals("[10 minecraft:iron_ingot@0]", inventory(p));
        assertEquals("[0: 3 minecraft:cobblestone@0]", contents(chest));
        assertEquals(0, p.disagreements);
    }

    /** Full chest: what does not fit stays in the inventory. */
    @Test
    void whatDoesNotFitStays() {
        ItemStack[] full = new ItemStack[27];
        for (int i = 0; i < 27; i++) full[i] = iron(63);
        TestBench p = new TestBench();
        p.chest(1, 0, 0, full);
        p.chest(-1, 0, 0, cobblestone(1));
        p.open();
        p.give(9, iron(64));
        p.clickAndTick(INVENTORY, LEFT, SHIFT_CLICK);
        assertEquals("[37 minecraft:iron_ingot@0]", inventory(p));
        assertEquals(0, p.disagreements);
    }

    /** The last sticks go into the crafting grid and with the button back into the same chest. */
    @Test
    void lastSticksGoBack() {
        TestBench p = new TestBench();
        p.chest(1, 0, 0, cobblestone(3));
        TileEntityChest wood = p.chest(-1, 0, -1, null, null, null, null, stick(3));
        p.open();
        p.clickAndTick(p.inList(stick(1)), LEFT, CLICK);
        p.clickAndTick(1, RIGHT, CLICK);
        p.clickAndTick(5, RIGHT, CLICK);
        p.clickAndTick(9, RIGHT, CLICK);
        assertNull(p.server.inventory.getItemStack());
        assertEquals("[]", contents(wood));
        p.putBack();
        // Into the first free place of the chest, as everywhere
        assertEquals("[0: 3 minecraft:stick@0]", contents(wood));
    }

    /** A worn, named tool finds others of its kind. Blocks with metadata do not. */
    @Test
    void conditionDoesNotCount() {
        TestBench p = new TestBench();
        TileEntityChest tools = p.chest(1, 0, 0, new ItemStack(Items.iron_pickaxe), new ItemStack(Blocks.wool, 1, 3));
        p.chest(-1, 0, 0);
        p.open();
        p.give(9, named(new ItemStack(Items.iron_pickaxe, 1, 99), "old"));
        p.give(10, new ItemStack(Blocks.wool, 5, 4));
        p.clickAndTick(INVENTORY, LEFT, SHIFT_CLICK);
        p.clickAndTick(INVENTORY + 1, LEFT, SHIFT_CLICK);
        assertTrue(contents(tools).contains("2: 1 minecraft:iron_pickaxe@99"), contents(tools));
        assertEquals("[5 minecraft:wool@4]", inventory(p));
    }

    /** Even if it is not the first one. */
    @Test
    void chestRemoved() {
        TestBench p = new TestBench();
        p.chest(1, 0, 0, iron(1));
        p.chest(-1, 1, 1, cobblestone(1));
        p.open();
        assertTrue(p.storage.isUseableByPlayer(p.server));
        p.world.remove(TestBench.X - 1, TestBench.Y + 1, TestBench.Z + 1);
        assertFalse(p.storage.isUseableByPlayer(p.server));
    }

    @Test
    void noMachines() {
        TestBench p = new TestBench();
        p.container(1, 0, 0, Blocks.furnace, new TileEntityFurnace())
            .setInventorySlotContents(0, iron(1));
        p.container(-1, 0, 0, Blocks.hopper, new TileEntityHopper())
            .setInventorySlotContents(0, iron(1));
        p.container(0, 1, 0, Blocks.dispenser, new TileEntityDispenser())
            .setInventorySlotContents(0, iron(1));
        p.world.place(TestBench.X, TestBench.Y, TestBench.Z + 1, Blocks.ender_chest, new TileEntityEnderChest());
        p.open();
        assertNull(p.storage);
        assertEquals(46, p.onServer.inventorySlots.size());
        assertEquals(46, p.onClient.inventorySlots.size());
    }

    /** Two chests with the same backing store, once empty and once not. */
    @Test
    void sharedBackingStore() {
        for (int amount = 0; amount <= 5; amount += 5) {
            TestBench p = new TestBench();
            InventoryBasic backing = new InventoryBasic("", false, 27);
            if (amount > 0) backing.setInventorySlotContents(3, iron(amount));
            p.container(1, 0, 0, Blocks.chest, new RemoteChest(backing));
            p.container(-1, 0, 0, Blocks.chest, new RemoteChest(backing));
            p.container(0, 1, 0, Blocks.chest, new RemoteChest(new InventoryBasic("", false, 27)));
            p.open();
            assertEquals(2, p.storage.storageCount());
        }
    }

    /** Shows the contents of something else, like an Ender Chest. */
    private static final class RemoteChest extends TileEntityChest {

        private final InventoryBasic backing;

        RemoteChest(InventoryBasic backing) {
            this.backing = backing;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return backing.getStackInSlot(slot);
        }
    }

    /** Same items together, largest stacks first, no gaps. */
    @Test
    void order() {
        TestBench p = new TestBench();
        p.chest(1, 0, 0, null, stick(3), null, cobblestone(5));
        p.chest(-1, 0, 0, cobblestone(64), null, null, stick(20), new ItemStack(Blocks.wool, 1, 2));
        p.chest(0, 1, 1, new ItemStack(Blocks.wool, 9, 1));
        p.open();
        assertEquals(
            "[64 minecraft:cobblestone@0, 5 minecraft:cobblestone@0, 9 minecraft:wool@1, 1 minecraft:wool@2,"
                + " 20 minecraft:stick@0, 3 minecraft:stick@0]",
            p.list()
                .toString());
        // If a slot becomes empty, nothing moves up
        p.clickAndTick(p.inList(cobblestone(1)), LEFT, SHIFT_CLICK);
        assertEquals(
            "[nothing, 5 minecraft:cobblestone@0]",
            p.list()
                .subList(0, 2)
                .toString());
    }

    /** The result of a recipe goes onto started stacks, otherwise into the inventory. */
    @Test
    void result() {
        TestBench p = new TestBench();
        TileEntityChest chest = p
            .chest(1, 0, 0, new ItemStack(Items.gold_nugget, 50), new ItemStack(Items.gold_ingot, 4));
        p.open();
        p.clickAndTick(p.inList(new ItemStack(Items.gold_ingot)), LEFT, CLICK);
        p.clickAndTick(5, LEFT, CLICK);
        p.clickAndTick(0, LEFT, SHIFT_CLICK);
        assertEquals("[0: 64 minecraft:gold_nugget@0]", contents(chest));
        assertEquals("[22 minecraft:gold_nugget@0]", inventory(p));
    }
}
