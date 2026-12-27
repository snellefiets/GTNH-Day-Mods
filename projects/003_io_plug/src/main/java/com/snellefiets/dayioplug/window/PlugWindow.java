package com.snellefiets.dayioplug.window;

import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BooleanSupplier;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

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
import com.snellefiets.dayioplug.device.Device;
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

    private static final int FIRST_ROW = 34;
    private static final int NUMBERS_Y = 94;
    private static final int DISPLAY_HEIGHT = 20;
    private static final int LINE_HEIGHT = 9;

    private static final int TEXT_COLOR = 0xFF23262A;
    private static final int MUTED_COLOR = 0xFF525961;
    private static final int DISPLAY_TEXT_COLOR = 0xFFF8FAFB;

    private static final String TEXT = DayIoPlug.MOD_ID + ".window.";
    private static final UITexture FRAME = box("window");
    private static final UITexture DISPLAY = box("display");

    private final PanelSyncManager sync;
    private final GenericSyncValue<WindowState, ?> value;

    // Only on the client, put together anew with every new state
    private WindowState state = WindowState.EMPTY;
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
        sync.syncValue("state", value)
            .registerSyncedAction("kind", false, true, buffer -> plug.chooseKind(buffer.readBoolean()))
            .registerSyncedAction("direction", false, true, buffer -> plug.chooseDirection(buffer.readBoolean()))
            .registerSyncedAction("number", false, true, buffer -> plug.chooseNumber(buffer.readInt()))
            .registerSyncedAction("all", false, true, buffer -> plug.chooseAll())
            .registerSyncedAction("furnace", false, true, buffer -> plug.chooseFurnace(buffer.readInt()));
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
            .background(FRAME)
            .child(
                line(
                    IKey.lang("tile." + DayIoPlug.MOD_ID + "." + DayIoPlugBlocks.IOPLUG + ".name")
                        .style(EnumChatFormatting.BOLD)).top(8))
            .child(
                new ScrollingTextWidget(IKey.dynamic(() -> name)).color(MUTED_COLOR)
                    .shadow(false)
                    .textAlign(Alignment.CenterLeft)
                    .pos(MARGIN + 1, 20)
                    .size(INNER_WIDTH - 2, LINE_HEIGHT))
            .child(
                button("items", MARGIN, FIRST_ROW, () -> state.items, () -> !state.isFluid, () -> send("kind", false)))
            .child(button("fluid", RIGHT, FIRST_ROW, () -> state.fluids, () -> state.isFluid, () -> send("kind", true)))
            .child(
                button("input", MARGIN, 55, () -> state.input, () -> !state.isOutput, () -> send("direction", false)))
            .child(button("output", RIGHT, 55, () -> state.output, () -> state.isOutput, () -> send("direction", true)))
            .child(line(IKey.dynamic(this::aboveTheNumbers)).top(() -> offset() + 82, Unit.Measure.PIXEL))
            .child(
                new TextButton(
                    () -> text("all"),
                    () -> state.all ? TextButton.State.SELECTED : TextButton.State.SELECTABLE,
                    () -> sync.callSyncedAction("all", buffer -> {})).setEnabledIf(button -> state.canUseAll)
                        .left(MARGIN + INNER_WIDTH - ALL_WIDTH)
                        .top(() -> offset() + 77, Unit.Measure.PIXEL)
                        .size(ALL_WIDTH, ALL_HEIGHT))
            .child(
                new SlotPicker(() -> state.count, () -> state.number, number -> send("number", number)).left(MARGIN)
                    .top(() -> offset() + NUMBERS_Y, Unit.Measure.PIXEL)
                    .width(INNER_WIDTH)
                    .height(() -> rows() * SlotPicker.BUTTON, Unit.Measure.PIXEL))
            .child(
                new Widget<>().background(DISPLAY)
                    .left(MARGIN)
                    .bottom(MARGIN)
                    .size(INNER_WIDTH, DISPLAY_HEIGHT))
            .child(
                new Widget<>().overlay(new DynamicDrawable(() -> picture))
                    .left(MARGIN + 2)
                    .bottom(MARGIN + 2)
                    .size(16))
            .child(
                new ScrollingTextWidget(IKey.dynamic(() -> contents)).color(DISPLAY_TEXT_COLOR)
                    .shadow(true)
                    .textAlign(Alignment.CenterLeft)
                    .left(() -> MARGIN + indent(), Unit.Measure.PIXEL)
                    .bottom(MARGIN + 5)
                    .width(() -> INNER_WIDTH - indent() - 3, Unit.Measure.PIXEL)
                    .height(LINE_HEIGHT));
        for (int number = 1; number <= MAX_FURNACES; number++) panel.child(furnaceButton(number));
        if (sync.isClient()) value.setChangeListener(() -> newState(panel));
        return panel;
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

    private TextButton button(String key, int x, int y, BooleanSupplier available, BooleanSupplier isOn,
        Runnable onClick) {
        return new TextButton(() -> text(key), () -> {
            if (!available.getAsBoolean()) return TextButton.State.LOCKED;
            return isOn.getAsBoolean() && !state.isNew ? TextButton.State.SELECTED : TextButton.State.SELECTABLE;
        }, onClick).left(x)
            .top(() -> offset() + y, Unit.Measure.PIXEL)
            .size(BUTTON_WIDTH, BUTTON_HEIGHT);
    }

    /** All furnaces share one row. Only as many buttons are visible as there are furnaces. */
    private TextButton furnaceButton(int number) {
        return new TextButton(
            () -> state.furnaces.length > 2 ? Integer.toString(number) : text("furnace", number),
            () -> number == state.furnace ? TextButton.State.SELECTED : TextButton.State.SELECTABLE,
            () -> send("furnace", number)).setEnabledIf(button -> number <= state.furnaces.length)
                .tooltipAutoUpdate(true)
                .tooltipDynamic(
                    tooltip -> tooltip.addLine(IKey.str(text("furnace", number)))
                        .addLine(IKey.str(furnacePosition(number))))
                .left(() -> furnaceLeft(number), Unit.Measure.PIXEL)
                .top(FIRST_ROW)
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

    // region Texts on the client

    private void newState(ModularPanel panel) {
        state = value.getValue();
        EntityPlayer player = sync.getPlayer();
        name = state.hasDevice ? deviceName(player) : text("no_machine");
        picture = state.item != null ? new ItemDrawable(state.item)
            : state.fluid != null ? new FluidDrawable(state.fluid) : IDrawable.EMPTY;
        contents = contentsText();
        panel.scheduleResize();
    }

    /** Like WAILA: the client reads the name from the block itself, only then the language is right on a server. */
    private String deviceName(EntityPlayer player) {
        World world = player.worldObj;
        int x = state.x;
        int y = state.y;
        int z = state.z;
        try {
            Vec3 center = Vec3.createVectorHelper(x + 0.5, y + 0.5, z + 0.5);
            ItemStack stack = world.getBlock(x, y, z)
                .getPickBlock(new MovingObjectPosition(x, y, z, 1, center), world, x, y, z, player);
            if (stack != null && stack.getItem() != null) return stack.getDisplayName();
        } catch (RuntimeException | LinkageError error) {
            DayIoPlug.LOG.debug("No item for the block at {}, {}, {}", x, y, z, error);
        }
        return world.getBlock(x, y, z)
            .getLocalizedName();
    }

    /** Where is this furnace, seen from the brick? Only what sets it apart from the others is named. */
    private String furnacePosition(int number) {
        if (number > state.furnaces.length) return "";
        int[] center = state.furnaces[number - 1];
        List<String> directions = new ArrayList<>();
        if (differs(2)) directions.add(direction(center[2], "north", "south"));
        if (differs(0)) directions.add(direction(center[0], "west", "east"));
        directions.removeIf(String::isEmpty);
        if (directions.isEmpty() && center[1] != 0) return text(center[1] > 0 ? "furnace_above" : "furnace_below");
        return String.join(", ", directions);
    }

    /** Do the furnaces differ in this direction? A single one is described by every direction. */
    private boolean differs(int axis) {
        return state.furnaces.length == 1 || Arrays.stream(state.furnaces)
            .mapToInt(center -> center[axis])
            .distinct()
            .count() > 1;
    }

    private static String direction(int distance, String before, String after) {
        if (distance == 0) return "";
        String key = DayIoPlug.MOD_ID + ".direction." + (distance < 0 ? before : after);
        return text("furnace_side", StatCollector.translateToLocal(key));
    }

    private String aboveTheNumbers() {
        if (state.deviceChoosesTank()) return text("tank_by_machine");
        return text(state.isFluid ? "tank" : "slot");
    }

    private String contentsText() {
        if (!state.hasDevice) return "";
        if (state.all) {
            if (!state.canUseAll) return "";
            return state.count == 1 ? text("all_single") : text("all_slots", formatNumber(state.count));
        }
        if (state.item != null)
            return text("contents_items", formatNumber(state.itemCount), state.item.getDisplayName());
        if (state.fluid != null) {
            return text("contents_fluid", formatNumber(state.fluid.amount), state.fluid.getLocalizedName());
        }
        if (state.isBeingChecked) return text("checking");
        boolean selected = state.number > 0 && state.number <= state.count;
        return state.deviceChoosesTank() || selected ? text("empty") : "";
    }

    private static String text(String key, Object... values) {
        return StatCollector.translateToLocalFormatted(TEXT + key, values);
    }

    // endregion
}
