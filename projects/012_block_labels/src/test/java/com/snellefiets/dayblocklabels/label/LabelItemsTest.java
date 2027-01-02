package com.snellefiets.dayblocklabels.label;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.snellefiets.dayblocklabels.GameStandIn;

class LabelItemsTest {

    /** An empty compound with one list of bytes in it takes this much more than the bytes themselves. */
    private static final int OVERHEAD = 12;

    private Label label;

    @BeforeAll
    static void startItems() {
        GameStandIn.start();
    }

    @BeforeEach
    void threeItems() {
        label = new Label(3, 7, 0);
        label.setItem(0, new ItemStack(Items.coal));
        label.setItem(1, new ItemStack(Items.apple));
        label.setItem(2, new ItemStack(Items.brick));
    }

    private List<Item> shown() {
        return label.items()
            .stream()
            .map(ItemStack::getItem)
            .collect(Collectors.toList());
    }

    @Test
    void nextItemsMoveUpWhenOneIsRemoved() {
        label.setItem(0, null);
        assertEquals(Arrays.asList(Items.apple, Items.brick), shown());
    }

    @Test
    void removingFromAnEmptySlotChangesNothing() {
        label.setItem(2, null);
        label.setItem(2, null);
        assertEquals(Arrays.asList(Items.coal, Items.apple), shown());
    }

    @Test
    void itemReplacesTheOneInItsSlot() {
        label.setItem(1, new ItemStack(Items.bow));
        assertEquals(Arrays.asList(Items.coal, Items.bow, Items.brick), shown());
    }

    @Test
    void itemBehindTheLastOneLeavesNoGap() {
        Label empty = new Label(3, 7, 0);
        empty.setItem(2, new ItemStack(Items.coal));
        assertEquals(
            Items.coal,
            empty.item(0)
                .getItem());
    }

    @Test
    void slotsThatDoNotExistAreEmpty() {
        assertNull(label.item(-1));
        assertNull(label.item(3));
    }

    @Test
    void onlyOneIsShownAndTheOriginalStaysUntouched() {
        ItemStack held = new ItemStack(Items.coal, 42);
        label.setItem(0, held);
        assertEquals(1, label.item(0).stackSize);
        assertEquals(42, held.stackSize);
    }

    @Test
    void extraDataStaysUpToTheLimit() {
        assertTrue(
            ItemPicture.of(withExtraData(ItemPicture.MAX_BYTES - OVERHEAD))
                .hasTagCompound());
    }

    @Test
    void tooMuchExtraDataIsDropped() {
        ItemStack backpack = withExtraData(ItemPicture.MAX_BYTES - OVERHEAD + 1);
        assertFalse(
            ItemPicture.of(backpack)
                .hasTagCompound());
        assertTrue(backpack.hasTagCompound());
    }

    private static ItemStack withExtraData(int bytes) {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setByteArray("x", new byte[bytes]);
        ItemStack stack = new ItemStack(Items.apple);
        stack.setTagCompound(nbt);
        return stack;
    }
}
