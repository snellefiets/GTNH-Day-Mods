package com.snellefiets.daydiningtable.client;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daydiningtable.food.Ranking;
import com.snellefiets.daydiningtable.food.Rotation;
import com.snellefiets.daydiningtable.window.TableContainer;

/** The two rows of buttons for how the table serves the food. */
final class HabitButtons {

    private static final int ROW_HEIGHT = ChoiceButton.HEIGHT + 1;
    static final int HEIGHT = 2 * ROW_HEIGHT;

    private static final int ROTATION_WIDTH = 81;
    /** "Strongest" needs more room than the others. */
    private static final int[] RANKING_WIDTHS = { 58, 52, 52 };

    final List<ChoiceButton> all = new ArrayList<>();

    HabitButtons(TableContainer container, int left, int top) {
        int x = left;
        for (Rotation rotation : Rotation.values()) {
            ChoiceButton button = new ChoiceButton(
                TableContainer.buttonOf(rotation),
                rotation,
                ROTATION_WIDTH,
                () -> container.table.habits().rotation == rotation);
            x = place(button, x, top);
        }
        x = left;
        for (Ranking ranking : Ranking.values()) {
            ChoiceButton button = new ChoiceButton(
                TableContainer.buttonOf(ranking),
                ranking,
                RANKING_WIDTHS[ranking.ordinal()],
                () -> container.table.habits().ranking == ranking);
            x = place(button, x, top + ROW_HEIGHT);
        }
    }

    /** Returns where the next one begins. */
    private int place(ChoiceButton button, int x, int y) {
        button.xPosition = x;
        button.yPosition = y;
        all.add(button);
        return x + button.width;
    }

    /** null = the mouse is on none of them. */
    @Nullable
    String explanationAt(int mouseX, int mouseY) {
        for (ChoiceButton button : all) {
            boolean inside = mouseX >= button.xPosition && mouseX < button.xPosition + button.width
                && mouseY >= button.yPosition
                && mouseY < button.yPosition + button.height;
            if (inside) return button.explanation();
        }
        return null;
    }
}
