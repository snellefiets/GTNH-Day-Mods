package com.snellefiets.dayhopperplus.client;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

import org.lwjgl.opengl.GL11;

import com.snellefiets.dayhopperplus.hopper.BlockHopperPlus;
import com.snellefiets.dayhopperplus.hopper.Shape;
import com.snellefiets.dayhopperplus.hopper.Sides;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.client.registry.RenderingRegistry;

/** Draws the Hoppy from the boxes of {@link Shape}, in the world and as an item. */
public final class HopperRenderer implements ISimpleBlockRenderingHandler {

    private final int renderId;

    private HopperRenderer(int renderId) {
        this.renderId = renderId;
    }

    public static void register() {
        int renderId = RenderingRegistry.getNextAvailableRenderId();
        BlockHopperPlus.renderType = renderId;
        RenderingRegistry.registerBlockHandler(new HopperRenderer(renderId));
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId,
        RenderBlocks renderer) {
        Sides sides = BlockHopperPlus.sidesAt(world, x, y, z);
        for (double[] box : Shape.visibleBoxes(sides.input.ordinal(), sides.output.ordinal())) {
            setBounds(renderer, box);
            renderer.renderStandardBlock(block, x, y, z);
        }
        // While the block is being broken, the picture with the cracks is already set here, it has to stay
        if (!renderer.hasOverrideBlockTexture()) {
            drawFloorAndRim((BlockHopperPlus) block, x, y, z, sides, renderer);
        }
        renderer.setRenderBounds(0, 0, 0, 1, 1, 1);
        return true;
    }

    private static void drawFloorAndRim(BlockHopperPlus block, int x, int y, int z, Sides sides,
        RenderBlocks renderer) {
        renderer.setOverrideBlockTexture(block.inside());
        setBounds(renderer, Shape.floor(sides.input.ordinal()));
        renderer.renderStandardBlock(block, x, y, z);
        renderer.setOverrideBlockTexture(block.rim());
        setBounds(renderer, Shape.rim(sides.output.ordinal()));
        renderer.renderStandardBlock(block, x, y, z);
        renderer.clearOverrideBlockTexture();
    }

    /** As an item it stands there like a hopper: opening at the top, spout at the bottom. */
    @Override
    public void renderInventoryBlock(Block block, int meta, int modelId, RenderBlocks renderer) {
        int input = ForgeDirection.UP.ordinal();
        int output = ForgeDirection.DOWN.ordinal();
        BlockHopperPlus hopperBlock = (BlockHopperPlus) block;
        GL11.glPushMatrix();
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        for (double[] box : Shape.visibleBoxes(input, output)) {
            drawBox(block, renderer, box, block.getIcon(0, 0));
        }
        drawBox(block, renderer, Shape.floor(input), hopperBlock.inside());
        drawBox(block, renderer, Shape.rim(output), hopperBlock.rim());
        GL11.glPopMatrix();
        renderer.setRenderBounds(0, 0, 0, 1, 1, 1);
    }

    private static void drawBox(Block block, RenderBlocks renderer, double[] box, IIcon sprite) {
        setBounds(renderer, box);
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setNormal(0, -1, 0);
        renderer.renderFaceYNeg(block, 0, 0, 0, sprite);
        tessellator.setNormal(0, 1, 0);
        renderer.renderFaceYPos(block, 0, 0, 0, sprite);
        tessellator.setNormal(0, 0, -1);
        renderer.renderFaceZNeg(block, 0, 0, 0, sprite);
        tessellator.setNormal(0, 0, 1);
        renderer.renderFaceZPos(block, 0, 0, 0, sprite);
        tessellator.setNormal(-1, 0, 0);
        renderer.renderFaceXNeg(block, 0, 0, 0, sprite);
        tessellator.setNormal(1, 0, 0);
        renderer.renderFaceXPos(block, 0, 0, 0, sprite);
        tessellator.draw();
    }

    private static void setBounds(RenderBlocks renderer, double[] box) {
        renderer.setRenderBounds(box[0], box[1], box[2], box[3], box[4], box[5]);
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return true;
    }

    @Override
    public int getRenderId() {
        return renderId;
    }
}
