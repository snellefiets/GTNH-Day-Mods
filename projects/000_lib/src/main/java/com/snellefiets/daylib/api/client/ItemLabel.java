package com.snellefiets.daylib.api.client;

import java.util.function.Function;
import java.util.function.Predicate;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * A short text on the picture of an item in the inventory, for example how full it is. It stands at the same place and
 * in the same size as the percentages on worn tools. Those come from DuraDisplay, which hides all bars, so a bar would
 * never be seen in the pack. In the hand and on the ground the item looks as always.
 */
@SideOnly(Side.CLIENT)
public final class ItemLabel implements IItemRenderer {

    private static final int ICON = 16;
    private static final int COLOR = 0x55FFFF;
    private static final int OUTLINE = 0x000000;
    private static final int MARK_BACKGROUND = 0x4455FFFF;
    private static final int MARK_FRAME = 0xFF55FFFF;
    /** The mark is drawn at half size, so that its frame is as thin as a line of the text. */
    private static final int MARK_SIZE = 2 * ICON;

    private final RenderItem icons = new RenderItem();
    private final Function<ItemStack, String> text;
    private final Predicate<ItemStack> isFull;

    private ItemLabel(Function<ItemStack, String> text, Predicate<ItemStack> isFull) {
        this.text = text;
        this.isFull = isFull;
    }

    /**
     * Only call it from a client proxy, once per item.
     *
     * @param text what stands on this stack, {@code null} for nothing. It is asked whenever the item is drawn
     */
    public static void register(Item item, Function<ItemStack, String> text) {
        register(item, text, stack -> false);
    }

    /**
     * The same, and a full one stands out: behind its picture lies a thin frame with a soft background.
     *
     * @param isFull is asked like the text, but only if there is one
     */
    public static void register(Item item, Function<ItemStack, String> text, Predicate<ItemStack> isFull) {
        MinecraftForgeClient.registerItemRenderer(item, new ItemLabel(text, isFull));
    }

    /** Without a text Minecraft draws the item itself. */
    @Override
    public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
        return type == ItemRenderType.INVENTORY && text.apply(stack) != null;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
        return false;
    }

    /** Forge has already moved everything to the slot, bound the item textures and switched the lighting off. */
    @Override
    public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
        boolean blending = GL11.glIsEnabled(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        if (isFull.test(stack)) {
            drawMark();
        }
        Item item = stack.getItem();
        int layers = item.getRenderPasses(stack.getItemDamage());
        for (int layer = 0; layer < layers; layer++) {
            icons.renderIcon(0, 0, item.getIcon(stack, layer), ICON, ICON);
        }
        write(text.apply(stack));
        GL11.glColor4f(1, 1, 1, 1);
        if (!blending) {
            GL11.glDisable(GL11.GL_BLEND);
        }
    }

    private static void drawMark() {
        GL11.glPushMatrix();
        GL11.glScalef(0.5F, 0.5F, 1);
        Gui.drawRect(0, 0, MARK_SIZE, MARK_SIZE, MARK_BACKGROUND);
        Gui.drawRect(0, 0, MARK_SIZE, 1, MARK_FRAME);
        Gui.drawRect(0, MARK_SIZE - 1, MARK_SIZE, MARK_SIZE, MARK_FRAME);
        Gui.drawRect(0, 1, 1, MARK_SIZE - 1, MARK_FRAME);
        Gui.drawRect(MARK_SIZE - 1, 1, MARK_SIZE, MARK_SIZE - 1, MARK_FRAME);
        GL11.glPopMatrix();
        // drawRect leaves its color and switches the blending off
        GL11.glColor4f(1, 1, 1, 1);
        GL11.glEnable(GL11.GL_BLEND);
    }

    /** Half size, at the bottom in the middle, with an outline, so that it can be read on any picture. */
    private static void write(String text) {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        GL11.glPushMatrix();
        GL11.glTranslatef(0, 0, 1);
        GL11.glScalef(0.5F, 0.5F, 1);
        int x = ICON + 1 - font.getStringWidth(text) / 2;
        int y = 2 * ICON - 10;
        font.drawString(text, x + 1, y, OUTLINE);
        font.drawString(text, x - 1, y, OUTLINE);
        font.drawString(text, x, y + 1, OUTLINE);
        font.drawString(text, x, y - 1, OUTLINE);
        font.drawString(text, x, y, COLOR);
        GL11.glPopMatrix();
    }
}
