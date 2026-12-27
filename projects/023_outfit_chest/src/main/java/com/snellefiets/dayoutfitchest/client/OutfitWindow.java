package com.snellefiets.dayoutfitchest.client;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;

import org.lwjgl.opengl.GL11;

import com.snellefiets.dayoutfitchest.DayOutfitChestBlocks;
import com.snellefiets.dayoutfitchest.window.OutfitContainer;

/** The window of the Outfit Chest, in the colors of the windows of Minecraft. */
public final class OutfitWindow extends GuiContainer {

    private static final int TEXT_COLOR = 0x404040;
    private static final int HINT_COLOR = 0x9C2A12;
    private static final int OUTLINE = 0xFF000000;
    private static final int LIGHT = 0xFFFFFFFF;
    private static final int DARK = 0xFF555555;
    private static final int PANEL = 0xFFC6C6C6;
    private static final int SLOT_DARK = 0xFF373737;
    private static final int SLOT = 0xFF8B8B8B;

    private static final int SLOT_SIZE = OutfitContainer.SLOT_SIZE;
    private static final int SLOTS_WIDTH = OutfitContainer.COLUMNS * SLOT_SIZE;
    private static final int SLOTS_BOTTOM = OutfitContainer.TOP + OutfitContainer.ROWS * SLOT_SIZE;
    private static final int TITLE_Y = 6;
    private static final int BUTTON_Y = SLOTS_BOTTOM + 3;
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_GAP = 4;
    private static final int HINT_Y = BUTTON_Y + BUTTON_HEIGHT + 4;
    /** One line of text with the border below it. */
    private static final int HINT_HEIGHT = 14;
    /** The slots start one pixel before their items. */
    private static final int SLOTS_LEFT = OutfitContainer.LEFT - 1;
    private static final int SLOTS_TOP = OutfitContainer.TOP - 1;

    private final OutfitContainer container;
    private GuiButton take;

    public OutfitWindow(OutfitContainer container) {
        super(container);
        this.container = container;
        xSize = SLOTS_WIDTH + 2 * SLOTS_LEFT;
        ySize = HINT_Y + HINT_HEIGHT;
    }

    @Override
    public void initGui() {
        super.initGui();
        int left = guiLeft + SLOTS_LEFT;
        int width = (SLOTS_WIDTH - BUTTON_GAP) / 2;
        int y = guiTop + BUTTON_Y;
        buttonList.add(
            new GuiButton(OutfitContainer.STORE, left, y, width, BUTTON_HEIGHT, I18n.format("dayoutfitchest.store")));
        take = new GuiButton(
            OutfitContainer.TAKE,
            left + width + BUTTON_GAP,
            y,
            width,
            BUTTON_HEIGHT,
            I18n.format("dayoutfitchest.take"));
        buttonList.add(take);
        take.enabled = !container.isEmpty();
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        take.enabled = !container.isEmpty();
    }

    /** The buttons have the same numbers here and on the server. */
    @Override
    protected void actionPerformed(GuiButton pressed) {
        mc.playerController.sendEnchantPacket(container.windowId, pressed.id);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        int right = guiLeft + xSize;
        int bottom = guiTop + ySize;
        drawRect(guiLeft, guiTop, right, bottom, OUTLINE);
        drawRect(guiLeft + 1, guiTop + 1, right - 1, bottom - 1, DARK);
        drawRect(guiLeft + 1, guiTop + 1, right - 3, bottom - 3, LIGHT);
        drawRect(guiLeft + 3, guiTop + 3, right - 3, bottom - 3, PANEL);
        for (int row = 0; row < OutfitContainer.ROWS; row++) {
            for (int column = 0; column < OutfitContainer.COLUMNS; column++) {
                int x = guiLeft + SLOTS_LEFT + column * SLOT_SIZE;
                int y = guiTop + SLOTS_TOP + row * SLOT_SIZE;
                drawRect(x, y, x + SLOT_SIZE, y + SLOT_SIZE, LIGHT);
                drawRect(x, y, x + SLOT_SIZE - 1, y + SLOT_SIZE - 1, SLOT_DARK);
                drawRect(x + 1, y + 1, x + SLOT_SIZE - 1, y + SLOT_SIZE - 1, SLOT);
            }
        }
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /** Here the top left of the window counts as 0. */
    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        fontRendererObj.drawString(I18n.format(DayOutfitChestBlocks.NAME), OutfitContainer.LEFT, TITLE_Y, TEXT_COLOR);
        String key = switch (container.hint()) {
            case CHEST_FULL -> "dayoutfitchest.chest_full";
            case NO_ROOM -> "dayoutfitchest.no_room";
            default -> null;
        };
        if (key != null) fontRendererObj.drawString(I18n.format(key), OutfitContainer.LEFT, HINT_Y, HINT_COLOR);
    }
}
