package com.snellefiets.dayblocklabels.client;

import java.nio.FloatBuffer;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.ForgeHooksClient;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/**
 * Draws an item the way it looks in the inventory, only flat on a face.
 * <p>
 * It is flattened in the projection and not on the item itself. Otherwise all sides of a block would point to the
 * front afterwards and be equally bright.
 */
final class FlatItemRenderer {

    /** This is how flat it gets. In the inventory a block is about 20 units deep. */
    private static final float FLATTENING = 0.01F;
    private static final ResourceLocation GLINT = new ResourceLocation("textures/misc/enchanted_item_glint.png");

    private final RenderItem renderer = new RenderItem();
    private final RenderBlocks renderBlocks = new RenderBlocks();
    private final FloatBuffer matrix = BufferUtils.createFloatBuffer(16);
    private final Set<String> broken = new HashSet<>();

    /**
     * Expects x to the right, y up, z towards the viewer and the origin at the top left corner.
     *
     * @param size edge length
     */
    void draw(ItemStack stack, float size) {
        String name = broken.isEmpty() ? null : name(stack);
        if (name != null && broken.contains(name)) return;
        TextureManager textures = Minecraft.getMinecraft()
            .getTextureManager();

        GL11.glPushMatrix();
        // As in the inventory: 16 units wide, y down
        float s = size / 16;
        GL11.glScalef(s, -s, s);
        flatten();
        GL11.glColor4f(1, 1, 1, 1);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
        GL11.glPolygonOffset(-1, -1);
        RenderHelper.enableGUIStandardItemLighting();
        DrawingState start = new DrawingState();
        try {
            if (!ForgeHooksClient.renderInventoryItem(renderBlocks, textures, stack, true, 0, 0, 0)) {
                if (isBlock(stack)) {
                    renderer.renderItemIntoGUI(Minecraft.getMinecraft().fontRenderer, textures, stack, 0, 0, true);
                } else drawIcon(stack, textures);
            }
        } catch (RuntimeException | LinkageError error) {
            broken.add(name(stack));
            DrawingFaults.report("item " + name(stack), error);
            start.restore();
        }
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPopMatrix();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPolygonOffset(0, 0);
        GL11.glPopMatrix();
    }

    /** Presses everything onto the plane z = 0 of the current matrix: there, flatten and back. */
    private void flatten() {
        matrix.clear();
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, matrix);
        float[] a = new float[16];
        matrix.get(a);
        // Point on the plane and its direction, seen from the eye
        float l = (float) Math.sqrt(a[8] * a[8] + a[9] * a[9] + a[10] * a[10]);
        float[] n = { a[8] / l, a[9] / l, a[10] / l };
        float distance = n[0] * a[12] + n[1] * a[13] + n[2] * a[14];
        float k = 1 - FLATTENING;
        // p - k * n * (n * p - distance), column by column
        matrix.clear();
        for (int column = 0; column < 3; column++) {
            for (int row = 0; row < 3; row++) {
                matrix.put((column == row ? 1 : 0) - k * n[row] * n[column]);
            }
            matrix.put(0);
        }
        for (int row = 0; row < 3; row++) matrix.put(k * n[row] * distance);
        matrix.put(1);
        matrix.flip();
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPushMatrix();
        GL11.glMultMatrix(matrix);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
    }

    private static boolean isBlock(ItemStack stack) {
        return stack.getItemSpriteNumber() == 0 && RenderBlocks.renderItemIn3d(
            Block.getBlockFromItem(stack.getItem())
                .getRenderType());
    }

    /**
     * An ordinary picture, also one made of several layers. With layers Minecraft itself first paints a larger
     * invisible square, which would cover other labels here.
     */
    private static void drawIcon(ItemStack stack, TextureManager textures) {
        Item item = stack.getItem();
        boolean layered = item.requiresMultipleRenderPasses();
        ResourceLocation sheet = layered ? sheetOfLayers(item)
            : textures.getResourceLocation(stack.getItemSpriteNumber());
        int count = layered ? item.getRenderPasses(stack.getItemDamage()) : 1;
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_BLEND);
        for (int i = 0; i < count; i++) {
            IIcon icon = layered ? item.getIcon(stack, i) : stack.getIconIndex();
            if (icon == null) continue;
            textures.bindTexture(sheet);
            OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
            int color = item.getColorFromItemStack(stack, i);
            GL11.glColor4f((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F, 1);
            Tessellator t = Tessellator.instance;
            t.startDrawingQuads();
            t.addVertexWithUV(0, 16, 0, icon.getMinU(), icon.getMaxV());
            t.addVertexWithUV(16, 16, 0, icon.getMaxU(), icon.getMaxV());
            t.addVertexWithUV(16, 0, 0, icon.getMaxU(), icon.getMinV());
            t.addVertexWithUV(0, 0, 0, icon.getMinU(), icon.getMinV());
            t.draw();
            if (stack.hasEffect(i)) drawGlint(textures);
        }
        GL11.glColor4f(1, 1, 1, 1);
    }

    private static ResourceLocation sheetOfLayers(Item item) {
        return item.getSpriteNumber() == 0 ? TextureMap.locationBlocksTexture : TextureMap.locationItemsTexture;
    }

    /** As in the inventory, but only on the item itself: only what is exactly as far away counts. */
    private static void drawGlint(TextureManager textures) {
        GL11.glDepthFunc(GL11.GL_EQUAL);
        GL11.glDepthMask(false);
        textures.bindTexture(GLINT);
        OpenGlHelper.glBlendFunc(GL11.GL_DST_COLOR, GL11.GL_ONE, 0, 0);
        GL11.glColor4f(0.5F, 0.25F, 0.8F, 1);
        Tessellator t = Tessellator.instance;
        for (int i = 0; i < 2; i++) {
            int duration = 3000 + i * 1873;
            float u = Minecraft.getSystemTime() % duration / (float) duration;
            float slant = i < 1 ? 4 : -1;
            float e = 16 / 256F;
            t.startDrawingQuads();
            t.addVertexWithUV(0, 16, 0, u + e * slant, e);
            t.addVertexWithUV(16, 16, 0, u + e + e * slant, e);
            t.addVertexWithUV(16, 0, 0, u + e, 0);
            t.addVertexWithUV(0, 0, 0, u, 0);
            t.draw();
        }
        GL11.glDepthMask(true);
        GL11.glDepthFunc(GL11.GL_LEQUAL);
    }

    private static String name(ItemStack stack) {
        return Item.itemRegistry.getNameForObject(stack.getItem()) + ":" + stack.getItemDamage();
    }
}
