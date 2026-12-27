package com.snellefiets.dayioplug.window;

import java.util.Arrays;

import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fluids.FluidStack;

import com.cleanroommc.modularui.network.NetworkUtils;
import com.snellefiets.dayioplug.device.Content;
import com.snellefiets.dayioplug.device.Device;
import com.snellefiets.dayioplug.device.FurnaceDevice;
import com.snellefiets.dayioplug.device.Mode;
import com.snellefiets.dayioplug.plug.PlugSettings;
import com.snellefiets.dayioplug.plug.TileIoPlug;

/**
 * Everything the window shows. The server puts it together and sends it as a whole as soon as something changes. So
 * buttons, numbers and contents always fit together.
 */
final class WindowState {

    /** Until the server has answered. */
    static final WindowState EMPTY = new WindowState();

    /** The furnaces to choose from, each with the position of its center seen from the brick: x, y, z. */
    int[][] furnaces = {};
    /** The chosen one from 1, 0 = it is no longer there. */
    int furnace;

    /** Without a device everything below stays empty. */
    boolean hasDevice;
    /** The client reads the name from this block. */
    int x;
    int y;
    int z;

    // What works on the device. Input and Output for the content that is set
    boolean hasItems;
    boolean hasFluid;
    boolean hasInput;
    boolean hasOutput;

    // What is set
    boolean isNew;
    Content content = Content.ITEMS;
    Mode mode = Mode.INPUT;
    int number;

    /** How many numbers there are to choose from. */
    int count;
    /** "All" works as well instead of a number. */
    boolean canUseAll;
    /** "All" is set. */
    boolean all;
    /** No input is known yet, but the check is still running. */
    boolean isBeingChecked;

    /**
     * The contents of the chosen slot, null = empty. The amount is next to it, a packet holds at most 127 in a stack.
     */
    ItemStack item;
    int itemCount;
    /** The contents of the chosen tank, null = empty. */
    FluidStack fluid;

    private WindowState() {}

    static WindowState of(TileIoPlug plug) {
        WindowState state = new WindowState();
        state.furnaces = plug.furnaceChoice()
            .stream()
            .map(FurnaceDevice::center)
            .toArray(int[][]::new);
        state.furnace = plug.furnaceNumber();
        Device device = plug.device();
        if (device == null) return state;

        PlugSettings settings = plug.settings();
        state.hasDevice = true;
        state.x = device.x;
        state.y = device.y;
        state.z = device.z;

        state.isNew = settings.isNew();
        state.content = settings.content();
        state.mode = settings.mode();
        state.all = settings.all();
        state.number = state.all ? 0 : settings.number(device);
        state.addChoice(device);
        if (!state.all) state.addContents(device, settings.index());
        return state;
    }

    private void addChoice(Device device) {
        hasItems = device.has(Content.ITEMS);
        hasFluid = device.has(Content.FLUID);
        hasInput = device.count(content, Mode.INPUT) > 0;
        hasOutput = device.count(content, Mode.OUTPUT) > 0;
        count = deviceChoosesTank() ? 0 : device.count(content, mode);
        canUseAll = content == Content.ITEMS && device.canUseAll(mode);
        isBeingChecked = device.count(Content.ITEMS, Mode.INPUT) == 0 && device.isBeingChecked();
    }

    private void addContents(Device device, int index) {
        if (content == Content.FLUID) {
            FluidStack contents = device.fluidContents(mode, index);
            fluid = contents == null || contents.amount <= 0 ? null : contents.copy();
            return;
        }
        ItemStack contents = device.contents(index);
        if (contents == null || contents.stackSize <= 0) return;
        item = contents.copy();
        item.stackSize = 1;
        itemCount = contents.stackSize;
    }

    /** There are no numbers for Fluid Input, the device decides there. */
    boolean deviceChoosesTank() {
        return content == Content.FLUID && mode == Mode.INPUT;
    }

    static WindowState read(PacketBuffer buffer) {
        WindowState state = new WindowState();
        state.furnaces = new int[buffer.readByte()][3];
        for (int[] center : state.furnaces) {
            for (int i = 0; i < center.length; i++) center[i] = buffer.readByte();
        }
        state.furnace = buffer.readByte();
        state.hasDevice = buffer.readBoolean();
        state.x = buffer.readInt();
        state.y = buffer.readInt();
        state.z = buffer.readInt();
        state.hasItems = buffer.readBoolean();
        state.hasFluid = buffer.readBoolean();
        state.hasInput = buffer.readBoolean();
        state.hasOutput = buffer.readBoolean();
        state.isNew = buffer.readBoolean();
        state.content = NetworkUtils.readEnumValue(buffer, Content.class);
        state.mode = NetworkUtils.readEnumValue(buffer, Mode.class);
        state.number = buffer.readInt();
        state.count = buffer.readInt();
        state.canUseAll = buffer.readBoolean();
        state.all = buffer.readBoolean();
        state.isBeingChecked = buffer.readBoolean();
        state.item = NetworkUtils.readItemStack(buffer);
        state.itemCount = buffer.readInt();
        state.fluid = NetworkUtils.readFluidStack(buffer);
        return state;
    }

    void write(PacketBuffer buffer) {
        buffer.writeByte(furnaces.length);
        for (int[] center : furnaces) {
            for (int distance : center) buffer.writeByte(distance);
        }
        buffer.writeByte(furnace);
        buffer.writeBoolean(hasDevice);
        buffer.writeInt(x);
        buffer.writeInt(y);
        buffer.writeInt(z);
        buffer.writeBoolean(hasItems);
        buffer.writeBoolean(hasFluid);
        buffer.writeBoolean(hasInput);
        buffer.writeBoolean(hasOutput);
        buffer.writeBoolean(isNew);
        NetworkUtils.writeEnumValue(buffer, content);
        NetworkUtils.writeEnumValue(buffer, mode);
        buffer.writeInt(number);
        buffer.writeInt(count);
        buffer.writeBoolean(canUseAll);
        buffer.writeBoolean(all);
        buffer.writeBoolean(isBeingChecked);
        NetworkUtils.writeItemStack(buffer, item);
        buffer.writeInt(itemCount);
        NetworkUtils.writeFluidStack(buffer, fluid);
    }

    boolean isSame(WindowState other) {
        return Arrays.deepEquals(values(), other.values()) && ItemStack.areItemStacksEqual(item, other.item)
            && FluidStack.areFluidStackTagsEqual(fluid, other.fluid);
    }

    private Object[] values() {
        return new Object[] { furnaces, furnace, hasDevice, x, y, z, hasItems, hasFluid, hasInput, hasOutput, isNew,
            content, mode, number, count, canUseAll, all, isBeingChecked, itemCount,
            fluid == null ? null : fluid.getFluid(), fluid == null ? 0 : fluid.amount };
    }
}
