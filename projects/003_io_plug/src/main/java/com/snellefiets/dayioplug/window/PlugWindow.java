package com.snellefiets.dayioplug.window;

import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumChatFormatting;

import com.cleanroommc.modularui.api.ISyncedAction;
import com.cleanroommc.modularui.api.drawable.IDrawable;
import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.drawable.DynamicDrawable;
import com.cleanroommc.modularui.drawable.FluidDrawable;
import com.cleanroommc.modularui.drawable.ItemDrawable;
import com.cleanroommc.modularui.drawable.UITexture;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.utils.Alignment;
import com.cleanroommc.modularui.value.sync.GenericSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widget.Widget;
import com.cleanroommc.modularui.widget.sizer.Unit;
import com.cleanroommc.modularui.widgets.ScrollingTextWidget;
import com.cleanroommc.modularui.widgets.TextWidget;
import com.snellefiets.dayioplug.DayIoPlug;
import com.snellefiets.dayioplug.DayIoPlugBlocks;
import com.snellefiets.dayioplug.device.Content;
import com.snellefiets.dayioplug.device.Device;
import com.snellefiets.dayioplug.device.Mode;
import com.snellefiets.dayioplug.plug.TileIoPlug;

/**
 * The window on right-click. The server builds it too and sends its state as long as it is open. Only the clicks go
 * back, and the server checks whether the chosen thing exists.
 */
public final class PlugWindow {

    private static final int WIDTH = 176;
    /** Every row of number buttons is added to this. */
    private static final int HEIGHT = 127;
    private static final int MARGIN = 7;
    private static final int INNER_WIDTH = WIDTH - 2 * MARGIN;

    private static final int BUTTON_WIDTH = 80;
    private static final int BUTTON_HEIGHT = 18;
    private static final int RIGHT = MARGIN + INNER_WIDTH - BUTTON_WIDTH;

    /** Everything moves down by this much if there are furnaces to choose from. */
    private static final int FURNACE_ROW = 21;
    /** More furnaces cannot share one brick: one in every corner around it, below and above. */
    private static final int MAX_FURNACES = 8;
    private static final int GAP = 2;

    /** The "All" button is to the right of "Slot". */
    private static final int ALL_WIDTH = 32;
    private static final int ALL_HEIGHT = 15;

    // The rows from top to bottom
    private static final int TITLE_Y = 8;
    private static final int NAME_Y = 20;
    private static final int FURNACES_Y = 34;
    private static final int CONTENT_Y = 34;
    private static final int MODE_Y = 55;
    private static final int ALL_Y = 77;
    private static final int LABEL_Y = 82;
    private static final int NUMBERS_Y = 94;

    private static final int DISPLAY_HEIGHT = 20;
    private static final int LINE_HEIGHT = 9;

    private static final int TEXT_COLOR = 0xFF23262A;
    private static final int MUTED_COLOR = 0xFF525961;
    private static final int DISPLAY_TEXT_COLOR = 0xFFF8FAFB;

    private static final UITexture FRAME = box("window");
    private static final UITexture DISPLAY = box("display");

    private final PanelSyncManager sync;
    private final GenericSyncValue<WindowState, ?> value;

    // Only on the client, put together anew with every new state
    private WindowState state = WindowState.EMPTY;
    private WindowTexts texts = new WindowTexts(state);
    private String name = "";
    private String contents = "";
    private IDrawable picture = IDrawable.EMPTY;

    private PlugWindow(TileIoPlug plug, PanelSyncManager sync) {
        this.sync = sync;
        value = GenericSyncValue.builder(WindowState.class)
            .getter(() -> sync.isClient() ? state : WindowState.of(plug))
            .deserializer(WindowState::read)
            .serializer((buffer, updated) -> updated.write(buffer))
            .equals(WindowState::isSame)
            .copyImmutable()
            .build();
        sync.syncValue("state", value);
        onServer("content", buffer -> plug.chooseContent(buffer.readBoolean() ? Content.FLUID : Content.ITEMS));
        onServer("mode", buffer -> plug.chooseMode(buffer.readBoolean() ? Mode.OUTPUT : Mode.INPUT));
        onServer("number", buffer -> plug.chooseNumber(buffer.readInt()));
        onServer("all", buffer -> plug.chooseAll());
        onServer("furnace", buffer -> plug.chooseFurnace(buffer.readInt()));
    }

    /** What a click triggers. The client only sends it, only the server carries it out. */
    private void onServer(String name, ISyncedAction action) {
        sync.registerSyncedAction(name, false, true, action);
    }

    public static ModularPanel build(TileIoPlug plug, EntityPlayer player, PanelSyncManager sync) {
        PlugWindow window = new PlugWindow(plug, sync);
        if (!sync.isClient()) {
            Device device = plug.device();
            // Whoever wants to feed in something special often carries it along
            if (device != null) device.askAgain(player.inventory.mainInventory);
        }
        return window.build();
    }

    /** A picture with a border of two pixels whose middle stretches. */
    static UITexture box(String picture) {
        return UITexture.builder()
            .location(DayIoPlug.MOD_ID, "gui/" + picture)
            .imageSize(16, 16)
            .adaptable(2)
            .build();
    }

    private ModularPanel build() {
        ModularPanel panel = new ModularPanel(DayIoPlug.MOD_ID + ":" + DayIoPlugBlocks.IOPLUG).width(WIDTH)
            .height(() -> offset() + HEIGHT + rows() * SlotPicker.BUTTON, Unit.Measure.PIXEL)
            .background(FRAME);
        addHeader(panel);
        addContentAndMode(panel);
        addSlots(panel);
        addDisplay(panel);
        if (sync.isClient()) value.setChangeListener(() -> newState(panel));
        return panel;
    }

    private void addHeader(ModularPanel panel) {
        String title = "tile." + DayIoPlug.MOD_ID + "." + DayIoPlugBlocks.IOPLUG + ".name";
        panel.child(
            line(
                IKey.lang(title)
                    .style(EnumChatFormatting.BOLD)).top(TITLE_Y));
        panel.child(
            new ScrollingTextWidget(IKey.dynamic(() -> name)).color(MUTED_COLOR)
                .shadow(false)
                .textAlign(Alignment.CenterLeft)
                .pos(MARGIN + 1, NAME_Y)
                .size(INNER_WIDTH - 2, LINE_HEIGHT));
        for (int number = 1; number <= MAX_FURNACES; number++) panel.child(furnaceButton(number));
    }

    private void addContentAndMode(ModularPanel panel) {
        panel.child(contentButton("items", Content.ITEMS, () -> state.hasItems).left(MARGIN));
        panel.child(contentButton("fluid", Content.FLUID, () -> state.hasFluid).left(RIGHT));
        panel.child(modeButton("input", Mode.INPUT, () -> state.hasInput).left(MARGIN));
        panel.child(modeButton("output", Mode.OUTPUT, () -> state.hasOutput).left(RIGHT));
    }

    private void addSlots(ModularPanel panel) {
        panel.child(line(IKey.dynamic(() -> texts.aboveTheNumbers())).top(below(LABEL_Y), Unit.Measure.PIXEL));
        panel.child(
            new TextButton(
                () -> WindowTexts.text("all"),
                () -> state.all ? TextButton.State.SELECTED : TextButton.State.SELECTABLE,
                () -> sync.callSyncedAction("all")).setEnabledIf(button -> state.canUseAll)
                    .left(MARGIN + INNER_WIDTH - ALL_WIDTH)
                    .top(below(ALL_Y), Unit.Measure.PIXEL)
                    .size(ALL_WIDTH, ALL_HEIGHT));
        panel.child(
            new SlotPicker(() -> state.count, () -> state.number, number -> send("number", number)).left(MARGIN)
                .top(below(NUMBERS_Y), Unit.Measure.PIXEL)
                .width(INNER_WIDTH)
                .height(() -> rows() * SlotPicker.BUTTON, Unit.Measure.PIXEL));
    }

    private void addDisplay(ModularPanel panel) {
        panel.child(
            new Widget<>().background(DISPLAY)
                .left(MARGIN)
                .bottom(MARGIN)
                .size(INNER_WIDTH, DISPLAY_HEIGHT));
        panel.child(
            new Widget<>().overlay(new DynamicDrawable(() -> picture))
                .left(MARGIN + 2)
                .bottom(MARGIN + 2)
                .size(16));
        panel.child(
            new ScrollingTextWidget(IKey.dynamic(() -> contents)).color(DISPLAY_TEXT_COLOR)
                .shadow(true)
                .textAlign(Alignment.CenterLeft)
                .left(() -> MARGIN + indent(), Unit.Measure.PIXEL)
                .bottom(MARGIN + 5)
                .width(() -> INNER_WIDTH - indent() - 3, Unit.Measure.PIXEL)
                .height(LINE_HEIGHT));
    }

    /** Where this row is right now. The row with the furnaces pushes it down. */
    private DoubleSupplier below(int y) {
        return () -> offset() + y;
    }

    private int offset() {
        return state.furnaces.length > 0 ? FURNACE_ROW : 0;
    }

    /** One row is always there, even if there is nothing to choose. Otherwise the window would jump when switching. */
    private int rows() {
        return Math.max(1, SlotPicker.visibleRows(state.count));
    }

    /** Next to a picture the text starts further to the right. */
    private int indent() {
        return picture == IDrawable.EMPTY ? 7 : 22;
    }

    private static TextWidget<?> line(IKey text) {
        return new TextWidget<>(text).color(TEXT_COLOR)
            .shadow(false)
            .left(MARGIN + 1);
    }

    private TextButton contentButton(String key, Content content, BooleanSupplier isThere) {
        return new TextButton(
            () -> WindowTexts.text(key),
            () -> buttonState(isThere.getAsBoolean(), state.content == content),
            () -> send("content", content == Content.FLUID)).top(below(CONTENT_Y), Unit.Measure.PIXEL)
                .size(BUTTON_WIDTH, BUTTON_HEIGHT);
    }

    private TextButton modeButton(String key, Mode mode, BooleanSupplier isThere) {
        return new TextButton(
            () -> WindowTexts.text(key),
            () -> buttonState(isThere.getAsBoolean(), state.mode == mode),
            () -> send("mode", mode == Mode.OUTPUT)).top(below(MODE_Y), Unit.Measure.PIXEL)
                .size(BUTTON_WIDTH, BUTTON_HEIGHT);
    }

    private TextButton.State buttonState(boolean isThere, boolean isSet) {
        if (!isThere) return TextButton.State.LOCKED;
        return isSet && !state.isNew ? TextButton.State.SELECTED : TextButton.State.SELECTABLE;
    }

    /** All furnaces share one row. Only as many buttons are visible as there are furnaces. */
    private TextButton furnaceButton(int number) {
        return new TextButton(
            () -> state.furnaces.length > 2 ? Integer.toString(number) : WindowTexts.text("furnace", number),
            () -> number == state.furnace ? TextButton.State.SELECTED : TextButton.State.SELECTABLE,
            () -> send("furnace", number)).setEnabledIf(button -> number <= state.furnaces.length)
                .tooltipAutoUpdate(true)
                .tooltipDynamic(
                    tooltip -> tooltip.addLine(IKey.str(WindowTexts.text("furnace", number)))
                        .addLine(IKey.str(texts.furnacePosition(number))))
                .left(() -> furnaceLeft(number), Unit.Measure.PIXEL)
                .top(FURNACES_Y)
                .width(() -> furnaceLeft(number + 1) - furnaceLeft(number) - GAP, Unit.Measure.PIXEL)
                .height(BUTTON_HEIGHT);
    }

    private int furnaceLeft(int number) {
        return MARGIN + (INNER_WIDTH + GAP) * (number - 1) / Math.max(1, state.furnaces.length);
    }

    private void send(String action, boolean selected) {
        sync.callSyncedAction(action, buffer -> buffer.writeBoolean(selected));
    }

    private void send(String action, int number) {
        sync.callSyncedAction(action, buffer -> buffer.writeInt(number));
    }

    private void newState(ModularPanel panel) {
        state = value.getValue();
        texts = new WindowTexts(state);
        name = texts.deviceName(sync.getPlayer());
        contents = texts.contents();
        picture = picture();
        panel.scheduleResize();
    }

    private IDrawable picture() {
        if (state.item != null) return new ItemDrawable(state.item);
        return state.fluid != null ? new FluidDrawable(state.fluid) : IDrawable.EMPTY;
    }
}
