package com.snellefiets.daydiningtable.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;
import org.lwjgl.opengl.GL11;

import com.snellefiets.daydiningtable.food.MealState;
import com.snellefiets.daydiningtable.network.MealStatus;
import com.snellefiets.daydiningtable.window.TableContainer;

/** The strip between table and inventory, it shows the meal. The top left of the window counts as 0. */
final class EatingStrip {

    private static final int PADDING = 4;
    /** The buttons for the habits come first. */
    static final int HABITS_TOP = TableContainer.STRIP_TOP + PADDING - 1;
    static final int TOP = HABITS_TOP + HabitButtons.HEIGHT + 2;
    static final int BUTTON_WIDTH = 40;
    static final int BUTTON_HEIGHT = 20;

    private static final int LEFT = 8;
    private static final int RIGHT = 169;
    private static final int LINE_HEIGHT = 12;
    private static final int TEXT_COLOR = 0x404040;

    // Upper half: the current bite, or why nobody is eating
    private static final int BITE_X = 53;
    private static final int BITE_Y = TOP + 1;
    private static final int NAME_X = 73;
    private static final int NAME_WIDTH = RIGHT - NAME_X;
    private static final String ELLIPSIS = "...";
    private static final int BAR_Y = TOP + LINE_HEIGHT;
    private static final int BAR_HEIGHT = 6;
    private static final int BAR = 0xFF60B048;
    private static final int BAR_EMPTY = 0xFF373737;

    // Lower half: what was eaten in this round
    private static final int EATEN_X = 44;
    private static final int EATEN_Y = TOP + 2 * LINE_HEIGHT;
    private static final int EATEN_TEXT_Y = EATEN_Y + 5;
    private static final int EATEN_SPACING = 20;
    private static final int EATEN_MAX = 6;

    private final Minecraft mc;
    private final RenderItem itemRenderer;

    private MealStatus shown;
    private int ticksShown;
    private final List<ItemIcon> icons = new ArrayList<>();
    /** So many kinds did not fit into the strip. */
    private int hiddenKinds;

    EatingStrip(Minecraft mc, RenderItem itemRenderer, MealStatus status) {
        this.mc = mc;
        this.itemRenderer = itemRenderer;
        show(status);
    }

    void show(MealStatus status) {
        shown = status;
        ticksShown = 0;
        icons.clear();
        if (status.bite != null) icons.add(new ItemIcon(status.bite, "", BITE_X, BITE_Y));
        List<ItemStack> kinds = status.eaten;
        int visibleKinds = kinds.size() > EATEN_MAX ? EATEN_MAX - 1 : kinds.size();
        for (int i = 0; i < visibleKinds; i++) {
            ItemStack kind = kinds.get(i);
            icons.add(new ItemIcon(kind, String.valueOf(kind.stackSize), EATEN_X + i * EATEN_SPACING, EATEN_Y));
        }
        hiddenKinds = kinds.size() - visibleKinds;
    }

    void tick() {
        ticksShown++;
    }

    /** Belongs to the background, there the edge of the screen counts as 0. */
    void drawBar(int windowLeft, int windowTop, float partialTicks) {
        if (shown.state != MealState.EATING) return;
        float progress = Math.min(1.0F, (ticksShown + partialTicks) / shown.duration);
        int left = windowLeft + NAME_X;
        int top = windowTop + BAR_Y;
        int filled = Math.round((NAME_WIDTH - 2) * progress);
        Gui.drawRect(left, top, left + NAME_WIDTH, top + BAR_HEIGHT, BAR_EMPTY);
        Gui.drawRect(left + 1, top + 1, left + 1 + filled, top + BAR_HEIGHT - 1, BAR);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    void draw() {
        if (shown.bite != null) {
            font().drawString(currentText(shown.bite), NAME_X, BITE_Y, TEXT_COLOR);
        } else {
            drawMessage();
        }
        if (!shown.eaten.isEmpty()) {
            font().drawString(I18n.format("daydiningtable.eaten"), LEFT, EATEN_TEXT_Y, TEXT_COLOR);
        }
        for (ItemIcon icon : icons) icon.draw(mc, itemRenderer);
        if (hiddenKinds > 0) {
            int x = EATEN_X + (EATEN_MAX - 1) * EATEN_SPACING;
            font().drawString("+" + hiddenKinds, x, EATEN_TEXT_Y, TEXT_COLOR);
        }
    }

    @Nullable
    ItemStack itemAt(int x, int y) {
        for (ItemIcon icon : icons) {
            if (icon.contains(x, y)) return icon.stack;
        }
        return null;
    }

    /** Long names lose the "Eating:" first and then their end. */
    private String currentText(ItemStack bite) {
        String name = bite.getDisplayName();
        String whole = I18n.format("daydiningtable.eating", name);
        if (font().getStringWidth(whole) <= NAME_WIDTH) return whole;
        if (font().getStringWidth(name) <= NAME_WIDTH) return name;
        return font().trimStringToWidth(name, NAME_WIDTH - font().getStringWidth(ELLIPSIS)) + ELLIPSIS;
    }

    /** Next to the button and centered on it. */
    private void drawMessage() {
        String key = messageKey();
        if (key == null) return;
        List<String> lines = font().listFormattedStringToWidth(I18n.format(key), RIGHT - BITE_X);
        int y = TOP + (BUTTON_HEIGHT - lines.size() * font().FONT_HEIGHT) / 2 + 1;
        for (String line : lines) {
            font().drawString(line, BITE_X, y, TEXT_COLOR);
            y += font().FONT_HEIGHT;
        }
    }

    /** Why nobody is eating, null before the first press of the button. */
    @Nullable
    private String messageKey() {
        return switch (shown.state) {
            case FULL -> "daydiningtable.full";
            case EMPTY -> "daydiningtable.empty";
            case NOTHING_HELPS -> "daydiningtable.nothing_helps";
            case TOO_BIG -> "daydiningtable.too_big";
            default -> null;
        };
    }

    private FontRenderer font() {
        return mc.fontRenderer;
    }
}
