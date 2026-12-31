package com.snellefiets.daycraftingstation.storage;

import java.util.Comparator;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import cpw.mods.fml.common.registry.GameRegistry;

/**
 * What kind of item it is, without its condition: every wrench is the same kind, iron dust and copper dust are two.
 * Wear, material and enchantments do not count, otherwise a used tool would not find its way back into its chest.
 */
public final class ItemKind {

    /** The items are in the list in this order: same ones next to each other, the largest stacks of them first. */
    public static final Comparator<ItemStack> ORDER = Comparator
        .<ItemStack>comparingInt(stack -> Item.getIdFromItem(stack.getItem()))
        .thenComparingInt(ItemStack::getItemDamage)
        .thenComparing(stack -> stack.hasTagCompound() ? String.valueOf(stack.getTagCompound()) : "")
        .thenComparingInt(stack -> -stack.stackSize);

    /** The next metadata of the same tool from GregTech. The one in between is the tool with an empty battery. */
    private static final int GREGTECH_META_STEP = 2;

    private final Item item;
    private final int variant;

    private ItemKind(Item item, int variant) {
        this.item = item;
        this.variant = variant;
    }

    @Nullable
    public static ItemKind of(@Nullable ItemStack stack) {
        if (stack == null || stack.getItem() == null) return null;
        return new ItemKind(stack.getItem(), variant(stack.getItem(), stack.getItemDamage()));
    }

    /**
     * Would a player count the other one as well when pointing at this item? If the item has no extra data, any will
     * do.
     */
    public static boolean isMeant(ItemStack pointedAt, ItemStack other) {
        if (!of(pointedAt).equals(of(other))) return false;
        return hasCondition(pointedAt.getItem()) || !pointedAt.hasTagCompound()
            || ItemStack.areItemStackTagsEqual(pointedAt, other);
    }

    /** Is it a tool, or anything else that wears off? */
    private static boolean hasCondition(Item item) {
        return item == GregTech.TOOL || item.isDamageable();
    }

    private static int variant(Item item, int meta) {
        // All tools from GregTech are one item
        if (item == GregTech.TOOL) return meta - meta % GREGTECH_META_STEP;
        return item.isDamageable() ? 0 : meta;
    }

    /** Can both be merged into one stack? For that the condition counts too. */
    public static boolean canStack(ItemStack one, ItemStack other) {
        return one.isStackable() && isSame(one, other);
    }

    /** Apart from the amount, there is no difference between them. */
    public static boolean isSame(ItemStack one, ItemStack other) {
        return one.isItemEqual(other) && ItemStack.areItemStackTagsEqual(one, other);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ItemKind kind && kind.item == item && kind.variant == variant;
    }

    @Override
    public int hashCode() {
        return System.identityHashCode(item) * 31 + variant;
    }

    /** A class of its own, so that the search only happens with the first item, when all are registered. */
    private static final class GregTech {

        @Nullable
        static final Item TOOL = GameRegistry.findItem("gregtech", "gt.metatool.01");
    }
}
