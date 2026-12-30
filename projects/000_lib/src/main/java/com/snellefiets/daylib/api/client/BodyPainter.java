package com.snellefiets.daylib.api.client;

import java.util.List;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemArmor;
import net.minecraft.util.IIcon;

import com.snellefiets.daylib.api.window.BodyContainer;
import com.snellefiets.daylib.api.window.BodyPart;
import com.snellefiets.daylib.api.window.BodySlot;
import com.snellefiets.daylib.api.window.SlotGrid;
import com.snellefiets.daylib.client.EmptySlotIcons;
import com.snellefiets.daylib.client.EmptySlotIcons.Outline;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Draws the parts of a window over a {@link BodyContainer} in the colors of Minecraft. */
@SideOnly(Side.CLIENT)
public final class BodyPainter {

    private static final int OUTLINE = 0xFF000000;
    private static final int LIGHT = 0xFFFFFFFF;
    private static final int DARK = 0xFF555555;
    private static final int PANEL = 0xFFC6C6C6;
    private static final int TRAY = 0xFFB4B4B4;
    private static final int SHADOW = 0xFF373737;
    private static final int SLOT = 0xFF8B8B8B;
    private static final int BACKDROP = 0xFF000000;
    private static final int CAPTION_COLOR = 0x787878;

    /** A slot starts one pixel before its item. */
    private static final int BORDER = 1;
    /** In the order of the slots of {@link BodyPart#GEAR}, both backpacks look the same. */
    private static final Outline[] GEAR = { Outline.GOGGLES, Outline.GLOVES, Outline.BELT, Outline.BACKPACK,
        Outline.BACKPACK };

    private BodyPainter() {}

    /** The window itself, on the screen. */
    public static void panel(int x, int y, int width, int height) {
        int right = x + width;
        int bottom = y + height;
        Gui.drawRect(x, y, right, bottom, OUTLINE);
        Gui.drawRect(x + 1, y + 1, right - 1, bottom - 1, DARK);
        Gui.drawRect(x + 1, y + 1, right - 3, bottom - 3, LIGHT);
        Gui.drawRect(x + 3, y + 3, right - 3, bottom - 3, PANEL);
    }

    /**
     * The frames of all slots of a window, except those of a {@link BodySlot} that is not to be seen.
     *
     * @param left  where the window is on the screen
     * @param slots {@code inventorySlots} of the container
     */
    public static void slots(int left, int top, List<?> slots) {
        for (Object entry : slots) {
            Slot slot = (Slot) entry;
            if (!isShown(slot)) continue;
            int x = left + slot.xDisplayPosition - BORDER;
            int y = top + slot.yDisplayPosition - BORDER;
            box(x, y, SlotGrid.SLOT_SIZE, SlotGrid.SLOT_SIZE);
            Gui.drawRect(x + 1, y + 1, x + SlotGrid.SLOT_SIZE - 1, y + SlotGrid.SLOT_SIZE - 1, SLOT);
        }
    }

    private static boolean isShown(Slot slot) {
        return !(slot instanceof BodySlot body) || body.isVisible();
    }

    /**
     * A flat area under a whole grid, for slots that only show up when they are needed. Draw it before the slots.
     *
     * @param left where the window is on the screen
     */
    public static void tray(int left, int top, SlotGrid grid) {
        int x = left + grid.x - BORDER;
        int y = top + grid.y - BORDER;
        box(x, y, grid.width(), grid.height());
        Gui.drawRect(x + 1, y + 1, x + grid.width() - 1, y + grid.height() - 1, TRAY);
    }

    /** Says in the middle of an empty grid what it is for. For the foreground, where the window starts at 0. */
    public static void caption(FontRenderer font, SlotGrid grid, String text) {
        int x = grid.x + (grid.width() - font.getStringWidth(text)) / 2;
        int y = grid.y + (grid.height() - font.FONT_HEIGHT) / 2;
        font.drawString(text, x, y, CAPTION_COLOR);
    }

    /** Puts the outlines of armor, gear and off hand into their slots. Once, after the slots have been added. */
    public static void showGhosts(BodyContainer container) {
        for (int i = 0; i < BodyPart.ARMOR.size(); i++) {
            ghost(container.bodySlot(BodyPart.ARMOR, i), ItemArmor.func_94602_b(i));
        }
        for (int i = 0; i < GEAR.length; i++) {
            ghost(container.bodySlot(BodyPart.GEAR, i), EmptySlotIcons.of(GEAR[i]));
        }
        ghost(container.bodySlot(BodyPart.OFF_HAND, 0), EmptySlotIcons.of(Outline.OFF_HAND));
    }

    private static void ghost(BodySlot slot, IIcon icon) {
        if (slot != null) slot.setBackgroundIcon(icon);
    }

    /** The black box behind a figure, as in the inventory. */
    static void backdrop(int x, int y, int width, int height) {
        box(x, y, width, height);
        Gui.drawRect(x + 1, y + 1, x + width - 1, y + height - 1, BACKDROP);
    }

    /** The sunken border of a slot or an area. */
    private static void box(int x, int y, int width, int height) {
        Gui.drawRect(x, y, x + width, y + height, LIGHT);
        Gui.drawRect(x, y, x + width - 1, y + height - 1, SHADOW);
    }
}
