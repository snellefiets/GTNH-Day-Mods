package com.snellefiets.dayblocklabels.client;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

import com.snellefiets.dayblocklabels.label.Label;
import com.snellefiets.dayblocklabels.window.LabelSetting;

/** The buttons for position, size, rotation and wood. The ones that are set right now have a green border. */
final class SettingButtons {

    private static final int LEFT = 8;
    private static final int SIZE_Y = 48;
    private static final int ROTATE_X = 56;
    private static final int ROTATE_WIDTH = 44;
    private static final int POSITION_Y = 75;
    private static final int WOOD_X = 78;
    private static final int WOOD_Y = 105;
    private static final int BUTTON_SIZE = FlatButton.HEIGHT;
    private static final int SPACING = 15;

    /** Gives {@code null} once the label is gone. */
    private final Supplier<Label> label;

    SettingButtons(Supplier<Label> label) {
        this.label = label;
    }

    /** @param left corner of the window on the screen */
    List<FlatButton> create(int left, int top) {
        List<FlatButton> buttons = new ArrayList<>();
        for (int i = 0; i < Label.POSITIONS; i++) {
            int x = left + LEFT + i % 3 * SPACING;
            int y = top + POSITION_Y + i / 3 * SPACING;
            buttons.add(textButton(LabelSetting.POSITION.button(i), x, y, "").selectedIf(isSet(Label::position, i)));
        }
        for (int i = 0; i < Label.SIZES; i++) {
            String size = I18n.format("gui.dayblocklabels.size." + "sml".charAt(i));
            int x = left + LEFT + i * SPACING;
            buttons
                .add(textButton(LabelSetting.SIZE.button(i), x, top + SIZE_Y, size).selectedIf(isSet(Label::size, i)));
        }
        buttons.add(
            new FlatButton(
                LabelSetting.ROTATION.button(0),
                left + ROTATE_X,
                top + SIZE_Y,
                ROTATE_WIDTH,
                this::rotation));
        for (int i = 0; i < Label.WOOD_TYPES; i++) buttons.add(woodButton(i, left, top));
        return buttons;
    }

    private static FlatButton textButton(int id, int x, int y, String text) {
        return new FlatButton(id, x, y, BUTTON_SIZE, () -> text);
    }

    private FlatButton woodButton(int wood, int left, int top) {
        int x = left + WOOD_X + wood * SPACING;
        String name = new ItemStack(Blocks.planks, 1, wood).getDisplayName();
        return new FlatButton(
            LabelSetting.WOOD.button(wood),
            x,
            top + WOOD_Y,
            BUTTON_SIZE,
            Blocks.planks.getIcon(0, wood)).selectedIf(isSet(Label::wood, wood))
                .explainedBy(name);
    }

    private BooleanSupplier isSet(ToIntFunction<Label> setting, int value) {
        return () -> {
            Label current = label.get();
            return current != null && setting.applyAsInt(current) == value;
        };
    }

    private String rotation() {
        Label current = label.get();
        return current == null ? "" : current.rotation() * 90 + "\u00B0";
    }

    /** Counts from the corner of the window. */
    static void drawCaptions(FontRenderer font) {
        Caption.draw(font, "position", LEFT, POSITION_Y);
        Caption.draw(font, "size", LEFT, SIZE_Y);
        Caption.draw(font, "rotate", ROTATE_X, SIZE_Y);
        Caption.draw(font, "wood", WOOD_X, WOOD_Y);
    }
}
