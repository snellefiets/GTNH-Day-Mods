package com.snellefiets.daycraftingstation.client.questbook;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.inventory.Slot;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.MinecraftForge;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daycraftingstation.client.Layer;
import com.snellefiets.daycraftingstation.client.WindowPart;
import com.snellefiets.daycraftingstation.client.stock.SourceWindow;

import betterquesting.api2.client.gui.GuiScreenCanvas;
import codechicken.lib.vec.Rectangle4i;
import codechicken.nei.recipe.RecipeInfo;

/**
 * The small quest book in every window that recipes can be put into. NEI knows these windows, each mod announces its
 * own there. It is not a button of Minecraft, because many windows ask for the number of the button that was clicked.
 */
public final class QuestButton extends WindowPart {

    private static final int LEFT = 0;
    private static final int SLOT_WITH_FRAME = 18;
    private static final int UNDER_MOUSE = 0x60FFFFFF;

    private final BookVisit visit;

    private QuestButton(BookVisit visit) {
        this.visit = visit;
    }

    public static void register() {
        BookVisit visit = new BookVisit();
        MinecraftForge.EVENT_BUS.register(visit);
        SourceWindow.lookBehind(GuiScreenCanvas.class, page -> visit.window());
        new QuestButton(visit).registerWithNei();
    }

    /** Null in windows without the button. The own inventory is no building, although NEI fills its small grid. */
    @Nullable
    public static Rectangle4i place(GuiContainer window) {
        if (window instanceof GuiInventory) return null;
        List<String> recipeKinds = RecipeInfo.getOverlayHandlerIdents(window);
        if (recipeKinds.isEmpty()) return null;
        Rectangle4i whole = new Rectangle4i(window.guiLeft, window.guiTop, window.xSize, window.ySize);
        return ButtonPlace.find(whole, taken(window));
    }

    private static List<Rectangle4i> taken(GuiContainer window) {
        List<Rectangle4i> taken = new ArrayList<>();
        for (Slot slot : window.inventorySlots.inventorySlots) {
            // Slots that are switched off lie around anywhere, like those of a chest that is scrolled away
            if (!slot.func_111238_b()) continue;
            int x = window.guiLeft + slot.xDisplayPosition - 1;
            int y = window.guiTop + slot.yDisplayPosition - 1;
            taken.add(new Rectangle4i(x, y, SLOT_WITH_FRAME, SLOT_WITH_FRAME));
        }
        for (GuiButton button : window.buttonList) {
            if (!button.visible) continue;
            taken.add(new Rectangle4i(button.xPosition, button.yPosition, button.width, button.height));
        }
        return taken;
    }

    private static boolean isOn(GuiContainer window, int mouseX, int mouseY) {
        Rectangle4i place = place(window);
        return place != null && place.contains(mouseX, mouseY);
    }

    @Override
    public void postRenderObjects(GuiContainer window, int mouseX, int mouseY) {
        Rectangle4i place = place(window);
        if (place == null) return;
        Layer.onWindow(() -> {
            Minecraft.getMinecraft()
                .getTextureManager()
                .bindTexture(TextureMap.locationItemsTexture);
            new Gui().drawTexturedModelRectFromIcon(place.x, place.y, QuestBook.picture(), place.w, place.h);
            if (place.contains(mouseX, mouseY)) {
                Gui.drawRect(place.x, place.y, place.x + place.w, place.y + place.h, UNDER_MOUSE);
            }
        });
    }

    @Override
    public List<String> handleTooltip(GuiContainer window, int mouseX, int mouseY, List<String> lines) {
        if (isOn(window, mouseX, mouseY)) lines.add(StatCollector.translateToLocal("daycraftingstation.questbook"));
        return lines;
    }

    /** With an item on the mouse nothing happens: Minecraft drops it as soon as a window goes away. */
    @Override
    public boolean mouseClicked(GuiContainer window, int x, int y, int mouseButton) {
        if (!isOn(window, x, y)) return false;
        boolean holdsItem = Minecraft.getMinecraft().thePlayer.inventory.getItemStack() != null;
        if (mouseButton == LEFT && !holdsItem) {
            playClickSound();
            visit.start(window);
        }
        return true;
    }

    /** Only matters if the button is outside: NEI puts nothing there. */
    @Override
    public boolean hideItemPanelSlot(GuiContainer window, int x, int y, int width, int height) {
        Rectangle4i place = place(window);
        return place != null && place.intersects(new Rectangle4i(x, y, width, height));
    }
}
