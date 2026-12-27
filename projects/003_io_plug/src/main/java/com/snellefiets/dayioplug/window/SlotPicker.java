package com.snellefiets.dayioplug.window;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

import org.jetbrains.annotations.NotNull;

import com.cleanroommc.modularui.api.UpOrDown;
import com.cleanroommc.modularui.api.widget.Interactable;
import com.cleanroommc.modularui.drawable.GuiDraw;
import com.cleanroommc.modularui.screen.viewport.ModularGuiContext;
import com.cleanroommc.modularui.theme.WidgetThemeEntry;
import com.cleanroommc.modularui.widget.Widget;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * The number buttons. A single widget draws them all, because their count can change while the window is open, for
 * example when a chest becomes a double chest.
 */
final class SlotPicker extends Widget<SlotPicker> implements Interactable {

    static final int BUTTON = 18;
    static final int COLUMNS = 9;
    /** More rows can only be seen with the mouse wheel. */
    private static final int ROWS = 6;

    private static final int BAR_GAP = 1;
    private static final int BAR_WIDTH = 3;
    private static final int BAR_TRACK = 0xFF8B9299;
    private static final int BAR_HANDLE = 0xFF3F444A;

    private final IntSupplier count;
    private final IntSupplier selected;
    private final IntConsumer onClick;

    /** The topmost visible row, from 0. */
    private int topRow;
    /** The last scrolling was for this selection. */
    private int shownSelection;

    /**
     * @param selected from 1, 0 = none
     * @param onClick  gets the number of the button
     */
    SlotPicker(IntSupplier count, IntSupplier selected, IntConsumer onClick) {
        this.count = count;
        this.selected = selected;
        this.onClick = onClick;
    }

    static int visibleRows(int count) {
        return Math.min(rows(count), ROWS);
    }

    private static int rows(int count) {
        return (count + COLUMNS - 1) / COLUMNS;
    }

    private void scrollTo(int row) {
        topRow = Math.max(0, Math.min(row, rows(count.getAsInt()) - ROWS));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void draw(ModularGuiContext context, WidgetThemeEntry<?> theme) {
        int buttons = count.getAsInt();
        int selection = selected.getAsInt();
        // The selected number should be visible on opening, after that only the player scrolls
        if (selection != shownSelection) scrollTo((selection - 1) / COLUMNS - ROWS / 2);
        shownSelection = selection;
        scrollTo(topRow);

        int hovered = isHovering() ? numberAt(context.getMouseX(), context.getMouseY()) : 0;
        int last = Math.min(buttons, (topRow + ROWS) * COLUMNS);
        for (int number = topRow * COLUMNS + 1; number <= last; number++) {
            String text = Integer.toString(number);
            TextButton.State state = number == selection ? TextButton.State.SELECTED : TextButton.State.SELECTABLE;
            state.draw(
                context,
                theme.getTheme(),
                (number - 1) % COLUMNS * BUTTON,
                ((number - 1) / COLUMNS - topRow) * BUTTON,
                BUTTON,
                BUTTON,
                text,
                textScale(text),
                number == hovered);
        }
        if (rows(buttons) > ROWS) drawBar(rows(buttons));
    }

    /** Long numbers have to shrink to fit on the button. */
    private static float textScale(String number) {
        if (number.length() < 3) return 1.0F;
        return number.length() == 3 ? 0.75F : 0.5F;
    }

    /** Shows at the right edge that there is more further down. */
    @SideOnly(Side.CLIENT)
    private void drawBar(int rows) {
        int x = COLUMNS * BUTTON + BAR_GAP;
        float height = ROWS * BUTTON;
        GuiDraw.drawRect(x, 0, BAR_WIDTH, height, BAR_TRACK);
        GuiDraw.drawRect(x, height * topRow / rows, BAR_WIDTH, height * ROWS / rows, BAR_HANDLE);
    }

    /** The number under this point, 0 = none. */
    private int numberAt(int x, int y) {
        if (x < 0 || y < 0 || x >= COLUMNS * BUTTON || y >= ROWS * BUTTON) return 0;
        int number = (topRow + y / BUTTON) * COLUMNS + x / BUTTON + 1;
        return number <= count.getAsInt() ? number : 0;
    }

    @Override
    public @NotNull Result onMousePressed(int mouseButton) {
        int number = numberAt(getContext().getMouseX(), getContext().getMouseY());
        if (mouseButton != 0 || number == 0) return Result.IGNORE;
        Interactable.playButtonClickSound();
        onClick.accept(number);
        return Result.SUCCESS;
    }

    @Override
    public boolean onMouseScroll(UpOrDown direction, int amount) {
        scrollTo(topRow - direction.modifier);
        return true;
    }
}
