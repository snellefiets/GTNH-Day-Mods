package com.snellefiets.daycraftingstation.client;

import java.util.Comparator;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daycraftingstation.station.StationContainer;
import com.snellefiets.daycraftingstation.storage.Marks;
import com.snellefiets.daycraftingstation.storage.Tab;

import tconstruct.tools.gui.ChestSlot;
import tconstruct.tools.gui.CraftingStationGui;

/** The icons behind the name above the chest area. */
public final class HeadingIcons extends WindowPart {

    private static final int SIZE = 10;
    private static final int GAP = 3;
    /** Together they take half of the heading, so that enough of the name remains. */
    private static final int MOST = 5;
    /** The heading starts straight above the first slot, the icons this much higher than it. */
    private static final int ABOVE_SLOT = 13;

    private HeadingIcons() {}

    public static void register() {
        new HeadingIcons().registerWithNei();
    }

    private static List<ItemStack> shown(Marks marks) {
        List<ItemStack> icons = marks.icons();
        return icons.subList(0, Math.min(icons.size(), MOST));
    }

    /** What the name has to leave free. */
    static int width(Marks marks) {
        int count = shown(marks).size();
        return count == 0 ? 0 : GAP + count * SIZE;
    }

    @Override
    public void postRenderObjects(GuiContainer window, int mouseX, int mouseY) {
        if (!(window instanceof CraftingStationGui)) return;
        if (!(window.inventorySlots instanceof StationContainer station)) return;
        Tab tab = station.storage == null ? null : station.storage.headingTab();
        Slot first = tab == null ? null : topLeftSlot(station);
        if (first == null) return;
        int nameWidth = Minecraft.getMinecraft().fontRenderer.getStringWidth(tab.title);
        int x = window.guiLeft + first.xDisplayPosition + nameWidth + GAP;
        int y = window.guiTop + first.yDisplayPosition - ABOVE_SLOT;
        Layer.onWindow(() -> IconRow.draw(shown(tab.marks), x, y, SIZE));
    }

    /**
     * Tinkers does not tell where its chest area is. The slots know it, but the first one in the list can stand
     * anywhere.
     */
    @Nullable
    private static Slot topLeftSlot(StationContainer station) {
        return station.inventorySlots.stream()
            .filter(slot -> slot instanceof ChestSlot && slot.func_111238_b())
            .min(
                Comparator.<Slot>comparingInt(slot -> slot.yDisplayPosition)
                    .thenComparingInt(slot -> slot.xDisplayPosition))
            .orElse(null);
    }
}
