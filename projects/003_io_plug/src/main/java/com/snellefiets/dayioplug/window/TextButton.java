package com.snellefiets.dayioplug.window;

import java.util.function.Supplier;

import org.jetbrains.annotations.NotNull;

import com.cleanroommc.modularui.api.widget.Interactable;
import com.cleanroommc.modularui.drawable.GuiDraw;
import com.cleanroommc.modularui.drawable.UITexture;
import com.cleanroommc.modularui.drawable.text.TextRenderer;
import com.cleanroommc.modularui.screen.viewport.GuiContext;
import com.cleanroommc.modularui.screen.viewport.ModularGuiContext;
import com.cleanroommc.modularui.theme.WidgetTheme;
import com.cleanroommc.modularui.theme.WidgetThemeEntry;
import com.cleanroommc.modularui.utils.Alignment;
import com.cleanroommc.modularui.widget.Widget;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** A button with text. Its state comes fresh from the WindowState with every frame. */
final class TextButton extends Widget<TextButton> implements Interactable {

    enum State {

        SELECTABLE("button", 0xFF23262A, false),
        SELECTED("button_selected", 0xFFF8FAFB, true),
        LOCKED("button_locked", 0xFF8A9299, false);

        /** This makes a selectable button lighter while the mouse is over it. */
        private static final int HIGHLIGHT = 0x40FFFFFF;

        private final UITexture picture;
        private final int textColor;
        private final boolean shadow;

        State(String picture, int textColor, boolean shadow) {
            this.picture = PlugWindow.box(picture);
            this.textColor = textColor;
            this.shadow = shadow;
        }

        @SideOnly(Side.CLIENT)
        void draw(GuiContext context, WidgetTheme theme, int x, int y, int width, int height, String text, float scale,
            boolean hovered) {
            picture.draw(context, x, y, width, height, theme);
            if (hovered && this == SELECTABLE) GuiDraw.drawRect(x + 1, y + 1, width - 2, height - 2, HIGHLIGHT);
            TextRenderer renderer = TextRenderer.SHARED;
            renderer.setSimulate(false);
            renderer.setColor(textColor);
            renderer.setShadow(shadow);
            renderer.setScale(scale);
            renderer.setPos(x, y);
            renderer.setAlignment(Alignment.Center, width, height);
            renderer.draw(text);
        }
    }

    private final Supplier<String> text;
    private final Supplier<State> state;
    private final Runnable onClick;

    TextButton(Supplier<String> text, Supplier<State> state, Runnable onClick) {
        this.text = text;
        this.state = state;
        this.onClick = onClick;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void draw(ModularGuiContext context, WidgetThemeEntry<?> theme) {
        state.get()
            .draw(context, theme.getTheme(), 0, 0, getArea().width, getArea().height, text.get(), 1.0F, isHovering());
    }

    @Override
    public @NotNull Result onMousePressed(int mouseButton) {
        if (mouseButton != 0 || state.get() == State.LOCKED) return Result.IGNORE;
        Interactable.playButtonClickSound();
        onClick.run();
        return Result.SUCCESS;
    }
}
