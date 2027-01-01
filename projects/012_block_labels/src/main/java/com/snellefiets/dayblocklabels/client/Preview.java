package com.snellefiets.dayblocklabels.client;

import java.lang.reflect.Field;
import java.nio.FloatBuffer;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraftforge.client.ForgeHooksClient;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.snellefiets.dayblocklabels.DayBlockLabels;
import com.snellefiets.dayblocklabels.label.BlockFace;
import com.snellefiets.dayblocklabels.label.Label;
import com.snellefiets.dayblocklabels.label.TileLabel;
import com.snellefiets.dayblocklabels.window.LabelContainer;

import cpw.mods.fml.relauncher.ReflectionHelper;

/**
 * Shows the real block in the window with a label on it, exactly from the front. It is drawn with the same calls as
 * in the world, because chests and many machines have no picture that could simply be painted.
 */
final class Preview {

    /** A whole block is this wide and high, and no more than that is visible: four pixels for each one on the block. */
    static final int SIZE = 64;
    /**
     * The center of the block lies this far in front of the window. Any further and it would be in front of the item
     * on the mouse.
     */
    private static final float Z_OFFSET = 60;

    /**
     * Blocks like those of Carpenter's Blocks ask Forge which render pass of the world is running and draw nothing
     * otherwise. This is the only way to set it, Forge itself only does so while building a chunk.
     */
    private static final Field WORLD_RENDER_PASS = findWorldRenderPass();

    private final FloatBuffer matrix = BufferUtils.createFloatBuffer(16);
    /** What cannot be drawn is missing from then on. The next window tries it again. */
    private final Set<Block> broken = new HashSet<>();

    /** @param x top left corner on the screen */
    void draw(LabelContainer container, int x, int y, float partialTicks) {
        Label label = container.label();
        if (label == null) return;
        TileLabel tile = container.tile;
        World world = tile.getWorldObj();
        BlockFace face = tile.face(label);
        ChunkPosition behind = tile.blockBehind(label.side);

        GL11.glPushAttrib(
            GL11.GL_ENABLE_BIT | GL11.GL_LIGHTING_BIT
                | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_DEPTH_BUFFER_BIT
                | GL11.GL_SCISSOR_BIT);
        clip(x, y);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glPushMatrix();
        GL11.glTranslatef(x + SIZE / 2F, y + SIZE / 2F, Z_OFFSET);
        GL11.glScalef(SIZE, -SIZE, SIZE);
        // Before rotating, so that the light falls the same way on every side
        RenderHelper.enableStandardItemLighting();
        turnToFront(face);
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);

        // Some blocks leave something switched on, for example the fog, and then the label would be white
        GL11.glPushAttrib(
            GL11.GL_ENABLE_BIT | GL11.GL_LIGHTING_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        drawBlock(world, behind.chunkPosX, behind.chunkPosY, behind.chunkPosZ, partialTicks);
        GL11.glPopAttrib();
        GL11.glColor4f(1, 1, 1, 1);
        if (TileEntityRendererDispatcher.instance.getSpecialRenderer(tile) instanceof LabelRenderer renderer) {
            renderer.renderLabel(label, face, label.layout(face), 0, 0, 0);
        }

        GL11.glPopMatrix();
        RenderHelper.disableStandardItemLighting();
        GL11.glPopAttrib();
        GL11.glColor4f(1, 1, 1, 1);
    }

    /** Here OpenGL counts in real pixels and from the bottom. */
    private static void clip(int x, int y) {
        Minecraft mc = Minecraft.getMinecraft();
        int scale = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight).getScaleFactor();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(x * scale, mc.displayHeight - (y + SIZE) * scale, SIZE * scale, SIZE * scale);
    }

    /** Turns the block so that you stand in front of this face. */
    private void turnToFront(BlockFace f) {
        matrix.clear();
        for (int i = 0; i < 3; i++) {
            matrix.put(f.right[i])
                .put(f.up[i])
                .put(f.out[i])
                .put(0);
        }
        matrix.put(0)
            .put(0)
            .put(0)
            .put(1);
        matrix.flip();
        GL11.glMultMatrix(matrix);
    }

    private void drawBlock(World world, int x, int y, int z, float partialTicks) {
        Block block = world.getBlock(x, y, z);
        if (broken.contains(block)) return;
        DrawingState start = new DrawingState();
        int before = ForgeHooksClient.getWorldRenderPass();
        try {
            TileEntity te = modelOf(world.getTileEntity(x, y, z));
            for (int pass = 0; pass < 2; pass++) {
                ForgeHooksClient.setRenderPass(pass);
                setWorldRenderPass(pass);
                if (block.canRenderInPass(pass)) drawCube(world, block, x, y, z);
                if (te != null && te.shouldRenderInPass(pass)) {
                    GL11.glEnable(GL11.GL_LIGHTING);
                    GL11.glColor4f(1, 1, 1, 1);
                    TileEntityRendererDispatcher.instance
                        .renderTileEntityAt(te, te.xCoord - x, te.yCoord - y, te.zCoord - z, partialTicks);
                }
            }
        } catch (RuntimeException | LinkageError error) {
            broken.add(block);
            DrawingFaults.report("block " + Block.blockRegistry.getNameForObject(block), error);
            start.restore();
        } finally {
            Tessellator.instance.setTranslation(0, 0, 0);
            ForgeHooksClient.setRenderPass(-1);
            setWorldRenderPass(before);
        }
    }

    private static Field findWorldRenderPass() {
        try {
            return ReflectionHelper.findField(ForgeHooksClient.class, "worldRenderPass");
        } catch (ReflectionHelper.UnableToFindFieldException error) {
            DayBlockLabels.LOG.warn("Some blocks are missing in the preview", error);
            return null;
        }
    }

    private static void setWorldRenderPass(int pass) {
        if (WORLD_RENDER_PASS == null) return;
        try {
            WORLD_RENDER_PASS.setInt(null, pass);
        } catch (IllegalAccessException error) {
            throw new IllegalStateException(error);
        }
    }

    private static void drawCube(World world, Block block, int x, int y, int z) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(TextureMap.locationBlocksTexture);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GL11.glShadeModel(GL11.GL_SMOOTH);
        GL11.glColor4f(1, 1, 1, 1);
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.setTranslation(-x, -y, -z);
        new RenderBlocks(world).renderBlockByRenderType(block, x, y, z);
        t.draw();
        t.setTranslation(0, 0, 0);
        GL11.glShadeModel(GL11.GL_FLAT);
    }

    /** A double chest is drawn as a whole by one of its two halves. */
    private static TileEntity modelOf(TileEntity te) {
        if (te instanceof TileEntityChest chest) {
            if (chest.adjacentChestXNeg != null) return chest.adjacentChestXNeg;
            if (chest.adjacentChestZNeg != null) return chest.adjacentChestZNeg;
        }
        return te;
    }
}
