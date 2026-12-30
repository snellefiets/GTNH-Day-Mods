package com.snellefiets.daydiningtable.client;

import java.util.BitSet;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.snellefiets.daydiningtable.food.Chooser;
import com.snellefiets.daydiningtable.food.MealState;
import com.snellefiets.daydiningtable.food.Menu;
import com.snellefiets.daydiningtable.food.SameFood;
import com.snellefiets.daydiningtable.network.MealStatus;
import com.snellefiets.daydiningtable.table.TileDiningTable;
import com.snellefiets.daydiningtable.window.TableContainer;

/** The window of the dining table. It looks like the one of a chest, with the strip for eating in between. */
public final class TableWindow extends GuiContainer {

    /** The chest picture of Minecraft: 3 of 6 rows at the top, the inventory at the bottom. */
    private static final ResourceLocation CHEST = new ResourceLocation("textures/gui/container/generic_54.png");
    private static final int CHEST_INVENTORY_Y = 126;
    private static final int INVENTORY_HEIGHT = 96;
    /** A piece of frame in the same picture without slots and corners, the strip is made of it. */
    private static final int EMPTY_Y = CHEST_INVENTORY_Y;
    private static final int EMPTY_HEIGHT = 12;

    private static final int TEXT_X = 8;
    private static final int TITLE_Y = 6;
    private static final int INVENTORY_TITLE_Y = 2;
    private static final int TEXT_COLOR = 0x404040;
    private static final int BUTTON_X = 7;
    private static final int TOOLTIP_WIDTH = 170;
    /** Lies half transparent over everything that gives nothing right now. */
    private static final int GRAY = 0x90000000;

    /** Every frame would be too expensive, Spice of Life calculates its formula each time. */
    private static final int CHECK_TICKS = 10;

    private final TableContainer container;
    private final EatingStrip strip;
    private GuiButton button;
    private HabitButtons habitButtons;

    private MealStatus shown;
    private int ticks;
    /** Slots whose food gives nothing right now. */
    private final BitSet useless = new BitSet();

    public TableWindow(TableContainer container) {
        super(container);
        this.container = container;
        shown = container.status;
        strip = new EatingStrip(Minecraft.getMinecraft(), itemRender, shown);
        ySize = TableContainer.STRIP_TOP + TableContainer.STRIP_HEIGHT + INVENTORY_HEIGHT;
    }

    @Override
    public void initGui() {
        super.initGui();
        button = new GuiButton(
            TableContainer.EAT,
            guiLeft + BUTTON_X,
            guiTop + EatingStrip.TOP,
            EatingStrip.BUTTON_WIDTH,
            EatingStrip.BUTTON_HEIGHT,
            "");
        buttonList.add(button);
        habitButtons = new HabitButtons(container, guiLeft + BUTTON_X, guiTop + EatingStrip.HABITS_TOP);
        buttonList.addAll(habitButtons.all);
        updateLabel();
        checkFood();
    }

    @Override
    protected void actionPerformed(GuiButton pressed) {
        int number = pressed == button && isEating() ? TableContainer.STOP : pressed.id;
        mc.playerController.sendEnchantPacket(container.windowId, number);
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        ticks++;
        strip.tick();
        boolean changed = shown != container.status;
        if (changed) {
            shown = container.status;
            strip.show(shown);
            updateLabel();
        }
        if (changed || ticks % CHECK_TICKS == 0) checkFood();
    }

    private boolean isEating() {
        return shown.state == MealState.EATING;
    }

    private void updateLabel() {
        button.displayString = I18n.format(isEating() ? "daydiningtable.stop" : "daydiningtable.eat");
    }

    private void checkFood() {
        useless.clear();
        for (int index = 0; index < TileDiningTable.SLOTS; index++) {
            ItemStack stack = container.getSlot(index)
                .getStack();
            if (stack != null && !helps(stack)) useless.set(index);
        }
    }

    private boolean helps(ItemStack food) {
        return !SameFood.isAnyOf(food, shown.ineffective) && Chooser.helps(Menu.points(food, mc.thePlayer));
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager()
            .bindTexture(CHEST);
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, TableContainer.STRIP_TOP);
        int stripY = guiTop + TableContainer.STRIP_TOP;
        for (int y = 0; y < TableContainer.STRIP_HEIGHT; y += EMPTY_HEIGHT) {
            int partHeight = Math.min(EMPTY_HEIGHT, TableContainer.STRIP_HEIGHT - y);
            drawTexturedModalRect(guiLeft, stripY + y, 0, EMPTY_Y, xSize, partHeight);
        }
        int inventoryY = stripY + TableContainer.STRIP_HEIGHT;
        drawTexturedModalRect(guiLeft, inventoryY, 0, CHEST_INVENTORY_Y, xSize, INVENTORY_HEIGHT);
        strip.drawBar(guiLeft, guiTop, partialTicks);
    }

    /** Here the top left of the window counts as 0, only the mouse still comes from the edge of the screen. */
    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        grayOut();
        int inventoryTitleY = ySize - INVENTORY_HEIGHT + INVENTORY_TITLE_Y;
        fontRendererObj.drawString(I18n.format(TileDiningTable.NAME), TEXT_X, TITLE_Y, TEXT_COLOR);
        fontRendererObj.drawString(I18n.format("container.inventory"), TEXT_X, inventoryTitleY, TEXT_COLOR);
        strip.draw();
        int x = mouseX - guiLeft;
        int y = mouseY - guiTop;
        ItemStack hovered = strip.itemAt(x, y);
        if (hovered != null) renderToolTip(hovered, x, y);
        String explanation = habitButtons.explanationAt(mouseX, mouseY);
        if (explanation != null) {
            func_146283_a(fontRendererObj.listFormattedStringToWidth(explanation, TOOLTIP_WIDTH), x, y);
        }
    }

    private void grayOut() {
        for (int index = useless.nextSetBit(0); index >= 0; index = useless.nextSetBit(index + 1)) {
            Slot slot = container.getSlot(index);
            if (!slot.getHasStack()) continue;
            int x = slot.xDisplayPosition;
            int y = slot.yDisplayPosition;
            drawRect(x, y, x + ItemIcon.SIZE, y + ItemIcon.SIZE, GRAY);
        }
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
