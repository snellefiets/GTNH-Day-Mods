package com.snellefiets.daytoolstation.client;

import net.minecraft.client.gui.inventory.GuiContainer;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daytoolstation.repair.RepairMode;

import tconstruct.tools.gui.ToolStationGui;

/** Where the three buttons are: below the output slot of Tool Station and Tool Forge. */
final class ButtonLayout {

    static final int BUTTON_SIZE = 18;

    /** From the left edge of the window: first the tabs, then the light area with the slots. */
    private static final int LEFT = 110 + 112;
    private static final int TOP = 62;
    /** From one left edge to the next. */
    private static final int BUTTON_DISTANCE = 20;
    /** The number of the "Repair" tab. */
    private static final int REPAIR_TAB = 0;

    private ButtonLayout() {}

    static boolean isShown(GuiContainer gui) {
        return gui instanceof ToolStationGui station && station.selectedButton == REPAIR_TAB;
    }

    static int left(GuiContainer gui, RepairMode button) {
        return gui.guiLeft + LEFT + button.ordinal() * BUTTON_DISTANCE;
    }

    static int top(GuiContainer gui) {
        return gui.guiTop + TOP;
    }

    /** null = there is none here. */
    @Nullable
    static RepairMode buttonAt(GuiContainer gui, int x, int y) {
        int top = top(gui);
        if (!isShown(gui) || y < top || y >= top + BUTTON_SIZE) return null;
        for (RepairMode button : RepairMode.values()) {
            int left = left(gui, button);
            if (x >= left && x < left + BUTTON_SIZE) return button;
        }
        return null;
    }
}
