package com.snellefiets.daycraftingstation.client.recipe;

import java.util.List;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.snellefiets.daycraftingstation.client.WindowPart;
import com.snellefiets.daycraftingstation.client.stock.SourceWindow;
import com.snellefiets.daycraftingstation.client.stock.Stock;
import com.snellefiets.daycraftingstation.client.stock.Stocks;
import com.snellefiets.daycraftingstation.client.stock.SumText;

import codechicken.nei.api.IGuiContainerOverlay;
import codechicken.nei.guihook.GuiContainerManager;
import codechicken.nei.recipe.StackInfo;

/** The sum in the text beside the mouse: for slots, recipes and the item lists of NEI. */
public final class SumInNei extends WindowPart {

    private SumInNei() {}

    public static void register() {
        SourceWindow.lookBehind(IGuiContainerOverlay.class, IGuiContainerOverlay::getFirstScreen);
        new SumInNei().registerWithNei();
    }

    @Override
    public List<String> handleItemTooltip(GuiContainer window, ItemStack item, int mouseX, int mouseY,
        List<String> lines) {
        if (item == null || item.getItem() == null || StackInfo.isFluidDisplayItem(item)) return lines;
        Stock stock = Stocks.current();
        ItemStack[] choices = PointedIngredient.choices(window, mouseX, mouseY);
        long sum = choices == null ? stock.count(item) : stock.countAny(choices);
        // It lies right there, but where it does not count. None would be wrong
        if (sum == 0 && choices == null && isInSlot(window, item)) return lines;
        SumText.addTo(lines, sum);
        return lines;
    }

    /** The slots of a recipe are none: they only show an item. */
    private static boolean isInSlot(GuiContainer window, ItemStack item) {
        if (window instanceof IGuiContainerOverlay) return false;
        Slot slot = GuiContainerManager.getSlotMouseOver(window);
        // Not the same object, because other mods ask with a copy
        return slot != null && ItemStack.areItemStacksEqual(slot.getStack(), item);
    }
}
