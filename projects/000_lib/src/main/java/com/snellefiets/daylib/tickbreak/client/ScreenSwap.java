package com.snellefiets.daylib.tickbreak.client;

import java.util.function.Supplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.settings.KeyBinding;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import com.snellefiets.daylib.tickbreak.TickbreakProgress;

/**
 * Puts our window in the place of the open one and later puts the old one back. Opening a window the usual way closes
 * the old one, and then the item at the mouse pointer falls to the ground.
 */
final class ScreenSwap {

    private final Minecraft mc = Minecraft.getMinecraft();
    private TickbreakScreen screen;
    private GuiScreen previous;

    boolean isCovering() {
        return screen != null;
    }

    void cover(Supplier<TickbreakProgress> progress) {
        previous = mc.currentScreen;
        if (previous == null) mc.setIngameNotInFocus();
        screen = new TickbreakScreen(progress, previous);
        mc.currentScreen = screen;
        ScaledResolution size = size();
        screen.setWorldAndResolution(mc, size.getScaledWidth(), size.getScaledHeight());
    }

    void uncover() {
        TickbreakScreen ours = screen;
        GuiScreen old = previous;
        screen = null;
        previous = null;
        // Otherwise somebody else has opened a window meanwhile, that one stays
        if (mc.currentScreen != ours) return;
        mc.currentScreen = old;
        if (old == null) backToTheGame();
        else fitToWindow(old);
    }

    private void backToTheGame() {
        mc.setIngameFocus();
        if (!mc.inGameHasFocus) return;
        for (Object each : mc.gameSettings.keyBindings) {
            int code = ((KeyBinding) each).getKeyCode();
            if (code != 0 && isDown(code)) KeyBinding.setKeyBindState(code, true);
        }
        GameInternals.allowMining(mc);
    }

    /** Mouse buttons have negative numbers. */
    private static boolean isDown(int code) {
        return code > 0 ? Keyboard.isKeyDown(code) : Mouse.isButtonDown(code + 100);
    }

    private void fitToWindow(GuiScreen old) {
        ScaledResolution size = size();
        if (old.width != size.getScaledWidth() || old.height != size.getScaledHeight()) {
            old.setWorldAndResolution(mc, size.getScaledWidth(), size.getScaledHeight());
        }
    }

    private ScaledResolution size() {
        return new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
    }
}
