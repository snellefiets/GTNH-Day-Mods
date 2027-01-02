package com.snellefiets.dayblocklabels.client;

import java.nio.FloatBuffer;

import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import com.snellefiets.dayblocklabels.label.BlockFace;
import com.snellefiets.dayblocklabels.label.Label;
import com.snellefiets.dayblocklabels.label.LabelLayout;
import com.snellefiets.dayblocklabels.label.TileLabel;

/** Draws the lines and items of all labels in one block space. */
public final class LabelRenderer extends TileEntitySpecialRenderer {

    /** The line sticks out this far, in pixels. */
    private static final float LINE_OFFSET = 0.5F;
    /** The item lies this far in front of the face, in pixels. Less than that flickers from a distance. */
    private static final float ITEM_OFFSET = 0.25F;

    private final FloatBuffer matrix = BufferUtils.createFloatBuffer(16);
    private final FaceMemory faces = new FaceMemory();
    private final FlatItemRenderer itemRenderer = new FlatItemRenderer();

    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
        if (!(te instanceof TileLabel tile)) return;
        World world = te.getWorldObj();
        long now = world.getTotalWorldTime();
        boolean started = false;
        for (int side = 0; side < BlockFace.SIDES; side++) {
            Label label = tile.label(side);
            if (label == null) continue;
            BlockFace face = faces.get(label, now, () -> tile.face(label));
            int[] out = face.out;
            // The block behind it, seen from the eye
            double bx = x - out[0];
            double by = y - out[1];
            double bz = z - out[2];
            double inFront = face
                .n(ActiveRenderInfo.objectX - bx, ActiveRenderInfo.objectY - by, ActiveRenderInfo.objectZ - bz);
            if (inFront <= 0) continue;
            LabelLayout layout = label.layout(face);
            ChunkPosition behind = tile.blockBehind(side);
            boolean covered = ChestLid
                .covers(world, behind.chunkPosX, behind.chunkPosY, behind.chunkPosZ, side, face, layout);
            if (covered) continue;

            if (!started) {
                started = true;
                GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_LIGHTING_BIT | GL11.GL_COLOR_BUFFER_BIT);
                int light = world.getLightBrightnessForSkyBlocks(te.xCoord, te.yCoord, te.zCoord, 0);
                OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, light % 65536, light / 65536);
            }
            renderLabel(label, face, layout, bx, by, bz);
        }
        if (started) {
            GL11.glPopAttrib();
            GL11.glColor4f(1, 1, 1, 1);
        }
    }

    /**
     * A label with everything that belongs to it.
     *
     * @param bx block it lies on
     */
    void renderLabel(Label label, BlockFace face, LabelLayout layout, double bx, double by, double bz) {
        GL11.glPushMatrix();
        GL11.glTranslated(bx + face.corner[0], by + face.corner[1], bz + face.corner[2]);
        ontoFace(face);
        rotate(layout);
        drawLine(layout, label.wood(), face);
        for (int i = 0; i < label.items()
            .size(); i++) {
            GL11.glPushMatrix();
            GL11.glTranslated(layout.itemX(i), layout.thickness, ITEM_OFFSET);
            itemRenderer.draw(label.item(i), (float) layout.itemSize);
            GL11.glPopMatrix();
        }
        GL11.glPopMatrix();
    }

    /** From here on x counts to the right, y up and z out of the block, in pixels. */
    private void ontoFace(BlockFace f) {
        matrix.clear();
        for (int[] axis : new int[][] { f.right, f.up, f.out }) {
            for (int i = 0; i < 3; i++) matrix.put(axis[i] / 16F);
            matrix.put(0);
        }
        matrix.put(0)
            .put(0)
            .put(0)
            .put(1);
        matrix.flip();
        GL11.glMultMatrix(matrix);
    }

    /** From here on the origin is at the left end of the line, and the label looks unrotated. */
    private static void rotate(LabelLayout layout) {
        GL11.glTranslated(layout.whole.x + layout.whole.width / 2, layout.whole.y + layout.whole.height / 2, 0);
        GL11.glRotatef(-90 * layout.rotation, 0, 0, 1);
        GL11.glTranslated(-layout.length / 2, -layout.thickness / 2, 0);
    }

    // region Line

    private void drawLine(LabelLayout layout, int woodType, BlockFace f) {
        bindTexture(TextureMap.locationBlocksTexture);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_BLEND);
        IIcon wood = Blocks.planks.getIcon(0, woodType);
        // Where the strip points after rotating decides how bright its sides are
        int[] right = f.right;
        int[] up = f.up;
        for (int i = 0; i < layout.rotation; i++) {
            int[] old = right;
            right = opposite(up);
            up = old;
        }
        float x0 = 0;
        float x1 = (float) layout.length;
        float y0 = 0;
        float y1 = (float) LabelLayout.LINE;
        float v = LINE_OFFSET;
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        drawSide(wood, f.out, x0, y0, v, x1, y0, v, x1, y1, v, x0, y1, v);
        drawSide(wood, up, x0, y1, v, x1, y1, v, x1, y1, 0, x0, y1, 0);
        drawSide(wood, opposite(up), x0, y0, 0, x1, y0, 0, x1, y0, v, x0, y0, v);
        drawSide(wood, right, x1, y0, v, x1, y0, 0, x1, y1, 0, x1, y1, v);
        drawSide(wood, opposite(right), x0, y0, 0, x0, y0, v, x0, y1, v, x0, y1, 0);
        t.draw();
    }

    private static int[] opposite(int[] direction) {
        return new int[] { -direction[0], -direction[1], -direction[2] };
    }

    /**
     * One side of the strip.
     *
     * @param direction it points there
     * @param p         x, y and z of its four corners
     */
    private static void drawSide(IIcon icon, int[] direction, float... p) {
        Tessellator t = Tessellator.instance;
        float brightness = brightness(direction);
        t.setColorOpaque_F(brightness, brightness, brightness);
        // A strip of the plank, one pixel high
        double length = Math.min(16, Math.max(1, Math.abs(p[3] - p[0]) + Math.abs(p[5] - p[2])));
        double u0 = icon.getMinU();
        double u1 = icon.getInterpolatedU(length);
        double v0 = icon.getInterpolatedV(2);
        double v1 = icon.getInterpolatedV(1);
        t.addVertexWithUV(p[0], p[1], p[2], u0, v0);
        t.addVertexWithUV(p[3], p[4], p[5], u1, v0);
        t.addVertexWithUV(p[6], p[7], p[8], u1, v1);
        t.addVertexWithUV(p[9], p[10], p[11], u0, v1);
    }

    /** As bright as the side of a block that points there. */
    private static float brightness(int[] direction) {
        if (direction[1] > 0) return 1;
        if (direction[1] < 0) return 0.5F;
        return direction[2] == 0 ? 0.6F : 0.8F;
    }

    // endregion
}
