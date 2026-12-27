package com.snellefiets.dayioplug.plug;

import net.minecraft.nbt.NBTTagCompound;

import com.snellefiets.dayioplug.device.Device;

/**
 * What is set on a plug. It remembers the index in the device and not just the number from the window. So it keeps
 * serving the same slot even if the numbers shift.
 */
public final class PlugSettings {

    private static final String NBT_KIND = "Art";
    private static final String NBT_DIRECTION = "Richtung";
    private static final String NBT_NUMBER = "Nummer";
    private static final String NBT_SLOT = "Slot";
    private static final String NBT_DEVICE = "Geraet";
    private static final String NBT_FURNACE = "Ofen";
    private static final String NBT_ALL = "Alle";

    private boolean fluid;
    private boolean output;
    /** From 1 as in the window, 0 = never set. */
    private int number;
    /** The slot or tank in the device, -1 = it does not exist there. */
    private int index = -1;
    /** All slots instead of the one index. The number is still remembered next to it. */
    private boolean all;
    /** The index applies to this device type. */
    private String type = "";
    /**
     * For a furnace the controller, seen from the plug, otherwise null. So it stays with its own even if another one is
     * added.
     */
    private int[] furnace;

    public boolean fluid() {
        return fluid;
    }

    public boolean output() {
        return output;
    }

    public int index() {
        return index;
    }

    /** All slots at once? That does not exist for fluids. */
    public boolean all() {
        return all && !fluid;
    }

    public String type() {
        return type;
    }

    public int[] furnace() {
        return furnace;
    }

    /** Never set? */
    public boolean isNew() {
        return number == 0;
    }

    /** The number under which the window shows the index now, 0 = no longer there. */
    public int number(Device device) {
        return device != null && index >= 0 && matches(device) ? device.number(fluid, output, index) : number;
    }

    boolean matches(Device device) {
        return !isNew() && type.equals(device.type());
    }

    /** Does this device have what is set here? */
    boolean worksOn(Device device) {
        return matches(device) && (all() ? device.canUseAll(output) : index >= 0);
    }

    /**
     * Adapts to a device that is newly there.
     *
     * @return false as long as that is not possible yet, because the device is still being checked
     */
    boolean adapt(Device device) {
        return isNew() ? chooseDefault(device) : carryOver(device);
    }

    /** The first thing that works on this device. */
    private boolean chooseDefault(Device device) {
        // Maybe the check still finds an input, then Output would be the wrong choice
        if (device.count(false, false) == 0 && device.isBeingChecked()) return false;
        return choose(device, false, false, 1) || choose(device, false, true, 1)
            || choose(device, true, false, 1)
            || choose(device, true, true, 1);
    }

    /** The device was replaced: same kind, direction and number. */
    private boolean carryOver(Device device) {
        int newIndex = device.index(fluid, output, number);
        if (newIndex < 0 && device.isBeingChecked()) return false;
        index = newIndex;
        remember(device);
        return true;
    }

    private void remember(Device device) {
        type = device.type();
        furnace = device.furnacePosition();
    }

    /** Kind, direction and number stay. */
    void chooseFurnace(Device chosen) {
        furnace = chosen.furnacePosition();
    }

    boolean chooseKind(Device device, boolean newFluid) {
        return choose(device, newFluid, device.count(newFluid, output) > 0 ? output : !output, number);
    }

    boolean chooseDirection(Device device, boolean newOutput) {
        return choose(device, fluid, newOutput, number);
    }

    boolean chooseNumber(Device device, int newNumber) {
        if (!choose(device, fluid, output, newNumber)) return false;
        all = false;
        return true;
    }

    boolean chooseAll(Device device) {
        if (fluid || !device.canUseAll(output) || !choose(device, false, output, number)) return false;
        all = true;
        return true;
    }

    /** If this number does not exist there, 1 applies. If "All" does not work there, the number applies again. */
    private boolean choose(Device device, boolean newFluid, boolean newOutput, int newNumber) {
        if (device.count(newFluid, newOutput) == 0) return false;
        fluid = newFluid;
        output = newOutput;
        number = device.index(fluid, output, newNumber) < 0 ? 1 : newNumber;
        index = device.index(fluid, output, number);
        if (!fluid && !device.canUseAll(output)) all = false;
        remember(device);
        return true;
    }

    void read(NBTTagCompound nbt) {
        fluid = nbt.getByte(NBT_KIND) == 1;
        output = nbt.getByte(NBT_DIRECTION) == 1;
        number = nbt.getInteger(NBT_NUMBER);
        index = nbt.getInteger(NBT_SLOT);
        all = nbt.getBoolean(NBT_ALL);
        type = nbt.getString(NBT_DEVICE);
        furnace = nbt.hasKey(NBT_FURNACE) ? nbt.getIntArray(NBT_FURNACE) : null;
    }

    void write(NBTTagCompound nbt) {
        nbt.setByte(NBT_KIND, (byte) (fluid ? 1 : 0));
        nbt.setByte(NBT_DIRECTION, (byte) (output ? 1 : 0));
        nbt.setInteger(NBT_NUMBER, number);
        nbt.setInteger(NBT_SLOT, index);
        nbt.setBoolean(NBT_ALL, all);
        nbt.setString(NBT_DEVICE, type);
        if (furnace != null) nbt.setIntArray(NBT_FURNACE, furnace);
    }
}
