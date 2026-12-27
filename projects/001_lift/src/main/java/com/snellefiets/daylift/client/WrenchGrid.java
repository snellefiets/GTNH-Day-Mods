package com.snellefiets.daylift.client;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.common.util.ForgeDirection;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

import com.snellefiets.daylib.api.Wrench;
import com.snellefiets.daylift.rail.BlockTrackPart;
import com.snellefiets.daylift.track.RailEnd;
import com.snellefiets.daylift.track.WrenchRotation;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import gregtech.common.config.Client;

/**
 * The grid of nine fields when you look at a rail with the wrench. GregTech does not draw it on blocks of other mods.
 * Crosses show what applies right now: the center for the front, the margins for the run direction.
 */
public final class WrenchGrid {

    /** From the center of the block to its side, plus a tiny bit so that the lines do not flicker. */
    private static final double SIDE = 0.502;
    private static final double BORDER = 0.5;
    /** From the center to the inner lines. */
    private static final double INNER = BORDER - WrenchRotation.MARGIN;
    /** The line width from the config of GregTech applies to this screen height. */
    private static final float SCREEN_HEIGHT = 1080F;

    /** The center of the block, seen from the camera. */
    private double centerX;
    private double centerY;
    private double centerZ;
    private ForgeDirection side = ForgeDirection.UP;

    @SubscribeEvent
    public void draw(DrawBlockHighlightEvent event) {
        MovingObjectPosition target = event.target;
        if (target.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return;
        World world = event.player.worldObj;
        Block block = world.getBlock(target.blockX, target.blockY, target.blockZ);
        boolean isTurnable = block instanceof BlockTrackPart part && part.isTurnable();
        if (!isTurnable || !Wrench.isWrench(event.currentItem)) return;
        event.setCanceled(true);
        rememberCenter(target, event.player, event.partialTicks);
        side = ForgeDirection.getOrientation(target.sideHit);
        int meta = world.getBlockMetadata(target.blockX, target.blockY, target.blockZ);
        drawLines(((BlockTrackPart) block).type.ends(meta));
    }

    private void rememberCenter(MovingObjectPosition target, EntityPlayer player, float partialTick) {
        centerX = target.blockX + 0.5 - player.lastTickPosX - (player.posX - player.lastTickPosX) * partialTick;
        centerY = target.blockY + 0.5 - player.lastTickPosY - (player.posY - player.lastTickPosY) * partialTick;
        centerZ = target.blockZ + 0.5 - player.lastTickPosZ - (player.posZ - player.lastTickPosZ) * partialTick;
    }

    private void drawLines(List<RailEnd> ends) {
        GL11.glPushMatrix();
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        // With shaders another program is still running here that does not know lines
        int program = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        GL20.glUseProgram(0);
        GL11.glLineWidth(Client.blockoverlay.lineWidth * Minecraft.getMinecraft().displayHeight / SCREEN_HEIGHT);
        Tessellator.instance.startDrawing(GL11.GL_LINES);
        Tessellator.instance.setColorRGBA(
            Client.blockoverlay.red,
            Client.blockoverlay.green,
            Client.blockoverlay.blue,
            Client.blockoverlay.alpha);
        grid();
        crosses(ends);
        Tessellator.instance.draw();
        GL20.glUseProgram(program);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glPopMatrix();
    }

    private void grid() {
        for (ForgeDirection towards : ForgeDirection.VALID_DIRECTIONS) {
            if (towards == side || towards == side.getOpposite()) continue;
            Margin margin = new Margin(towards);
            margin.line(SIDE, INNER);
            // The frame around the whole block, as usual
            margin.line(SIDE, SIDE);
            margin.line(-SIDE, SIDE);
            margin.vertex(-SIDE, SIDE, SIDE);
            margin.vertex(SIDE, SIDE, SIDE);
        }
    }

    private void crosses(List<RailEnd> ends) {
        boolean isCenterDrawn = false;
        for (RailEnd end : ends) {
            if (end.face != side) continue;
            Margin margin = new Margin(end.direction);
            margin.cross(INNER, BORDER);
            if (!isCenterDrawn) margin.cross(-INNER, INNER);
            isCenterDrawn = true;
        }
    }

    /** One of the four margins of the clicked side. */
    private final class Margin {

        private final ForgeDirection towards;
        private final ForgeDirection across;

        Margin(ForgeDirection towards) {
            this.towards = towards;
            across = towards.getRotation(side);
        }

        /** Along the margin across the whole block. */
        void line(double depth, double distance) {
            vertex(depth, distance, -SIDE);
            vertex(depth, distance, SIDE);
        }

        /** In the field that reaches from one line to the other. */
        void cross(double from, double to) {
            vertex(SIDE, from, -INNER);
            vertex(SIDE, to, INNER);
            vertex(SIDE, from, INNER);
            vertex(SIDE, to, -INNER);
        }

        /**
         * All measured from the center of the block.
         *
         * @param depth    towards the clicked side
         * @param distance towards the margin
         * @param width    along the margin
         */
        void vertex(double depth, double distance, double width) {
            Tessellator.instance.addVertex(
                centerX + side.offsetX * depth + towards.offsetX * distance + across.offsetX * width,
                centerY + side.offsetY * depth + towards.offsetY * distance + across.offsetY * width,
                centerZ + side.offsetZ * depth + towards.offsetZ * distance + across.offsetZ * width);
        }
    }
}
