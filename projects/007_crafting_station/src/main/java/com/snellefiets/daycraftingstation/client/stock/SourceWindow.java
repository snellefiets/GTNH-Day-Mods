package com.snellefiets.daycraftingstation.client.stock;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;

import org.jetbrains.annotations.Nullable;

/** The window with the items the player can use. Recipes and books only lie in front of it. */
public final class SourceWindow {

    /** A screen that lies in front of a window. */
    private static final class Front {

        final Class<?> type;
        final Function<GuiScreen, GuiContainer> behind;

        Front(Class<?> type, Function<GuiScreen, GuiContainer> behind) {
            this.type = type;
            this.behind = behind;
        }
    }

    private static final List<Front> FRONTS = new ArrayList<>();

    private SourceWindow() {}

    /** @param behind gives the window behind such a screen, or null if there is none */
    public static <T> void lookBehind(Class<T> type, Function<T, GuiContainer> behind) {
        FRONTS.add(new Front(type, screen -> behind.apply(type.cast(screen))));
    }

    /** null = there is only the inventory. */
    @Nullable
    static GuiContainer of(@Nullable GuiScreen screen) {
        for (Front front : FRONTS) if (front.type.isInstance(screen)) return front.behind.apply(screen);
        return screen instanceof GuiContainer window ? window : null;
    }
}
