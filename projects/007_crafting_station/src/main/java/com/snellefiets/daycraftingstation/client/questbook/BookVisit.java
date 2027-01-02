package com.snellefiets.daycraftingstation.client.questbook;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraftforge.client.event.GuiOpenEvent;

import org.jetbrains.annotations.Nullable;

import betterquesting.api2.client.gui.GuiScreenCanvas;
import codechicken.nei.recipe.GuiRecipe;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * A look into the quest book from a crafting window. The server never hears of it, for it the window stays open the
 * whole time. Meanwhile the plus in NEI has to know where the player is crafting, and the book has to know the way
 * back.
 */
public final class BookVisit {

    /** Where the player is crafting, null while there is no visit. */
    @Nullable
    private GuiContainer window;
    /** The book keeps its pages. They must not lead to a window that is long gone when its key opens it next time. */
    private final Set<GuiScreenCanvas> pages = Collections.newSetFromMap(new IdentityHashMap<>());

    /** Where the player comes from, null if the book was opened in the world. */
    @Nullable
    GuiContainer window() {
        return window;
    }

    void start(GuiContainer from) {
        window = from;
        Minecraft.getMinecraft()
            .displayGuiScreen(QuestBook.currentPage());
    }

    /** Comes before the new window builds itself, but after everybody who could still replace it. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onWindowChange(GuiOpenEvent event) {
        if (window == null) return;
        if (event.gui instanceof GuiScreenCanvas page) {
            showWayBack(page);
        } else if (event.gui instanceof GuiRecipe<?>recipe) {
            // NEI only remembers a window with slots, and the book is none
            if (recipe.firstGui == null) recipe.firstGui = window;
        } else {
            end(event.gui);
        }
    }

    private void showWayBack(GuiScreenCanvas page) {
        pages.add(page);
        // NEI can show a quest too. That one already knows its way back, to the recipe
        boolean fromRecipe = Minecraft.getMinecraft().currentScreen instanceof GuiRecipe;
        if (!fromRecipe) page.setPreviousScreen(window);
    }

    private void end(@Nullable GuiScreen next) {
        GuiContainer left = window;
        window = null;
        for (GuiScreenCanvas page : pages) page.setPreviousScreen(null);
        pages.clear();
        EntityClientPlayerMP player = Minecraft.getMinecraft().thePlayer;
        // Back in the world without a detour. The server still waits for the window to close
        if (next == null && player != null && player.openContainer == left.inventorySlots) player.closeScreen();
    }
}
