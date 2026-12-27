package com.snellefiets.dayhopperplus.client;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.snellefiets.dayhopperplus.DayHopperPlusConfig;
import com.snellefiets.dayhopperplus.window.HopperContainer;

/** The window of the Hoppy. With five slots it looks like the one of the normal hopper. */
public final class HopperWindow extends GuiContainer {

    private static final ResourceLocation HOPPER_PICTURE = new ResourceLocation("textures/gui/container/hopper.png");
    /** Without the frame: this is where the five slots start in the picture. */
    private static final int PICTURE_X = 43;
    private static final int PICTURE_Y = 19;
    /** Above them is an empty strip, it is used to cover the slots of the picture. */
    private static final int EMPTY_Y = 6;

    private static final int HEIGHT = 133;
    private static final int TEXT_X = 8;
    private static final int TITLE_Y = 6;
    private static final int INVENTORY_TITLE_Y = 39;
    private static final int TEXT_COLOR = 0x404040;

    private final HopperContainer container;

    public HopperWindow(HopperContainer container) {
        super(container);
        this.container = container;
        allowUserInput = false;
        ySize = HEIGHT;
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager()
            .bindTexture(HOPPER_PICTURE);
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
        coverSlots();
        drawSlots();
    }

    private void coverSlots() {
        int slotSize = HopperContainer.SLOT_SIZE;
        int slotsWidth = DayHopperPlusConfig.MAX_SLOTS * slotSize;
        for (int y = 0; y < slotSize; y += slotSize / 2) {
            drawTexturedModalRect(
                guiLeft + PICTURE_X,
                guiTop + PICTURE_Y + y,
                PICTURE_X,
                EMPTY_Y,
                slotsWidth,
                slotSize / 2);
        }
    }

    private void drawSlots() {
        int slotSize = HopperContainer.SLOT_SIZE;
        drawTexturedModalRect(
            guiLeft + container.left() - 1,
            guiTop + PICTURE_Y,
            PICTURE_X,
            PICTURE_Y,
            container.slots * slotSize,
            slotSize);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String name = container.hopper.getInventoryName();
        String title = container.hopper.hasCustomInventoryName() ? name : I18n.format(name);
        fontRendererObj.drawString(title, TEXT_X, TITLE_Y, TEXT_COLOR);
        fontRendererObj.drawString(I18n.format("container.inventory"), TEXT_X, INVENTORY_TITLE_Y, TEXT_COLOR);
    }
}
