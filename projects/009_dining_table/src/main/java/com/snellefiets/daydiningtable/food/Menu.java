package com.snellefiets.daydiningtable.food;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import squeek.applecore.api.AppleCoreAPI;
import squeek.applecore.api.food.FoodValues;

/**
 * What is food, and what does it give this player right now? AppleCore knows both, on the server and on the player's
 * side.
 */
public final class Menu {

    /** Only heals. It does not fill you up, even if AppleCore names a point. */
    private static final String TERRA_WART = "IC2:itemTerraWart";

    private Menu() {}

    public static boolean isFood(@Nullable ItemStack stack) {
        if (stack == null || stack.getItem() == null) return false;
        return ForeignFood.ask(stack, false, () -> isEatenFromHand(stack));
    }

    /** Cake is eaten as a block, it does not count. */
    private static boolean isEatenFromHand(ItemStack stack) {
        EnumAction action = stack.getItemUseAction();
        return (action == EnumAction.eat || action == EnumAction.drink) && AppleCoreAPI.accessor.isFood(stack)
            && !History.isContainer(stack)
            && !TERRA_WART.equals(Item.itemRegistry.getNameForObject(stack.getItem()));
    }

    /** Half drumsticks it gives this player now. Spice of Life has already included the variety. */
    public static int points(ItemStack stack, EntityPlayer player) {
        FoodValues values = ForeignFood
            .ask(stack, null, () -> AppleCoreAPI.accessor.getFoodValuesForPlayer(stack, player));
        return values == null ? 0 : values.hunger;
    }

    /** The same without Spice of Life, so what it gives as long as the player is not tired of it. */
    private static int fullPoints(ItemStack stack) {
        FoodValues values = ForeignFood.ask(stack, null, () -> AppleCoreAPI.accessor.getFoodValues(stack));
        return values == null ? 0 : values.hunger;
    }

    static List<Dish> of(IInventory table, EntityPlayer player) {
        History history = History.of(player);
        List<Dish> menu = new ArrayList<>();
        for (int slot = 0; slot < table.getSizeInventory(); slot++) {
            ItemStack stack = table.getStackInSlot(slot);
            if (!isFood(stack)) continue;
            menu.add(new Dish(slot, points(stack, player), fullPoints(stack), history.familiarity(stack)));
        }
        return menu;
    }
}
