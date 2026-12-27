package com.snellefiets.daydiningtable.food;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import squeek.spiceoflife.foodtracker.FoodEaten;
import squeek.spiceoflife.foodtracker.FoodHistory;
import squeek.spiceoflife.helpers.FoodHelper;

/** The history from Spice of Life. Only loaded if the mod is there. */
final class SpiceHistory extends History {

    private final FoodHistory history;
    /** The last meals, the oldest first. */
    private final List<FoodEaten> meals;

    SpiceHistory(EntityPlayer player) {
        history = FoodHistory.get(player);
        meals = new ArrayList<>(history.getRecentHistory());
    }

    static boolean isContainer(ItemStack stack) {
        return FoodHelper.isFoodContainer(stack);
    }

    @Override
    Familiarity familiarity(ItemStack food) {
        int count = 0;
        int lastPosition = Familiarity.NOT_RECENTLY;
        for (int position = 0; position < meals.size(); position++) {
            if (!food.isItemEqual(meals.get(position).itemStack)) continue;
            count++;
            lastPosition = position;
        }
        return new Familiarity(count, lastPosition, !history.hasEverEaten(food));
    }
}
