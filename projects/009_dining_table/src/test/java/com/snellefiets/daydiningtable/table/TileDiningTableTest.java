package com.snellefiets.daydiningtable.table;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.snellefiets.daydiningtable.GameStandIn;
import com.snellefiets.daydiningtable.food.EatingHabits;
import com.snellefiets.daydiningtable.food.Ranking;
import com.snellefiets.daydiningtable.food.Rotation;

class TileDiningTableTest {

    @BeforeAll
    static void startGame() {
        GameStandIn.start();
        TileEntity.addMapping(TileDiningTable.class, "daydiningtable:dining_table");
    }

    @Test
    void everySlotSurvivesSaving() {
        TileDiningTable table = new TileDiningTable();
        for (int slot = 0; slot < TileDiningTable.SLOTS; slot++) {
            ItemStack stack = new ItemStack(Items.apple, slot + 1, slot % 2);
            stack.setTagCompound(new NBTTagCompound());
            stack.getTagCompound()
                .setInteger("Freshness", slot);
            table.setInventorySlotContents(slot, stack);
        }
        TileDiningTable loaded = loaded(saved(table));
        for (int slot = 0; slot < TileDiningTable.SLOTS; slot++) {
            assertTrue(
                ItemStack.areItemStacksEqual(table.getStackInSlot(slot), loaded.getStackInSlot(slot)),
                "Slot " + slot);
        }
    }

    @Test
    void emptySlotsStayEmpty() {
        TileDiningTable table = new TileDiningTable();
        table.setInventorySlotContents(26, new ItemStack(Items.bread));
        TileDiningTable loaded = loaded(saved(table));
        for (int slot = 0; slot < 26; slot++) assertNull(loaded.getStackInSlot(slot));
        assertTrue(ItemStack.areItemStacksEqual(new ItemStack(Items.bread), loaded.getStackInSlot(26)));
    }

    @Test
    void everyHabitSurvivesSaving() {
        for (Rotation rotation : Rotation.values()) {
            for (Ranking ranking : Ranking.values()) {
                TileDiningTable table = new TileDiningTable();
                table.setHabits(new EatingHabits(rotation, ranking));
                assertEquals(new EatingHabits(rotation, ranking), loaded(saved(table)).habits());
            }
        }
    }

    /** The names are part of every saved world, so they are written out here on purpose. */
    @Test
    void savedHabitsAreReadByName() {
        NBTTagCompound saved = saved(new TileDiningTable());
        saved.setString("Rotation", "REPEAT_EACH");
        saved.setString("Ranking", "RANDOM");
        assertEquals(new EatingHabits(Rotation.REPEAT_EACH, Ranking.RANDOM), loaded(saved).habits());
        saved.setString("Ranking", "SPICIEST");
        assertEquals(new EatingHabits(Rotation.REPEAT_EACH, Ranking.STRONGEST), loaded(saved).habits());
    }

    @Test
    void olderTablesGetTheDefault() {
        NBTTagCompound saved = saved(new TileDiningTable());
        saved.removeTag("Rotation");
        saved.removeTag("Ranking");
        assertEquals(EatingHabits.DEFAULT, loaded(saved).habits());
    }

    /** The names are part of every saved world, so they are written out here on purpose. */
    @Test
    void entriesNobodyCanUseAreSkipped() {
        NBTTagCompound saved = saved(new TileDiningTable());
        NBTTagList items = new NBTTagList();
        items.appendTag(entry(-1));
        items.appendTag(entry(TileDiningTable.SLOTS));
        items.appendTag(entry(5));
        NBTTagCompound removedMod = entry(6);
        removedMod.setShort("id", (short) 31999);
        items.appendTag(removedMod);
        saved.setTag("Items", items);

        TileDiningTable loaded = loaded(saved);
        assertTrue(ItemStack.areItemStacksEqual(new ItemStack(Items.apple), loaded.getStackInSlot(5)));
        assertNull(loaded.getStackInSlot(6));
    }

    private static NBTTagCompound entry(int slot) {
        NBTTagCompound entry = new NBTTagCompound();
        new ItemStack(Items.apple).writeToNBT(entry);
        entry.setByte("Slot", (byte) slot);
        return entry;
    }

    private static NBTTagCompound saved(TileDiningTable table) {
        NBTTagCompound nbt = new NBTTagCompound();
        table.writeToNBT(nbt);
        return nbt;
    }

    private static TileDiningTable loaded(NBTTagCompound nbt) {
        TileDiningTable table = new TileDiningTable();
        table.readFromNBT(nbt);
        return table;
    }
}
