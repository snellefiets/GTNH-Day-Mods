package com.snellefiets.daywaterflows.client;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;

import org.lwjgl.input.Keyboard;

import com.snellefiets.daywaterflows.DayWaterFlows;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;
import com.snellefiets.daywaterflows.flow.WorldFlowSettings;
import com.snellefiets.daywaterflows.flow.WorldFlowState;

/**
 * What should flow in a single world. It comes at the first opening, once more when the mod has learned something that
 * changes the world, and on request in the world selection.
 */
public final class WorldFlowScreen extends GuiScreen {

    private static final int WIDTH = 200;
    private static final int HEIGHT = 20;
    private static final int SPACING = 24;
    private static final int TEXT_WIDTH = 300;
    /** Title and question stand this far above the first button, so that one never starts higher than this. */
    private static final int TITLE_ABOVE = 46;
    private static final int LOWEST_TOP = 56;
    private static final int TITLE_HEIGHT = 14;
    private static final int GAP = 8;
    private static final int DONE = 100;
    private static final int CANCEL = 101;
    private static final int WHITE = 0xFFFFFF;
    private static final int GRAY = 0xA0A0A0;
    private static final String NEWS = "news";

    /** A button with two positions. */
    private static final class Row {

        final SwitchText text;
        final Predicate<WorldFlowSettings> isOn;
        final UnaryOperator<WorldFlowSettings> toggle;

        Row(SwitchText text, Predicate<WorldFlowSettings> isOn, UnaryOperator<WorldFlowSettings> toggle) {
            this.text = text;
            this.isOn = isOn;
            this.toggle = toggle;
        }

        String label(WorldFlowSettings current) {
            return text.name + ": " + (isOn.test(current) ? text.on : text.off);
        }
    }

    /** This is where it goes back to afterwards, {@code null} is the game. */
    private final GuiScreen parent;
    private final String worldName;
    /** Below the title, the name of a text. */
    private final String message;
    private final Consumer<WorldFlowSettings> onDone;
    private final List<Row> rows = new ArrayList<>();
    private Runnable onCancel = () -> {};
    private WorldFlowSettings current = WorldFlowSettings.preset();
    private int top;

    private WorldFlowScreen(GuiScreen parent, String worldName, String message, Consumer<WorldFlowSettings> onDone) {
        this.parent = parent;
        this.worldName = worldName;
        this.message = message;
        this.onDone = onDone;
        rows.add(
            new Row(
                SwitchText.mainSwitch(),
                settings -> !settings.paused,
                settings -> settings.withMainSwitch(!settings.paused)));
        for (FlowingLiquid liquid : FlowingLiquids.all()) {
            rows.add(
                new Row(
                    SwitchText.of(liquid),
                    settings -> settings.flows(liquid),
                    settings -> settings.with(liquid, !settings.flows(liquid))));
        }
        rows.add(
            new Row(
                SwitchText.sealing(),
                settings -> settings.reseal,
                settings -> settings.withResealing(!settings.reseal)));
    }

    /** The question in a world in which nobody has chosen yet. The world is already open behind it. */
    static WorldFlowScreen question(String worldName, Consumer<WorldFlowSettings> onDone, Runnable onLater) {
        WorldFlowScreen screen = new WorldFlowScreen(null, worldName, "question", onDone);
        screen.onCancel = onLater;
        return screen;
    }

    /** In a world in which somebody has chosen before water could seep. Until the answer everything else goes on. */
    static WorldFlowScreen news(String worldName, WorldFlowSettings initial, Consumer<WorldFlowSettings> onDone,
        Runnable onLater) {
        WorldFlowScreen screen = new WorldFlowScreen(null, worldName, NEWS, onDone);
        screen.current = initial;
        screen.onCancel = onLater;
        return screen;
    }

    /** From the world selection, before the world is opened. */
    static WorldFlowScreen beforehand(GuiScreen worldList, String worldName, WorldFlowState state,
        Consumer<WorldFlowSettings> onDone) {
        String message = state.isNewToSeeping() ? NEWS : "beforehand";
        WorldFlowScreen screen = new WorldFlowScreen(worldList, worldName, message, onDone);
        if (state.settings() != null) {
            screen.current = state.settings();
        }
        return screen;
    }

    private boolean isQuestion() {
        return parent == null;
    }

    static String text(String name, Object... values) {
        return I18n.format(DayWaterFlows.MOD_ID + ".world." + name, values);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        int left = (width - WIDTH) / 2;
        top = Math.max(LOWEST_TOP, (height - (rows.size() + 1) * SPACING) / 2);
        buttonList.clear();
        for (int i = 0; i < rows.size(); i++) {
            buttonList.add(
                new GuiButton(
                    i,
                    left,
                    top + i * SPACING,
                    WIDTH,
                    HEIGHT,
                    rows.get(i)
                        .label(current)));
        }
        int bottom = top + rows.size() * SPACING + GAP;
        int half = WIDTH / 2 - 2;
        buttonList.add(new GuiButton(DONE, left, bottom, half, HEIGHT, I18n.format("gui.done")));
        buttonList.add(
            new GuiButton(
                CANCEL,
                left + WIDTH - half,
                bottom,
                half,
                HEIGHT,
                isQuestion() ? text("later") : I18n.format("gui.cancel")));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == DONE) {
            onDone.accept(current);
            close();
        } else if (button.id == CANCEL) {
            cancel();
        } else {
            Row row = rows.get(button.id);
            current = row.toggle.apply(current);
            button.displayString = row.label(current);
        }
    }

    @Override
    protected void keyTyped(char character, int keyCode) {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            cancel();
        }
    }

    private void cancel() {
        onCancel.run();
        close();
    }

    private void close() {
        // An error while saving may already have opened another screen
        if (mc.currentScreen == this) {
            mc.displayGuiScreen(parent);
            if (parent == null) {
                mc.setIngameFocus();
            }
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        int y = top - TITLE_ABOVE;
        drawCenteredString(fontRendererObj, text("title", worldName), width / 2, y, WHITE);
        y += TITLE_HEIGHT;
        for (String line : (List<String>) fontRendererObj.listFormattedStringToWidth(text(message), TEXT_WIDTH)) {
            drawCenteredString(fontRendererObj, line, width / 2, y, GRAY);
            y += fontRendererObj.FONT_HEIGHT + 1;
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
        for (int i = 0; i < rows.size(); i++) {
            if (((GuiButton) buttonList.get(i)).func_146115_a()) {
                func_146283_a(fontRendererObj.listFormattedStringToWidth(rows.get(i).text.help, WIDTH), mouseX, mouseY);
            }
        }
    }
}
