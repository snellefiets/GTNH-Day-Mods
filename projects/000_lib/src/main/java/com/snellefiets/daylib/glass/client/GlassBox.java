package com.snellefiets.daylib.glass.client;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ChunkCoordinates;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import org.lwjgl.opengl.GL11;

import com.snellefiets.daylib.api.Inspection;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** The small box to the right of the crosshair. */
public final class GlassBox {

    private static final int BESIDE_CROSSHAIR = 14;
    private static final int MARGIN = 4;

    private final Minecraft mc = Minecraft.getMinecraft();
    private final GlassPainter painter = new GlassPainter();
    private final GlassLook look;

    public GlassBox(GlassLook look) {
        this.look = look;
    }

    @SubscribeEvent
    public void draw(RenderGameOverlayEvent.Post event) {
        // An open report asks by itself
        if (event.type != RenderGameOverlayEvent.ElementType.ALL || mc.currentScreen != null) return;
        ChunkCoordinates target = GlassTarget.find(mc);
        if (target == null) {
            look.lookAway();
            return;
        }
        look.lookAt(target);
        List<Inspection> seen = look.seen();
        if (!seen.isEmpty()) draw(seen, event.resolution.getScaledWidth(), event.resolution.getScaledHeight());
    }

    private void draw(List<Inspection> seen, int screenWidth, int screenHeight) {
        int left = screenWidth / 2 + BESIDE_CROSSHAIR;
        int border = 2 * GlassPainter.PADDING;
        Page page = Page.brief(seen, new GameLetters(mc.fontRenderer), screenWidth - MARGIN - border - left);
        int height = page.height() + border;
        int top = Math.max(MARGIN, (screenHeight - height) / 2);
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        painter.frame(left, top, page.width() + border, height);
        painter.page(page, left + GlassPainter.PADDING, top + GlassPainter.PADDING);
        GL11.glPopAttrib();
        GL11.glColor4f(1, 1, 1, 1);
    }
}
