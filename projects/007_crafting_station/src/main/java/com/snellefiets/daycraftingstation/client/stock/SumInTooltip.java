package com.snellefiets.daycraftingstation.client.stock;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import org.lwjgl.input.Mouse;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * The sum in windows that draw the text of an item themselves, such as those of machines and the quest book. Everything
 * else goes through NEI if it is there.
 */
public final class SumInTooltip {

    private static final int SLOT_SIZE = 16;

    /** Mods also ask for this text to search in it, some of them in other threads. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onTooltip(ItemTooltipEvent event) {
        Minecraft game = Minecraft.getMinecraft();
        GuiScreen screen = game.currentScreen;
        if (screen == null || game.thePlayer == null || !game.func_152345_ab()) return;
        ItemStack item = event.itemStack;
        if (item == null || item.getItem() == null) return;
        boolean inWindow = screen instanceof GuiContainer;
        if (inWindow && !isUnderMouse((GuiContainer) screen, item)) return;
        long sum = Stocks.current()
            .count(item);
        // It lies right there, but where it does not count. None would be wrong
        if (sum == 0 && inWindow) return;
        SumText.addTo(event.toolTip, sum);
    }

    /** Is it the item in the slot under the mouse, and not one that only looks the same? */
    private static boolean isUnderMouse(GuiContainer window, ItemStack item) {
        for (Slot slot : window.inventorySlots.inventorySlots) {
            if (slot.getStack() == item && isUnderMouse(window, slot)) return true;
        }
        return false;
    }

    private static boolean isUnderMouse(GuiContainer window, Slot slot) {
        Minecraft game = Minecraft.getMinecraft();
        ScaledResolution screen = new ScaledResolution(game, game.displayWidth, game.displayHeight);
        int mouseX = Mouse.getX() * screen.getScaledWidth() / game.displayWidth;
        int mouseY = screen.getScaledHeight() - 1 - Mouse.getY() * screen.getScaledHeight() / game.displayHeight;
        int x = mouseX - window.guiLeft - slot.xDisplayPosition;
        int y = mouseY - window.guiTop - slot.yDisplayPosition;
        return x >= -1 && x <= SLOT_SIZE && y >= -1 && y <= SLOT_SIZE;
    }
}
