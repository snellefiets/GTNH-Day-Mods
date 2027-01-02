package com.snellefiets.daytoolstation.client;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;

import codechicken.nei.guihook.IContainerDrawHandler;
import codechicken.nei.guihook.IContainerInputHandler;

/** Does nothing with what NEI reports about a window. Whoever extends it only writes what it needs. */
public abstract class WindowHandler implements IContainerDrawHandler, IContainerInputHandler {

    @Override
    public void onPreDraw(GuiContainer gui) {}

    @Override
    public void renderObjects(GuiContainer gui, int mouseX, int mouseY) {}

    @Override
    public void postRenderObjects(GuiContainer gui, int mouseX, int mouseY) {}

    @Override
    public void renderSlotUnderlay(GuiContainer gui, Slot slot) {}

    @Override
    public void renderSlotOverlay(GuiContainer gui, Slot slot) {}

    @Override
    public boolean keyTyped(GuiContainer gui, char character, int keyCode) {
        return false;
    }

    @Override
    public void onKeyTyped(GuiContainer gui, char character, int keyCode) {}

    @Override
    public boolean lastKeyTyped(GuiContainer gui, char character, int keyCode) {
        return false;
    }

    @Override
    public boolean mouseClicked(GuiContainer gui, int x, int y, int mouseButton) {
        return false;
    }

    @Override
    public void onMouseClicked(GuiContainer gui, int x, int y, int mouseButton) {}

    @Override
    public void onMouseUp(GuiContainer gui, int x, int y, int mouseButton) {}

    @Override
    public boolean mouseScrolled(GuiContainer gui, int x, int y, int scrolled) {
        return false;
    }

    @Override
    public void onMouseScrolled(GuiContainer gui, int x, int y, int scrolled) {}

    @Override
    public void onMouseDragged(GuiContainer gui, int x, int y, int mouseButton, long duration) {}
}
