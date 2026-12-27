package com.snellefiets.dayioplug.window;

import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import com.snellefiets.dayioplug.DayIoPlug;
import com.snellefiets.dayioplug.device.Content;

/** Puts a state of the window into words. Only for the client, that is where the language is known. */
final class WindowTexts {

    private static final String TEXT = DayIoPlug.MOD_ID + ".window.";

    // Where they are in the position of a furnace
    private static final int X = 0;
    private static final int Y = 1;
    private static final int Z = 2;

    private final WindowState state;

    WindowTexts(WindowState state) {
        this.state = state;
    }

    /** Like WAILA: the client reads the name from the block itself, only then the language is right on a server. */
    String deviceName(EntityPlayer player) {
        if (!state.hasDevice) return text("no_machine");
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
    String furnacePosition(int number) {
        if (number > state.furnaces.length) return "";
        int[] center = state.furnaces[number - 1];
        List<String> directions = new ArrayList<>();
        if (differs(Z)) directions.add(direction(center[Z], "north", "south"));
        if (differs(X)) directions.add(direction(center[X], "west", "east"));
        directions.removeIf(String::isEmpty);
        if (directions.isEmpty() && center[Y] != 0) return text(center[Y] > 0 ? "furnace_above" : "furnace_below");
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

    String aboveTheNumbers() {
        if (state.deviceChoosesTank()) return text("tank_by_machine");
        return text(state.content == Content.FLUID ? "tank" : "slot");
    }

    String contents() {
        if (!state.hasDevice) return "";
        if (state.all) return allSlots();
        if (state.item != null) {
            return text("contents_items", formatNumber(state.itemCount), state.item.getDisplayName());
        }
        if (state.fluid != null) {
            return text("contents_fluid", formatNumber(state.fluid.amount), state.fluid.getLocalizedName());
        }
        if (state.isBeingChecked) return text("checking");
        boolean selected = state.number > 0 && state.number <= state.count;
        return state.deviceChoosesTank() || selected ? text("empty") : "";
    }

    private String allSlots() {
        if (!state.canUseAll) return "";
        return state.count == 1 ? text("all_single") : text("all_slots", formatNumber(state.count));
    }

    static String text(String key, Object... values) {
        return StatCollector.translateToLocalFormatted(TEXT + key, values);
    }
}
