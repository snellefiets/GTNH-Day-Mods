package com.snellefiets.dayblocklabels.client;

import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import com.snellefiets.dayblocklabels.label.InscriptionChange;
import com.snellefiets.dayblocklabels.label.Label;
import com.snellefiets.dayblocklabels.network.ItemChoiceMessage;
import com.snellefiets.dayblocklabels.network.Network;
import com.snellefiets.dayblocklabels.window.LabelContainer;

/** The window of a label. It always shows what the label holds right now and changes nothing itself. */
public final class LabelWindow extends GuiContainer {

    private static final int LEFT = 8;
    private static final int ITEMS_Y = 17;
    private static final int PREVIEW_X = 104;
    private static final int PREVIEW_Y = 17;
    // The bar that unfolds the inscription. These two buttons never reach the server under their number
    private static final int NAMING = -1;
    private static final int CLEAR = -2;
    private static final int NAMING_Y = 123;
    private static final int NAMING_WIDTH = 160;
    private static final int CLEAR_WIDTH = 40;

    /** Without the inscription. */
    private static final int SHORT_HEIGHT = LabelContainer.TOP_HEIGHT + WindowFrame.INVENTORY_HEIGHT;
    /** Far enough outside of every screen. */
    private static final int OUT_OF_SIGHT = 10_000;
    private static final int PREVIEW_BACKGROUND = 0xFF303030;

    private final LabelContainer container;
    private final WindowFrame frame = new WindowFrame();
    private final SettingButtons settings;
    private final Preview preview = new Preview();
    private final ItemSlots itemSlots = new ItemSlots(LEFT, ITEMS_Y);
    private final InscriptionAccess inscription;
    private boolean open;
    /** {@code null} as long as the section is folded up. */
    private InscriptionPanel panel;

    public LabelWindow(LabelContainer container) {
        super(container);
        this.container = container;
        settings = new SettingButtons(container::label);
        inscription = new InscriptionAccess(container);
        open = !inscription.current()
            .isEmpty();
    }

    /** Also runs again when the section unfolds or folds up, or when the screen changes. */
    @Override
    public void initGui() {
        if (panel != null) panel.stopTyping();
        boolean longer = open && height >= SHORT_HEIGHT + InscriptionPanel.HEIGHT;
        ySize = longer ? SHORT_HEIGHT + InscriptionPanel.HEIGHT : SHORT_HEIGHT;
        int unfoldedBy = open ? OUT_OF_SIGHT : 0;
        container.moveInventory(longer ? InscriptionPanel.HEIGHT : unfoldedBy);
        super.initGui();
        int panelTop = guiTop + LabelContainer.TOP_HEIGHT;
        panel = open ? new InscriptionPanel(fontRendererObj, guiLeft, panelTop, inscription) : null;
        buttonList.addAll(settings.create(guiLeft, guiTop));
        addNaming();
    }

    private void addNaming() {
        String title = (open ? "\u25BC " : "\u25B6 ") + I18n.format("gui.dayblocklabels.naming");
        addButton(NAMING, LEFT, open ? NAMING_WIDTH - CLEAR_WIDTH - 1 : NAMING_WIDTH, title);
        if (!open) return;
        String clear = I18n.format("gui.dayblocklabels.clear");
        addButton(CLEAR, LEFT + NAMING_WIDTH - CLEAR_WIDTH, CLEAR_WIDTH, clear);
    }

    private void addButton(int id, int x, int width, String text) {
        buttonList.add(new FlatButton(id, guiLeft + x, guiTop + NAMING_Y, width, () -> text));
    }

    @Override
    protected void actionPerformed(GuiButton pressed) {
        if (pressed.id == NAMING) {
            unfold(!open);
        } else if (pressed.id == CLEAR) {
            inscription.request(InscriptionChange.CLEAR, "");
            unfold(false);
        } else {
            mc.playerController.sendEnchantPacket(container.windowId, pressed.id);
        }
    }

    // region Inscription

    private void unfold(boolean unfolded) {
        open = unfolded;
        setWorldAndResolution(mc, width, height);
    }

    @Override
    protected void keyTyped(char character, int code) {
        if (panel != null && code == Keyboard.KEY_ESCAPE) {
            panel.stopTyping();
        } else if (panel != null && panel.key(character, code)) {
            return;
        }
        super.keyTyped(character, code);
    }

    @Override
    public void handleMouseInput() {
        int wheel = Mouse.getEventDWheel();
        int mouseX = Mouse.getEventX() * width / mc.displayWidth;
        int mouseY = height - Mouse.getEventY() * height / mc.displayHeight - 1;
        if (wheel != 0 && panel != null && panel.scroll(mouseX, mouseY, -Integer.signum(wheel))) return;
        super.handleMouseInput();
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        if (panel != null) panel.tick();
    }

    @Override
    public void onGuiClosed() {
        super.onGuiClosed();
        if (panel != null) panel.stopTyping();
    }

    // endregion
    // region Items

    /** @return which of the three item slots is there, otherwise -1 */
    int slotAt(int mouseX, int mouseY) {
        return itemSlots.at(mouseX - guiLeft, mouseY - guiTop);
    }

    /** @param item {@code null} removes the item */
    void choose(int slot, ItemStack item) {
        Network.CHANNEL.sendToServer(new ItemChoiceMessage(container.windowId, slot, item));
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (panel != null) panel.click(mouseX, mouseY);
        int slot = slotAt(mouseX, mouseY);
        ItemStack carried = mc.thePlayer.inventory.getItemStack();
        if (slot >= 0 && mouseButton == 1) {
            choose(slot, null);
        } else if (slot >= 0 && mouseButton == 0 && carried != null) {
            choose(slot, carried);
        } else {
            // NEI also looks there to see whether it is dropping an item right now
            super.mouseClicked(mouseX, mouseY, mouseButton);
        }
    }

    // endregion
    // region Drawing

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        int bottomHeight = isInventoryVisible() ? WindowFrame.INVENTORY_HEIGHT : WindowFrame.BORDER_HEIGHT;
        frame.draw(guiLeft, guiTop, ySize, bottomHeight);
        itemSlots.drawBackground(guiLeft, guiTop);
        int x = guiLeft + PREVIEW_X;
        int y = guiTop + PREVIEW_Y;
        drawRect(x - 1, y - 1, x + Preview.SIZE + 1, y + Preview.SIZE + 1, FlatButton.FRAME);
        drawRect(x, y, x + Preview.SIZE, y + Preview.SIZE, PREVIEW_BACKGROUND);
        preview.draw(container, x, y, partialTicks);
        if (panel != null) panel.draw(mouseX, mouseY);
    }

    /** On a small screen the open section lies over it. */
    private boolean isInventoryVisible() {
        return panel == null || ySize > SHORT_HEIGHT;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        SettingButtons.drawCaptions(fontRendererObj);
        Caption.draw(fontRendererObj, "items", LEFT, ITEMS_Y);
        Caption.draw(fontRendererObj, "preview", PREVIEW_X, PREVIEW_Y);
        if (isInventoryVisible()) {
            int top = ySize - WindowFrame.INVENTORY_HEIGHT + 3;
            fontRendererObj.drawString(I18n.format("container.inventory"), LEFT, top, FlatButton.TEXT_COLOR);
        }

        Label label = container.label();
        if (label == null) return;
        int hovered = slotAt(mouseX, mouseY);
        itemSlots.drawItems(mc, itemRender, label, hovered);
        drawTooltip(label.item(hovered), mouseX, mouseY);
    }

    private void drawTooltip(ItemStack item, int mouseX, int mouseY) {
        if (mc.thePlayer.inventory.getItemStack() == null) {
            if (item != null) renderToolTip(item, mouseX - guiLeft, mouseY - guiTop);
            for (Object button : buttonList) {
                String text = button instanceof FlatButton flat ? flat.hoverText() : null;
                if (text != null) drawCreativeTabHoveringText(text, mouseX - guiLeft, mouseY - guiTop);
            }
            if (panel != null) {
                List<String> word = panel.tooltip(mouseX, mouseY);
                drawHoveringText(word, mouseX - guiLeft, mouseY - guiTop, fontRendererObj);
            }
        }
        GL11.glDisable(GL11.GL_LIGHTING);
    }

    // endregion
}
