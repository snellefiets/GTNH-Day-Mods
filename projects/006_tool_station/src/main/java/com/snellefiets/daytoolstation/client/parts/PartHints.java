package com.snellefiets.daytoolstation.client.parts;

import java.util.List;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daytoolstation.client.WindowHandler;
import com.snellefiets.daytoolstation.client.parts.OpenStation.PartSlot;

import codechicken.nei.NEIClientConfig;
import codechicken.nei.api.API;
import codechicken.nei.api.INEIGuiHandler;
import codechicken.nei.guihook.GuiContainerManager;
import codechicken.nei.guihook.IContainerObjectHandler;
import codechicken.nei.guihook.IContainerTooltipHandler;

/** Shows through NEI which parts the chosen tool still needs. */
public final class PartHints extends WindowHandler
    implements IContainerTooltipHandler, IContainerObjectHandler, INEIGuiHandler {

    /** From the corner of the window to the lower border of Tinkers' description, which becomes the upper one here. */
    private static final int LIST_LEFT = 110 + 176;
    private static final int LIST_TOP = 171;

    private static final String RECIPE_KEY = "gui.recipe";

    private final OpenStation station = new OpenStation();

    private PartHints() {}

    public static void register() {
        PartHints hints = new PartHints();
        GuiContainerManager.addDrawHandler(hints);
        GuiContainerManager.addInputHandler(hints);
        GuiContainerManager.addTooltipHandler(hints);
        GuiContainerManager.addObjectHandler(hints);
        API.registerNEIGuiHandler(hints);
    }

    /** null = there is no list. */
    @Nullable
    private static ListPlace place(GuiContainer gui, List<PartSlot> parts) {
        if (parts.isEmpty()) return null;
        return ListPlace.find(gui.guiLeft + LIST_LEFT, gui.guiTop + LIST_TOP, gui.height, parts.size());
    }

    /** null = the mouse is neither on an empty slot nor on the list. */
    @Nullable
    private NeededPart partAt(GuiContainer gui, int mouseX, int mouseY) {
        NeededPart missing = station.missingAt(gui, mouseX, mouseY);
        return missing == null ? listedAt(gui, mouseX, mouseY) : missing;
    }

    @Nullable
    private NeededPart listedAt(GuiContainer gui, int mouseX, int mouseY) {
        List<PartSlot> parts = station.partSlots(gui);
        ListPlace place = place(gui, parts);
        int line = place == null ? ListPlace.NO_LINE : place.lineAt(mouseX, mouseY);
        return line == ListPlace.NO_LINE ? null : parts.get(line).part;
    }

    @Override
    public void renderObjects(GuiContainer gui, int mouseX, int mouseY) {
        List<PartSlot> parts = station.partSlots(gui);
        ListPlace place = place(gui, parts);
        if (place != null) PartListPainter.draw(place, parts, place.lineAt(mouseX, mouseY));
    }

    @Override
    public List<String> handleTooltip(GuiContainer gui, int mouseX, int mouseY, List<String> lines) {
        NeededPart part = partAt(gui, mouseX, mouseY);
        if (part == null) return lines;
        String key = NEIClientConfig.getKeyName(RECIPE_KEY);
        lines.add(part.name());
        for (String choice : part.choices()) lines.add(EnumChatFormatting.GRAY + "- " + choice);
        lines.add(EnumChatFormatting.GRAY + StatCollector.translateToLocalFormatted("daytoolstation.part.recipe", key));
        return lines;
    }

    /** With this NEI's keys work on it, above all the one for the recipe. */
    @Nullable
    @Override
    public ItemStack getStackUnderMouse(GuiContainer gui, int mouseX, int mouseY) {
        NeededPart part = partAt(gui, mouseX, mouseY);
        return part == null ? null : part.picture.copy();
    }

    /** Only the list. The slots below the mouse have to stay slots. */
    @Override
    public boolean objectUnderMouse(GuiContainer gui, int mouseX, int mouseY) {
        return listedAt(gui, mouseX, mouseY) != null;
    }

    @Override
    public boolean shouldShowTooltip(GuiContainer gui) {
        return true;
    }

    @Override
    public boolean hideItemPanelSlot(GuiContainer gui, int x, int y, int width, int height) {
        ListPlace place = place(gui, station.partSlots(gui));
        return place != null && place.touches(x, y, width, height);
    }

    /** The list is outside the window, where a click throws away what hangs on the mouse. */
    @Override
    public boolean mouseClicked(GuiContainer gui, int x, int y, int mouseButton) {
        return hideItemPanelSlot(gui, x, y, 1, 1);
    }

    // region Not needed

    @Override
    public void guiTick(GuiContainer gui) {}

    @Override
    public void refresh(GuiContainer gui) {}

    @Override
    public void load(GuiContainer gui) {}

    // endregion
}
