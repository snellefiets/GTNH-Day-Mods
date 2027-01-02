package com.snellefiets.daytoolstation.client;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.common.MinecraftForge;

import com.snellefiets.daytoolstation.network.ChoiceMessage;
import com.snellefiets.daytoolstation.network.Network;
import com.snellefiets.daytoolstation.repair.Choices;
import com.snellefiets.daytoolstation.repair.RepairMode;

import codechicken.nei.guihook.GuiContainerManager;
import codechicken.nei.guihook.IContainerTooltipHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import tconstruct.tools.gui.ToolStationGui;
import tconstruct.tools.inventory.ToolStationContainer;

/**
 * Connects the three buttons with NEI. They are not among the window's own buttons, because there Tinkers expects only
 * its tabs and crashes on any other.
 */
public final class ButtonBar extends WindowHandler implements IContainerTooltipHandler {

    private static final int LEFT_MOUSE_BUTTON = 0;

    private final RepairTooltip tooltip = new RepairTooltip();

    private ButtonBar() {}

    public static void register() {
        ButtonBar bar = new ButtonBar();
        GuiContainerManager.addDrawHandler(bar);
        GuiContainerManager.addInputHandler(bar);
        GuiContainerManager.addTooltipHandler(bar);
        MinecraftForge.EVENT_BUS.register(bar);
    }

    // region Choosing

    /** The server only knows the choice once the window is open. */
    @SubscribeEvent
    public void onOpen(GuiScreenEvent.InitGuiEvent.Post event) {
        if (event.gui instanceof ToolStationGui station) report(station);
    }

    /** Both sides recalculate, so the result is there immediately. */
    private static void report(GuiContainer gui) {
        recalculate(gui);
        Network.CHANNEL.sendToServer(new ChoiceMessage(ChoiceSetting.choice()));
    }

    private static void recalculate(GuiContainer gui) {
        if (gui.inventorySlots instanceof ToolStationContainer station) Choices.recalculate(station);
    }

    /** Swallows every click on a button, the window itself does not get it. */
    @Override
    public boolean mouseClicked(GuiContainer gui, int x, int y, int mouseButton) {
        RepairMode button = ButtonLayout.buttonAt(gui, x, y);
        if (button == null) return false;
        if (mouseButton == LEFT_MOUSE_BUTTON) {
            Minecraft.getMinecraft()
                .getSoundHandler()
                .playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1));
            ChoiceSetting.choose(button);
            report(gui);
        }
        return true;
    }

    // endregion

    @Override
    public void renderObjects(GuiContainer gui, int mouseX, int mouseY) {
        if (ButtonLayout.isShown(gui)) ButtonPainter.draw(gui, mouseX, mouseY);
    }

    @Override
    public List<String> handleTooltip(GuiContainer gui, int mouseX, int mouseY, List<String> lines) {
        RepairMode button = ButtonLayout.buttonAt(gui, mouseX, mouseY);
        if (button != null) tooltip.addLines(gui, button, lines);
        return lines;
    }
}
