package com.snellefiets.daycraftingstation.client.recipe;

import java.util.Collections;
import java.util.List;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daycraftingstation.client.WindowPart;
import com.snellefiets.daycraftingstation.client.stock.Stock;
import com.snellefiets.daycraftingstation.client.stock.Stocks;

import codechicken.lib.vec.Rectangle4i;
import codechicken.nei.guihook.GuiContainerManager;
import codechicken.nei.guihook.IContainerObjectHandler;
import codechicken.nei.recipe.GuiRecipe;

/** The list beside a recipe: what it needs, and how many of it the player has. */
public final class NeedsList extends WindowPart implements IContainerObjectHandler {

    static final NeedsList INSTANCE = new NeedsList();

    @Nullable
    private NeedsPage page;
    /** For this window, these recipes and this stock the page was made. */
    @Nullable
    private GuiContainer madeFor;
    private List<Integer> madeForRecipes = Collections.emptyList();
    @Nullable
    private Stock madeFrom;
    private int shownRecipe;

    private NeedsList() {}

    public static void register() {
        INSTANCE.registerWithNei();
        GuiContainerManager.addObjectHandler(INSTANCE);
    }

    /** Null if no list is shown there. The stock is a new one with every tick, the page changes in between. */
    @Nullable
    private NeedsPage page(GuiContainer window) {
        if (!(window instanceof GuiRecipe<?>recipes)) return null;
        Stock stock = Stocks.current();
        List<Integer> open = recipes.getRecipeIndices();
        if (window != madeFor || stock != madeFrom || !open.equals(madeForRecipes)) {
            page = new NeedsPage(recipes, stock);
            madeFor = window;
            madeFrom = stock;
            madeForRecipes = open;
        }
        return page.place == null ? null : page;
    }

    /** With the mouse on the list it stays, otherwise it would change below it. */
    private int recipe(GuiRecipe<?> window, NeedsPage page, int mouseX, int mouseY) {
        boolean stays = page.recipes.contains(shownRecipe) && page.frame(shownRecipe)
            .contains(mouseX, mouseY);
        if (!stays) shownRecipe = PageRecipes.at(window, page.recipes, mouseX, mouseY);
        return shownRecipe;
    }

    @Override
    public void postRenderObjects(GuiContainer window, int mouseX, int mouseY) {
        NeedsPage page = page(window);
        if (page == null) return;
        int recipe = recipe((GuiRecipe<?>) window, page, mouseX, mouseY);
        List<NeedsLine> lines = page.of(recipe);
        if (!lines.isEmpty()) NeedsPainter.draw(page.frame(recipe), lines, page.shown(recipe));
    }

    @Override
    public boolean hideItemPanelSlot(GuiContainer window, int x, int y, int width, int height) {
        NeedsPage page = page(window);
        return page != null && page.place.intersects(new Rectangle4i(x, y, width, height));
    }

    // Mouse -----------------------------------------------------------------------------------------

    private boolean isOn(GuiContainer window, int mouseX, int mouseY) {
        NeedsPage page = page(window);
        if (page == null || !page.recipes.contains(shownRecipe)) return false;
        return !page.of(shownRecipe)
            .isEmpty() && page.frame(shownRecipe)
                .contains(mouseX, mouseY);
    }

    /** The ingredient in the line under the mouse. */
    @Nullable
    NeededItem at(GuiContainer window, int mouseX, int mouseY) {
        if (!isOn(window, mouseX, mouseY)) return null;
        int belowHead = mouseY - page.place.y - ListPlace.HEAD;
        int line = belowHead / ListPlace.LINE_HEIGHT;
        if (belowHead < 0 || line >= page.shown(shownRecipe)) return null;
        return page.of(shownRecipe)
            .get(line).needed;
    }

    /** NEI shows the text for it and listens to its keys. */
    @Nullable
    @Override
    public ItemStack getStackUnderMouse(GuiContainer window, int mouseX, int mouseY) {
        NeededItem item = at(window, mouseX, mouseY);
        return item == null ? null : item.picture.get();
    }

    @Override
    public boolean objectUnderMouse(GuiContainer window, int mouseX, int mouseY) {
        return isOn(window, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(GuiContainer window, int x, int y, int mouseButton) {
        return isOn(window, x, y);
    }

    @Override
    public boolean shouldShowTooltip(GuiContainer window) {
        return true;
    }

    @Override
    public void guiTick(GuiContainer window) {}

    @Override
    public void refresh(GuiContainer window) {}

    @Override
    public void load(GuiContainer window) {}
}
