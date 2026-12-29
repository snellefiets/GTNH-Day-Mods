package com.snellefiets.daycraftingstation.station;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityChest;

import org.junit.jupiter.api.Test;

/** Chests of other mods that are picky, unusual or broken. */
class ForeignChestTest {

    private static final int BEE_CHEST_SLOTS = 125;

    /** Like the chest for bees from Forestry: it stands in the config, has sides and accepts only one kind of thing. */
    private static SidedChest woolChest() {
        SidedChest chest = new SidedChest(BEE_CHEST_SLOTS);
        chest.accepted = stack -> stack.getItem() == Item.getItemFromBlock(Blocks.wool);
        return chest;
    }

    @Test
    void anEmptyListedChestShowsAllItsSlots() {
        TestBench p = new TestBench();
        p.container(1, 0, 0, Blocks.brewing_stand, woolChest());
        p.chest(-1, 0, 0);
        p.open();
        assertEquals(2, p.storage.storageCount());
        p.selectTabAndTick(p.storageAt(1, 0, 0));
        assertEquals(
            BEE_CHEST_SLOTS,
            p.list()
                .size());
    }

    @Test
    void aListedChestTakesByHandWhatItAccepts() {
        TestBench p = new TestBench();
        SidedChest chest = p.container(1, 0, 0, Blocks.brewing_stand, woolChest());
        p.open();
        p.give(9, new ItemStack(Blocks.wool, 3));
        p.clickAndTick(TestBench.INVENTORY, 0, 0);
        p.clickAndTick(p.slotAt(70), 0, 0);
        assertEquals("3 minecraft:wool@0", Stacks.text(chest.getStackInSlot(70)));
        p.give(9, new ItemStack(Items.iron_ingot, 5));
        p.clickAndTick(TestBench.INVENTORY, 0, 1);
        assertEquals("5 minecraft:iron_ingot@0", Stacks.text(p.server.inventory.getStackInSlot(9)));
    }

    @Test
    void aBrokenChestIsLeftOut() {
        TestBench p = new TestBench();
        p.container(1, 0, 0, Blocks.chest, new TileEntityChest() {

            @Override
            public ItemStack getStackInSlot(int slot) {
                throw new IllegalStateException("broken on purpose");
            }
        });
        p.chest(-1, 0, 0, new ItemStack(Items.iron_ingot));
        p.open();
        assertEquals(1, p.storage.storageCount());
        assertEquals(
            "1 minecraft:iron_ingot@0",
            p.list()
                .get(0));
    }

    @Test
    void aSideWithoutAnAnswerHasNoSlots() {
        TestBench p = new TestBench();
        SidedChest silent = p.container(1, 0, 0, Blocks.brewing_stand, new SidedChest(4));
        silent.reachable = -1;
        p.chest(-1, 0, 0);
        p.open();
        assertEquals(1, p.storage.storageCount());
    }

    /** Another mod may ask what fits where. Only a click makes the server send the window again. */
    @Test
    void askingChangesNothing() {
        TestBench p = new TestBench();
        p.container(1, 0, 0, Blocks.brewing_stand, woolChest());
        p.open();
        for (int i = 0; i < 25; i++) p.tick();
        int before = p.server.fullResends;
        assertFalse(
            p.onServer.getSlot(TestBench.LIST)
                .isItemValid(new ItemStack(Items.iron_ingot)));
        p.tick();
        assertEquals(before, p.server.fullResends);
    }
}
