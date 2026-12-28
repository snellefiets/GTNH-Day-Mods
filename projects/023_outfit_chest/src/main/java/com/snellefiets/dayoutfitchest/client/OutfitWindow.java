package com.snellefiets.dayoutfitchest.client;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.resources.I18n;

import org.lwjgl.opengl.GL11;

import com.snellefiets.dayoutfitchest.DayOutfitChestBlocks;
import com.snellefiets.dayoutfitchest.window.DisplaySlot;
import com.snellefiets.dayoutfitchest.window.Hint;
import com.snellefiets.dayoutfitchest.window.OutfitContainer;
import com.snellefiets.dayoutfitchest.window.Section;

/** The window of the Outfit Chest. It shows the stored outfit like the inventory of a player. */
public final class OutfitWindow extends GuiContainer {

    private static final int TEXT_COLOR = 0x404040;
    private static final int CAPTION_COLOR = 0x787878;
    private static final int HINT_COLOR = 0x9C2A12;

    private static final int WIDTH = 308;
    private static final int HEIGHT = 221;
    private static final int MARGIN = 7;
    private static final int TITLE_Y = 6;
    /** A slot starts one pixel before its item. */
    private static final int BORDER = 1;

    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_GAP = 4;
    private static final int BUTTON_Y = HEIGHT - MARGIN - BUTTON_HEIGHT;
    private static final int BUTTON_WIDTH = (WIDTH - 2 * MARGIN - BUTTON_GAP) / 2;

    private static final int FIGURE_X = 27;
    private static final int FIGURE_Y = 17;
    private static final int FIGURE_WIDTH = 70;
    private static final int FIGURE_HEIGHT = 90;
    /** Pixels per block. */
    private static final int FIGURE_SCALE = 38;
    private static final int FEET_Y = FIGURE_Y + FIGURE_HEIGHT - 9;
    private static final int EYES_Y = FEET_Y - 62;

    private final OutfitContainer container;
    private Mannequin mannequin;
    private GuiButton store;
    private GuiButton take;

    public OutfitWindow(OutfitContainer container) {
        super(container);
        this.container = container;
        xSize = WIDTH;
        ySize = HEIGHT;
        GhostIcons.showIn(container);
    }

    @Override
    public void initGui() {
        super.initGui();
        mannequin = new Mannequin(mc.theWorld);
        store = addButton(OutfitContainer.STORE, MARGIN, "dayoutfitchest.store");
        take = addButton(OutfitContainer.TAKE, MARGIN + BUTTON_WIDTH + BUTTON_GAP, "dayoutfitchest.take");
        chooseButton();
    }

    private GuiButton addButton(int id, int x, String key) {
        GuiButton button = new GuiButton(
            id,
            guiLeft + x,
            guiTop + BUTTON_Y,
            BUTTON_WIDTH,
            BUTTON_HEIGHT,
            I18n.format(key));
        buttonList.add(button);
        return button;
    }

    /** The chest holds one outfit, so only one of them makes sense at a time. */
    private void chooseButton() {
        store.enabled = container.isEmpty();
        take.enabled = !container.isEmpty();
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        chooseButton();
    }

    /** The buttons have the same numbers here and on the server. */
    @Override
    protected void actionPerformed(GuiButton pressed) {
        mc.playerController.sendEnchantPacket(container.windowId, pressed.id);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        WindowPainter.panel(guiLeft, guiTop, xSize, ySize);
        drawTray(Section.EXTRAS);
        if (!container.isUsed(Section.KNAPSACK)) drawTray(Section.KNAPSACK);
        for (Object slot : container.inventorySlots) drawSlot((DisplaySlot) slot);
        WindowPainter.backdrop(guiLeft + FIGURE_X, guiTop + FIGURE_Y, FIGURE_WIDTH, FIGURE_HEIGHT);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        drawMannequin(mouseX, mouseY);
    }

    private void drawTray(Section section) {
        WindowPainter
            .tray(guiLeft + section.x - BORDER, guiTop + section.y - BORDER, section.width(), section.height());
    }

    private void drawSlot(DisplaySlot slot) {
        if (!slot.isVisible()) return;
        WindowPainter
            .slot(guiLeft + slot.xDisplayPosition - BORDER, guiTop + slot.yDisplayPosition - BORDER, Section.SLOT_SIZE);
    }

    /** It looks at the mouse, like the player in the inventory. */
    private void drawMannequin(int mouseX, int mouseY) {
        for (int i = 0; i < Section.ARMOR.size; i++) {
            mannequin.wear(
                i,
                container.slot(Section.ARMOR, i)
                    .getStack());
        }
        int x = guiLeft + FIGURE_X + FIGURE_WIDTH / 2;
        GuiInventory.func_147046_a(x, guiTop + FEET_Y, FIGURE_SCALE, x - mouseX, guiTop + EYES_Y - mouseY, mannequin);
    }

    /** Here the top left of the window counts as 0. */
    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        fontRendererObj.drawString(I18n.format(DayOutfitChestBlocks.NAME), MARGIN + BORDER, TITLE_Y, TEXT_COLOR);
        drawCaption(Section.EXTRAS, "dayoutfitchest.extras");
        drawCaption(Section.KNAPSACK, "dayoutfitchest.knapsack");
        if (container.hint() == Hint.NO_ROOM) {
            String hint = I18n.format("dayoutfitchest.no_room");
            fontRendererObj
                .drawString(hint, WIDTH - MARGIN - fontRendererObj.getStringWidth(hint), TITLE_Y, HINT_COLOR);
        }
    }

    /** Says what the empty area is for. */
    private void drawCaption(Section section, String key) {
        if (container.isUsed(section)) return;
        String caption = I18n.format(key);
        int x = section.x + (section.width() - fontRendererObj.getStringWidth(caption)) / 2;
        int y = section.y + (section.height() - fontRendererObj.FONT_HEIGHT) / 2;
        fontRendererObj.drawString(caption, x, y, CAPTION_COLOR);
    }
}
