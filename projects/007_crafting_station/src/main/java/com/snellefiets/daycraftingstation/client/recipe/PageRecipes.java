package com.snellefiets.daycraftingstation.client.recipe;

import java.util.Collections;
import java.util.List;
import java.util.function.IntUnaryOperator;

import codechicken.nei.recipe.GuiRecipe;

/** Which recipes of the open page are on the screen. One page can hold thousands of them if NEI scrolls endlessly. */
final class PageRecipes {

    private PageRecipes() {}

    /** Their numbers, from top to bottom. */
    static List<Integer> visible(GuiRecipe<?> window) {
        List<Integer> all = window.getRecipeIndices();
        if (all.isEmpty()) return Collections.emptyList();
        IntUnaryOperator tops = i -> top(window, all.get(i));
        int first = Math.max(0, lastStartingAbove(all.size(), tops, 0));
        int last = Math.max(first, lastStartingAbove(all.size(), tops, window.ySize));
        return all.subList(first, last + 1);
    }

    /** The recipe at this height, or the topmost if the mouse is not in the window. */
    static int at(GuiRecipe<?> window, List<Integer> visible, int mouseX, int mouseY) {
        int y = mouseY - window.guiTop;
        boolean inWindow = mouseX >= window.guiLeft && mouseX < window.guiLeft + window.xSize
            && y >= 0
            && y < window.ySize;
        if (!inWindow) return visible.get(0);
        return visible.get(Math.max(0, lastStartingAbove(visible.size(), i -> top(window, visible.get(i)), y)));
    }

    private static int top(GuiRecipe<?> window, int recipe) {
        return window.getRecipePosition(recipe).y;
    }

    /**
     * @param tops where each one starts, from top to bottom
     * @return the last one that starts at or above this height, -1 if there is none
     */
    static int lastStartingAbove(int count, IntUnaryOperator tops, int height) {
        int found = -1;
        int from = 0;
        int to = count - 1;
        while (from <= to) {
            int middle = (from + to) / 2;
            if (tops.applyAsInt(middle) <= height) {
                found = middle;
                from = middle + 1;
            } else {
                to = middle - 1;
            }
        }
        return found;
    }
}
