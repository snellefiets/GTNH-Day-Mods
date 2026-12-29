package com.snellefiets.daycraftingstation.client;

import java.util.Collections;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.util.ResourceLocation;

import com.snellefiets.daycraftingstation.station.StationContainer;
import com.snellefiets.daycraftingstation.storage.CombinedStorage;
import com.snellefiets.daycraftingstation.storage.Tab;

import codechicken.lib.vec.Rectangle4i;
import codechicken.nei.api.API;
import codechicken.nei.api.INEIGuiHandler;
import codechicken.nei.guihook.GuiContainerManager;
import codechicken.nei.guihook.IContainerDrawHandler;
import codechicken.nei.guihook.IContainerInputHandler;
import codechicken.nei.guihook.IContainerTooltipHandler;
import tconstruct.tools.gui.CraftingStationGui;

/**
 * The tabs below the crafting window: first all chests together, then each one on its own. They hang at the bottom
 * because the chest area on the left has a different size for every chest, so they would move around while clicking
 * through. NEI lets anyone draw on any window and asks before Minecraft who a click belongs to.
 */
public final class TabBar
    implements IContainerDrawHandler, IContainerTooltipHandler, IContainerInputHandler, INEIGuiHandler {

    private static final int LEFT = 0;
    private static final int RIGHT = 1;

    private TabBar() {}

    public static void register() {
        TabBar bar = new TabBar();
        GuiContainerManager.addDrawHandler(bar);
        GuiContainerManager.addTooltipHandler(bar);
        GuiContainerManager.addInputHandler(bar);
        API.registerNEIGuiHandler(bar);
    }

    private static List<Tab> tabs(GuiContainer window) {
        if (!(window instanceof CraftingStationGui)) return Collections.emptyList();
        return window.inventorySlots instanceof StationContainer station ? station.tabs() : Collections.emptyList();
    }

    private static TabPlaces places(GuiContainer window) {
        return new TabPlaces(window.width, window.height, tabs(window).size());
    }

    /** Index 0 is all together, after that come the chests. */
    public static Rectangle4i place(GuiContainer window, int index) {
        return places(window).at(index);
    }

    /** NEI puts nothing there. */
    @Override
    public boolean hideItemPanelSlot(GuiContainer window, int x, int y, int width, int height) {
        return places(window).cover(new Rectangle4i(x, y, width, height));
    }

    /** After everything else, because on small screens the second row lies over the search field of NEI. */
    @Override
    public void postRenderObjects(GuiContainer window, int mouseX, int mouseY) {
        List<Tab> tabs = tabs(window);
        if (tabs.isEmpty()) return;
        StationContainer station = (StationContainer) window.inventorySlots;
        TabPlaces places = places(window);
        new TabPainter(tabs, places).draw(station.openTab(), station.mainChest(), places.indexAt(mouseX, mouseY));
    }

    @Override
    public List<String> handleTooltip(GuiContainer window, int mouseX, int mouseY, List<String> lines) {
        int index = places(window).indexAt(mouseX, mouseY);
        if (index == TabPlaces.NONE) return lines;
        List<Tab> tabs = tabs(window);
        StationContainer station = (StationContainer) window.inventorySlots;
        lines.addAll(index == 0 ? TabTooltip.forAll(tabs.size()) : TabTooltip.forChest(station, tabs.get(index - 1)));
        return lines;
    }

    /** Left opens, right selects the main chest. What hangs on the mouse stays there. */
    @Override
    public boolean mouseClicked(GuiContainer window, int x, int y, int mouseButton) {
        int index = places(window).indexAt(x, y);
        if (index == TabPlaces.NONE) return false;
        StationContainer station = (StationContainer) window.inventorySlots;
        int number = index == 0 ? CombinedStorage.NONE : tabs(window).get(index - 1).number;
        if (mouseButton == LEFT && number != station.openTab()) {
            station.selectTab(number);
            ((CraftingStationGui) window).updateChest();
            playClickSound();
        } else if (mouseButton == RIGHT && index > 0) {
            station.selectMainChest(number == station.mainChest() ? CombinedStorage.NONE : number);
            playClickSound();
        }
        return true;
    }

    private static void playClickSound() {
        Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1));
    }

    // What else NEI asks --------------------------------------------------------------------------

    @Override
    public boolean keyTyped(GuiContainer window, char character, int keyCode) {
        return false;
    }

    @Override
    public void onKeyTyped(GuiContainer window, char character, int keyCode) {}

    @Override
    public boolean lastKeyTyped(GuiContainer window, char character, int keyCode) {
        return false;
    }

    @Override
    public void onMouseClicked(GuiContainer window, int x, int y, int mouseButton) {}

    @Override
    public void onMouseUp(GuiContainer window, int x, int y, int mouseButton) {}

    @Override
    public boolean mouseScrolled(GuiContainer window, int x, int y, int amount) {
        return false;
    }

    @Override
    public void onMouseScrolled(GuiContainer window, int x, int y, int amount) {}

    @Override
    public void onMouseDragged(GuiContainer window, int x, int y, int mouseButton, long heldTime) {}

    @Override
    public void onPreDraw(GuiContainer window) {}

    @Override
    public void renderObjects(GuiContainer window, int mouseX, int mouseY) {}

    @Override
    public void renderSlotUnderlay(GuiContainer window, Slot slot) {}

    @Override
    public void renderSlotOverlay(GuiContainer window, Slot slot) {}
}
