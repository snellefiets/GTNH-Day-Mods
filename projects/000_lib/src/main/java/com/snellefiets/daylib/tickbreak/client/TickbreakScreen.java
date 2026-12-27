package com.snellefiets.daylib.tickbreak.client;

import java.util.function.Supplier;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;

import org.lwjgl.opengl.GL11;

import com.snellefiets.daylib.tickbreak.TickbreakProgress;

/** The window during a Tickbreak: picture, text, bar and numbers. It cannot be closed. */
public final class TickbreakScreen extends GuiScreen {

    private static final int IMAGE_WIDTH = 256;
    private static final int IMAGE_HEIGHT = 128;
    private static final int BAR_WIDTH = 200;
    private static final int BAR_HEIGHT = 7;
    private static final int PADDING = 10;
    private static final int LINE = 14;
    private static final int WINDOW_WIDTH = IMAGE_WIDTH + 2 * PADDING;
    private static final int WINDOW_HEIGHT = PADDING + LINE
        + IMAGE_HEIGHT
        + PADDING
        + LINE
        + BAR_HEIGHT
        + PADDING
        + LINE;

    private static final int BEHIND = 0xA0000000;
    private static final int FRAME = 0xFF5A5148;
    private static final int GROUND = 0xF01B1814;
    private static final int BAR_FRAME = 0xFF000000;
    private static final int BAR_EMPTY = 0xFF3A342D;
    private static final int BAR_FULL = 0xFF55AAFF;
    private static final int BAR_LIGHT = 0xFF9BD0FF;
    private static final int TITLE = 0xFFFF55;
    private static final int TEXT = 0xFFFFFF;
    private static final int NUMBERS = 0xBBBBBB;

    /** Even if everything is done at once, the bar takes this long. */
    private static final double SECONDS_FOR_FULL_BAR = 0.8;
    /** If the game stutters, the bar takes a rest instead of jumping. */
    private static final double LONGEST_FRAME = 0.05;

    private final Supplier<TickbreakProgress> source;
    private final GuiScreen previous;

    private TickbreakProgress shown;
    private double filled;
    private long lastFrame = System.nanoTime();

    /** @param previous what was open before and comes back afterwards, or {@code null} */
    TickbreakScreen(Supplier<TickbreakProgress> source, GuiScreen previous) {
        this.source = source;
        this.previous = previous;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        advance();
        drawRect(0, 0, width, height, BEHIND);
        int left = (width - WINDOW_WIDTH) / 2;
        int top = (height - WINDOW_HEIGHT) / 2;
        drawRect(left - 1, top - 1, left + WINDOW_WIDTH + 1, top + WINDOW_HEIGHT + 1, FRAME);
        drawRect(left, top, left + WINDOW_WIDTH, top + WINDOW_HEIGHT, GROUND);

        int y = top + PADDING;
        drawCenteredString(fontRendererObj, I18n.format("daylib.tickbreak.name"), width / 2, y - 2, TITLE);
        y += LINE;
        drawImage(left + PADDING, y);
        y += IMAGE_HEIGHT + PADDING;
        drawCenteredString(fontRendererObj, I18n.format(shown.text), width / 2, y, TEXT);
        y += LINE;
        drawBar((width - BAR_WIDTH) / 2, y);
        y += BAR_HEIGHT + PADDING / 2;
        if (shown.total > 0) {
            String numbers = I18n.format(shown.countText, Math.round(filled * shown.total), shown.total);
            drawCenteredString(fontRendererObj, numbers, width / 2, y, NUMBERS);
        }
    }

    /** The bar follows the work, but never jumps. */
    private void advance() {
        TickbreakProgress progress = source.get();
        long now = System.nanoTime();
        if (!progress.isSameTask(shown)) filled = 0;
        shown = progress;
        double target = progress.total > 0 ? Math.min(1, (double) progress.done / progress.total) : 0;
        double seconds = Math.min((now - lastFrame) / 1e9, LONGEST_FRAME);
        double most = filled + seconds / SECONDS_FOR_FULL_BAR;
        filled = Math.max(filled, Math.min(target, most));
        lastFrame = now;
    }

    private void drawImage(int x, int y) {
        mc.getTextureManager()
            .bindTexture(shown.image);
        GL11.glColor4f(1, 1, 1, 1);
        GL11.glEnable(GL11.GL_BLEND);
        func_146110_a(x, y, 0, 0, IMAGE_WIDTH, IMAGE_HEIGHT, IMAGE_WIDTH, IMAGE_HEIGHT);
    }

    private void drawBar(int x, int y) {
        int end = x + (int) Math.round(filled * BAR_WIDTH);
        drawRect(x - 1, y - 1, x + BAR_WIDTH + 1, y + BAR_HEIGHT + 1, BAR_FRAME);
        drawRect(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, BAR_EMPTY);
        drawRect(x, y, end, y + BAR_HEIGHT, BAR_FULL);
        drawRect(x, y, end, y + 1, BAR_LIGHT);
    }

    /** This is what stops the game if there is only one player. */
    @Override
    public boolean doesGuiPauseGame() {
        return true;
    }

    @Override
    public void handleMouseInput() {}

    /** Only the keys for screenshots and full screen work. Escape does nothing. */
    @Override
    public void handleKeyboardInput() {
        mc.func_152348_aa();
    }

    /**
     * Somebody else opened another window, for example because the connection was lost. The old one is gone then too.
     */
    @Override
    public void onGuiClosed() {
        if (previous != null) previous.onGuiClosed();
    }
}
