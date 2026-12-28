package com.snellefiets.daylib.glass.client;

import java.util.List;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.ChunkCoordinates;

import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import com.snellefiets.daylib.api.Inspection;

/** The whole report about one block. It stays up to date while it is open. */
final class ReportScreen extends GuiScreen {

    private static final int WIDTH = 260;
    private static final int MARGIN = 8;
    private static final int PIXELS_PER_NOTCH = 20;
    private static final int BAR_WIDTH = 2;
    private static final int BEHIND = 0x60000000;
    private static final int BAR = 0xFF8A7A5A;

    private final GlassPainter painter = new GlassPainter();
    private final ChunkCoordinates target;
    private final GlassLook look;
    private final Scroll scroll = new Scroll();

    ReportScreen(ChunkCoordinates target, GlassLook look) {
        this.target = target;
        this.look = look;
    }

    /** Otherwise nothing would change any more while reading. */
    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    /** Harvested or wilted meanwhile: then there is nothing left to report. */
    @Override
    public void updateScreen() {
        look.lookAt(target);
        if (look.isNothingThere()) mc.displayGuiScreen(null);
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        scroll.move(-Integer.signum(Mouse.getEventDWheel()) * PIXELS_PER_NOTCH);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        List<Inspection> seen = look.seen();
        if (seen.isEmpty()) return;
        int border = 2 * GlassPainter.PADDING;
        int frameWidth = Math.min(WIDTH, width - 2 * MARGIN);
        int pageWidth = frameWidth - border;
        Page page = Page.report(seen, new GameLetters(fontRendererObj), pageWidth);
        int visible = Math.min(page.height(), height - 2 * MARGIN - border);
        scroll.fit(page.height(), visible);
        int left = (width - frameWidth) / 2;
        int top = (height - visible - border) / 2;

        drawRect(0, 0, width, height, BEHIND);
        painter.frame(left, top, frameWidth, visible + border);
        int pageTop = top + GlassPainter.PADDING;
        cutOff(left, pageTop, frameWidth, visible);
        painter.page(page, left + GlassPainter.PADDING, pageTop - scroll.offset());
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        if (scroll.isNeeded()) drawBar(left + frameWidth - BAR_WIDTH - 2, pageTop);
    }

    /** Nothing is drawn outside of this area. */
    private void cutOff(int left, int top, int areaWidth, int areaHeight) {
        int scale = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight).getScaleFactor();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(
            left * scale,
            mc.displayHeight - (top + areaHeight) * scale,
            areaWidth * scale,
            areaHeight * scale);
    }

    private void drawBar(int x, int top) {
        drawRect(x, top + scroll.barStart(), x + BAR_WIDTH, top + scroll.barEnd(), BAR);
    }
}
