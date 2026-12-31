package com.snellefiets.daycraftingstation.client.stock;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.EntityPlayer;

import org.jetbrains.annotations.Nullable;

/** What the player has right now. Counted once per tick and not in every frame, there can be 26 full chests. */
public final class Stocks {

    @Nullable
    private static Stock current;
    @Nullable
    private static EntityPlayer countedPlayer;
    @Nullable
    private static GuiContainer countedWindow;
    private static int countedTick;

    private Stocks() {}

    public static Stock current() {
        Minecraft game = Minecraft.getMinecraft();
        GuiContainer window = SourceWindow.of(game.currentScreen);
        int tick = game.thePlayer.ticksExisted;
        if (current == null || countedPlayer != game.thePlayer || countedWindow != window || countedTick != tick) {
            current = StockTaker.take(game.thePlayer, window);
            countedPlayer = game.thePlayer;
            countedWindow = window;
            countedTick = tick;
        }
        return current;
    }
}
