package com.snellefiets.daycraftingstation.client;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.util.ResourceLocation;

import codechicken.nei.api.API;
import codechicken.nei.api.INEIGuiHandler;
import codechicken.nei.guihook.GuiContainerManager;
import codechicken.nei.guihook.IContainerDrawHandler;
import codechicken.nei.guihook.IContainerInputHandler;
import codechicken.nei.guihook.IContainerTooltipHandler;

/**
 * Something extra on windows of others. NEI lets anyone draw on any window and asks before Minecraft who a click
 * belongs to. Each part only overrides what it needs, everything else does nothing here.
 */
public abstract class WindowPart
    implements IContainerDrawHandler, IContainerTooltipHandler, IContainerInputHandler, INEIGuiHandler {

    protected final void registerWithNei() {
        GuiContainerManager.addDrawHandler(this);
        GuiContainerManager.addTooltipHandler(this);
        GuiContainerManager.addInputHandler(this);
        API.registerNEIGuiHandler(this);
    }

    protected static void playClickSound() {
        Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1));
    }

    // Drawing ---------------------------------------------------------------------------------------

    @Override
    public void onPreDraw(GuiContainer window) {}

    @Override
    public void renderObjects(GuiContainer window, int mouseX, int mouseY) {}

    /** After everything else, because on small screens parts of NEI lie below. */
    @Override
    public void postRenderObjects(GuiContainer window, int mouseX, int mouseY) {}

    @Override
    public void renderSlotUnderlay(GuiContainer window, Slot slot) {}

    @Override
    public void renderSlotOverlay(GuiContainer window, Slot slot) {}

    @Override
    public List<String> handleTooltip(GuiContainer window, int mouseX, int mouseY, List<String> lines) {
        return lines;
    }

    // Mouse and keys --------------------------------------------------------------------------------

    /** Returns true if the click was for this part, then nobody else gets it. */
    @Override
    public boolean mouseClicked(GuiContainer window, int x, int y, int mouseButton) {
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
    public boolean keyTyped(GuiContainer window, char character, int keyCode) {
        return false;
    }

    @Override
    public void onKeyTyped(GuiContainer window, char character, int keyCode) {}

    @Override
    public boolean lastKeyTyped(GuiContainer window, char character, int keyCode) {
        return false;
    }
}
