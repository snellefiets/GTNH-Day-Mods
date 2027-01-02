package com.snellefiets.daycraftingstation.client.recipe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daycraftingstation.client.stock.Stock;

import codechicken.lib.vec.Rectangle4i;
import codechicken.nei.recipe.GuiRecipe;

/** The lists of all recipes on the screen. Only one of them is shown, but there has to be room for the longest. */
final class NeedsPage {

    /** From top to bottom. */
    final List<Integer> recipes;
    private final Map<Integer, List<NeedsLine>> lines = new HashMap<>();
    /** Null if there is no room or nothing to show. */
    @Nullable
    final Rectangle4i place;

    NeedsPage(GuiRecipe<?> window, Stock stock) {
        recipes = PageRecipes.visible(window);
        int width = 0;
        int longest = 0;
        for (int recipe : recipes) {
            List<NeedsLine> list = new ArrayList<>();
            for (NeededItem item : RecipeNeeds.of(window.getHandler(), recipe)) list.add(new NeedsLine(item, stock));
            lines.put(recipe, list);
            width = Math.max(width, NeedsPainter.width(list));
            longest = Math.max(longest, list.size());
        }
        place = longest == 0 ? null : findPlace(window, width, longest);
    }

    @Nullable
    private static Rectangle4i findPlace(GuiRecipe<?> window, int width, int lines) {
        Rectangle4i frame = new Rectangle4i(window.guiLeft, window.guiTop, window.xSize, window.ySize);
        return new ListPlace(
            frame,
            window.width,
            window.height,
            part -> window.hideItemPanelSlot(window, part.x, part.y, part.w, part.h)).find(width, lines);
    }

    List<NeedsLine> of(int recipe) {
        return lines.get(recipe);
    }

    /** So many lines of this recipe have room. */
    int shown(int recipe) {
        return ListPlace.linesIn(place.h, of(recipe).size());
    }

    /** What the list of this recipe really covers. */
    Rectangle4i frame(int recipe) {
        int height = Math.min(place.h, ListPlace.height(of(recipe).size()));
        return new Rectangle4i(place.x, place.y, place.w, height);
    }
}
