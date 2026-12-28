package com.snellefiets.dayoutfitchest.outfit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.body.StoredItem;

import cpw.mods.fml.common.registry.FMLControlledNamespacedRegistry;

/** What a saved world remembers. The names in here must never change, chests in old worlds have them. */
class OutfitSaveTest {

    private static final int ITEM_ID = 4000;
    private static final Item PENDANT = new Item();

    /** Only what is registered can be saved. The usual way needs the running game. */
    @BeforeAll
    static void registerItem() throws ReflectiveOperationException {
        Method add = FMLControlledNamespacedRegistry.class
            .getDeclaredMethod("addObjectRaw", int.class, String.class, Object.class);
        add.setAccessible(true);
        add.invoke(Item.itemRegistry, ITEM_ID, "test:pendant", PENDANT);
    }

    private static ItemStack pendant(int count, int damage, String owner) {
        ItemStack stack = new ItemStack(PENDANT, count, damage);
        stack.setTagCompound(new NBTTagCompound());
        stack.getTagCompound()
            .setString("Owner", owner);
        return stack;
    }

    private static void assertItem(StoredItem item, String place, int slot, int count, int damage, String owner) {
        assertEquals(place, item.place);
        assertEquals(slot, item.slot);
        assertSame(PENDANT, item.stack.getItem());
        assertEquals(count, item.stack.stackSize);
        assertEquals(damage, item.stack.getItemDamage());
        assertEquals(
            owner,
            item.stack.getTagCompound()
                .getString("Owner"));
    }

    @Test
    void everyFieldSurvivesSaving() {
        Outfit saved = new Outfit();
        saved.add(new StoredItem("baubles", 7, pendant(3, 12, "first")));
        saved.add(new StoredItem("main", 0, pendant(64, 0, "second")));
        NBTTagCompound nbt = new NBTTagCompound();
        saved.write(nbt);
        Outfit loaded = new Outfit();
        loaded.add(new StoredItem("armor", 1, pendant(1, 1, "leftover")));
        loaded.read(nbt);
        assertEquals(
            2,
            loaded.items()
                .size());
        assertItem(
            loaded.items()
                .get(0),
            "baubles",
            7,
            3,
            12,
            "first");
        assertItem(
            loaded.items()
                .get(1),
            "main",
            0,
            64,
            0,
            "second");
    }

    /** Written by hand, exactly as version 0.1.1 did it. */
    @Test
    void chestOfAnOldWorldLoads() {
        NBTTagCompound entry = new NBTTagCompound();
        entry.setString("Place", "cosmeticarmor");
        entry.setInteger("Slot", 2);
        entry.setTag("Stack", pendant(5, 9, "old").writeToNBT(new NBTTagCompound()));
        NBTTagList list = new NBTTagList();
        list.appendTag(entry);
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setTag("Items", list);
        Outfit loaded = new Outfit();
        loaded.read(nbt);
        assertEquals(
            1,
            loaded.items()
                .size());
        assertItem(
            loaded.items()
                .get(0),
            "cosmeticarmor",
            2,
            5,
            9,
            "old");
    }

    @Test
    void chestWithoutContentsLoadsEmpty() {
        Outfit loaded = new Outfit();
        loaded.read(new NBTTagCompound());
        assertTrue(
            loaded.items()
                .isEmpty());
    }

    @Test
    void itemOfARemovedModIsLeftOut() {
        NBTTagCompound entry = new NBTTagCompound();
        entry.setTag("Stack", new NBTTagCompound());
        NBTTagList list = new NBTTagList();
        list.appendTag(entry);
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setTag("Items", list);
        Outfit loaded = new Outfit();
        loaded.read(nbt);
        assertTrue(
            loaded.items()
                .isEmpty());
    }
}
