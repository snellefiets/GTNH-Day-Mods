package com.snellefiets.dayioplug.window;

import java.util.Arrays;

import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fluids.FluidStack;

import com.cleanroommc.modularui.network.NetworkUtils;
import com.snellefiets.dayioplug.device.Device;
import com.snellefiets.dayioplug.device.FurnaceDevice;
import com.snellefiets.dayioplug.plug.PlugSettings;
import com.snellefiets.dayioplug.plug.TileIoPlug;

/**
 * Everything the window shows. The server puts it together and sends it as a whole as soon as something changes. So
 * buttons, numbers and contents always fit together.
 */
final class WindowState {

    /** Until the server has answered. */
    static final WindowState EMPTY = new WindowState();

    /**
     * The player can choose between these furnaces, each with the position of its center seen from the brick: x, y, z.
     */
    int[][] furnaces = {};
    /** The chosen one from 1, 0 = it is no longer there. */
    int furnace;

    /** False means: no device, everything below is 0 then. */
    boolean hasDevice;
    /** The client reads the name from this block. */
    int x;
    int y;
    int z;

    // What works on the device
    boolean items;
    boolean fluids;
    boolean input;
    boolean output;

    // What is set
    boolean isNew;
    boolean isFluid;
    boolean isOutput;
    int number;

    /** This many numbers can be chosen. */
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
        state.isFluid = settings.fluid();
        state.isOutput = settings.output();
        state.all = settings.all();
        state.number = state.all ? 0 : settings.number(device);

        state.items = device.count(false, false) + device.count(false, true) > 0;
        state.fluids = device.count(true, false) + device.count(true, true) > 0;
        state.input = device.count(state.isFluid, false) > 0;
        state.output = device.count(state.isFluid, true) > 0;
        state.count = state.deviceChoosesTank() ? 0 : device.count(state.isFluid, state.isOutput);
        state.canUseAll = !state.isFluid && device.canUseAll(state.isOutput);
        state.isBeingChecked = device.count(false, false) == 0 && device.isBeingChecked();
        if (state.all) return state;

        if (state.isFluid) {
            FluidStack contents = device.fluidContents(state.isOutput, settings.index());
            state.fluid = contents == null || contents.amount <= 0 ? null : contents.copy();
        } else {
            ItemStack contents = device.contents(settings.index());
            if (contents != null && contents.stackSize > 0) {
                state.item = contents.copy();
                state.item.stackSize = 1;
                state.itemCount = contents.stackSize;
            }
        }
        return state;
    }

    /** There are no numbers for Fluid Input, the device decides there. */
    boolean deviceChoosesTank() {
        return isFluid && !isOutput;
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
        state.items = buffer.readBoolean();
        state.fluids = buffer.readBoolean();
        state.input = buffer.readBoolean();
        state.output = buffer.readBoolean();
        state.isNew = buffer.readBoolean();
        state.isFluid = buffer.readBoolean();
        state.isOutput = buffer.readBoolean();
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
        buffer.writeBoolean(items);
        buffer.writeBoolean(fluids);
        buffer.writeBoolean(input);
        buffer.writeBoolean(output);
        buffer.writeBoolean(isNew);
        buffer.writeBoolean(isFluid);
        buffer.writeBoolean(isOutput);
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
        return new Object[] { furnaces, furnace, hasDevice, x, y, z, items, fluids, input, output, isNew, isFluid,
            isOutput, number, count, canUseAll, all, isBeingChecked, itemCount, fluid == null ? null : fluid.getFluid(),
            fluid == null ? 0 : fluid.amount };
    }
}
