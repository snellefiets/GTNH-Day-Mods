package com.snellefiets.daytoolstation.client.parts;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;

import org.jetbrains.annotations.Nullable;

import tconstruct.library.modifier.IModifyable;
import tconstruct.tools.gui.GuiButtonTool;
import tconstruct.tools.gui.ToolStationGui;

/** Which part belongs into which slot of the open Tool Station or Tool Forge. */
final class OpenStation {

    private static final int SLOT_SIZE = 16;
    private static final Comparator<PartSlot> READING_ORDER = Comparator
        .<PartSlot>comparingInt(entry -> entry.slot.yDisplayPosition)
        .thenComparingInt(entry -> entry.slot.xDisplayPosition);

    private final ToolParts toolParts = new ToolParts();

    static final class PartSlot {

        final Slot slot;
        final NeededPart part;

        PartSlot(Slot slot, NeededPart part) {
            this.slot = slot;
            this.part = part;
        }
    }

    /** From top left to bottom right. Empty in every other window, and when no new tool is being built. */
    List<PartSlot> partSlots(GuiContainer gui) {
        if (!(gui instanceof ToolStationGui station) || holdsFinishedTool(station)) return Collections.emptyList();
        if (!(station.buttonList.get(station.selectedButton) instanceof GuiButtonTool chosen)) {
            return Collections.emptyList();
        }
        List<NeededPart> parts = toolParts.of(chosen.element);
        Slot[] slots = station.toolSlots.slots;
        List<PartSlot> partSlots = new ArrayList<>();
        for (int i = 0; i < Math.min(parts.size(), slots.length); i++) {
            partSlots.add(new PartSlot(slots[i], parts.get(i)));
        }
        return partSlots.stream()
            .sorted(READING_ORDER)
            .collect(Collectors.toList());
    }

    /** Then the other slots are for repairing and upgrading, whatever tool is chosen on the left. */
    private static boolean holdsFinishedTool(ToolStationGui station) {
        Slot first = station.toolSlots.slots[0];
        return first.getHasStack() && first.getStack()
            .getItem() instanceof IModifyable;
    }

    /** null = there is no empty slot for a part here. */
    @Nullable
    NeededPart missingAt(GuiContainer gui, int mouseX, int mouseY) {
        for (PartSlot entry : partSlots(gui)) {
            if (!entry.slot.getHasStack() && isOn(gui, entry.slot, mouseX, mouseY)) return entry.part;
        }
        return null;
    }

    private static boolean isOn(GuiContainer gui, Slot slot, int mouseX, int mouseY) {
        int x = mouseX - gui.guiLeft - slot.xDisplayPosition;
        int y = mouseY - gui.guiTop - slot.yDisplayPosition;
        return x >= 0 && x < SLOT_SIZE && y >= 0 && y < SLOT_SIZE;
    }
}
