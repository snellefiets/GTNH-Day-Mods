package com.snellefiets.daydiningtable.client;

import java.util.Locale;
import java.util.function.BooleanSupplier;

import net.minecraft.client.resources.I18n;

import cpw.mods.fml.client.config.GuiButtonExt;

/** One of several choices. It looks pressed as long as it is the chosen one. */
final class ChoiceButton extends GuiButtonExt {

    static final int HEIGHT = 12;

    private static final String KEY = "daydiningtable.habit.";
    private static final int PRESSED_LOOK = 0;
    private static final int PRESSED_COLOR = 0x80FF20;
    private static final int NORMAL_COLOR = 0;

    private final String key;
    private final BooleanSupplier chosen;

    ChoiceButton(int id, Enum<?> choice, int width, BooleanSupplier chosen) {
        super(id, 0, 0, width, HEIGHT, "");
        this.key = KEY + choice.name()
            .toLowerCase(Locale.ROOT);
        this.chosen = chosen;
        displayString = I18n.format(key);
    }

    /** Minecraft asks for this right before drawing, and picks the look by the number. */
    @Override
    public int getHoverState(boolean hovered) {
        boolean pressed = chosen.getAsBoolean();
        packedFGColour = pressed ? PRESSED_COLOR : NORMAL_COLOR;
        return pressed ? PRESSED_LOOK : super.getHoverState(hovered);
    }

    String explanation() {
        return I18n.format(key + ".tooltip");
    }
}
