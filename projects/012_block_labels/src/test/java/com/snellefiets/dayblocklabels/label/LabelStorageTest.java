package com.snellefiets.dayblocklabels.label;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.snellefiets.dayblocklabels.GameStandIn;

/** What a label leaves in the save. The names stand here as text on purpose: whoever changes one loses old labels. */
class LabelStorageTest {

    private static final int TOP = 1;
    private static final int SOUTH = 3;
    private static final int UNKNOWN_ITEM = 31_999;

    @BeforeAll
    static void startItems() {
        GameStandIn.start();
    }

    @Test
    void everyValueComesBack() {
        Label before = new Label(TOP, 5, 2);
        before.setSize(2);
        before.setRotation(3);
        before.setWood(4);
        before.inscription()
            .setName("Coal");

        Label after = LabelStorage.read(LabelStorage.write(before));
        assertEquals(TOP, after.side);
        assertEquals(5, after.position());
        assertEquals(2, after.facing);
        assertEquals(2, after.size());
        assertEquals(3, after.rotation());
        assertEquals(4, after.wood());
        assertEquals(
            "Coal",
            after.inscription()
                .name());
        assertTrue(
            after.items()
                .isEmpty());
    }

    @Test
    void itemsComeBackInOrderWithTheirExtraData() {
        ItemStack named = new ItemStack(Items.coal, 1, 1);
        named.setStackDisplayName("Charcoal");
        Label before = new Label(SOUTH, 7, 0);
        before.setItem(0, named);
        before.setItem(1, new ItemStack(Items.apple));

        Label after = LabelStorage.read(LabelStorage.write(before));
        assertEquals(
            2,
            after.items()
                .size());
        assertTrue(ItemStack.areItemStacksEqual(named, after.item(0)));
        assertEquals(
            Items.apple,
            after.item(1)
                .getItem());
    }

    @Test
    void storedNamesStayTheSame() {
        Label label = new Label(TOP, 5, 2);
        label.setSize(2);
        label.setRotation(1);
        label.setWood(4);
        label.setItem(0, new ItemStack(Items.apple));

        NBTTagCompound nbt = LabelStorage.write(label);
        assertEquals(1, nbt.getByte("Seite"));
        assertEquals(5, nbt.getByte("Position"));
        assertEquals(2, nbt.getByte("Blick"));
        assertEquals(2, nbt.getByte("Groesse"));
        assertEquals(1, nbt.getByte("Drehung"));
        assertEquals(4, nbt.getByte("Holz"));
        assertEquals(
            1,
            nbt.getTagList("Items", nbt.getId())
                .tagCount());
        assertEquals(
            7,
            nbt.func_150296_c()
                .size());
    }

    /** Version 0.1.0 only knew these. */
    @Test
    void oldestLabelsAreMediumUnrotatedAndOak() {
        Label label = LabelStorage.read(entry(SOUTH, 7));
        assertEquals(LabelLayout.MEDIUM, label.size());
        assertEquals(0, label.rotation());
        assertEquals(0, label.wood());
        assertTrue(
            label.inscription()
                .isEmpty());
    }

    @Test
    void entryWithAnImpossiblePlaceIsLeftOut() {
        assertNull(LabelStorage.read(entry(-1, 0)));
        assertNull(LabelStorage.read(entry(6, 0)));
        assertNull(LabelStorage.read(entry(SOUTH, -1)));
        assertNull(LabelStorage.read(entry(SOUTH, 9)));
        assertNotNull(LabelStorage.read(entry(5, 8)));
    }

    @Test
    void impossibleLooksAreLimited() {
        NBTTagCompound tooHigh = entry(TOP, 0);
        for (String name : new String[] { "Blick", "Groesse", "Drehung", "Holz" }) tooHigh.setByte(name, (byte) 99);
        Label label = LabelStorage.read(tooHigh);
        assertEquals(3, label.facing);
        assertEquals(2, label.size());
        assertEquals(3, label.rotation());
        assertEquals(5, label.wood());

        NBTTagCompound negative = entry(TOP, 0);
        for (String name : new String[] { "Groesse", "Holz" }) negative.setByte(name, (byte) -1);
        assertEquals(
            0,
            LabelStorage.read(negative)
                .size());
        assertEquals(
            0,
            LabelStorage.read(negative)
                .wood());
    }

    @Test
    void itemThatNoLongerExistsLeavesNoGap() {
        NBTTagCompound gone = saved(new ItemStack(Items.apple));
        gone.setShort("id", (short) UNKNOWN_ITEM);
        Label label = LabelStorage.read(withItems(gone, saved(new ItemStack(Items.coal))));
        assertEquals(
            1,
            label.items()
                .size());
        assertEquals(
            Items.coal,
            label.item(0)
                .getItem());
    }

    @Test
    void moreItemsThanFitAreLeftOut() {
        NBTTagCompound apple = saved(new ItemStack(Items.apple));
        Label label = LabelStorage.read(withItems(apple, apple, apple, apple));
        assertEquals(
            3,
            label.items()
                .size());
    }

    private static NBTTagCompound entry(int side, int position) {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setByte("Seite", (byte) side);
        nbt.setByte("Position", (byte) position);
        return nbt;
    }

    private static NBTTagCompound withItems(NBTTagCompound... items) {
        NBTTagList list = new NBTTagList();
        for (NBTTagCompound item : items) list.appendTag(item.copy());
        NBTTagCompound nbt = entry(SOUTH, 7);
        nbt.setTag("Items", list);
        return nbt;
    }

    private static NBTTagCompound saved(ItemStack stack) {
        return stack.writeToNBT(new NBTTagCompound());
    }
}
