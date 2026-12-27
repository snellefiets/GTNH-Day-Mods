package com.snellefiets.dayioplug.plug;

import net.minecraft.nbt.NBTTagCompound;

import com.snellefiets.dayioplug.device.Content;
import com.snellefiets.dayioplug.device.Device;
import com.snellefiets.dayioplug.device.Mode;

/**
 * What is set on a plug. It remembers the index in the device and not just the number from the window. So it keeps
 * serving the same slot even if the numbers shift.
 */
public final class PlugSettings {

    private static final String NBT_CONTENT = "Art";
    private static final String NBT_MODE = "Richtung";
    private static final String NBT_NUMBER = "Nummer";
    private static final String NBT_SLOT = "Slot";
    private static final String NBT_DEVICE = "Geraet";
    private static final String NBT_FURNACE = "Ofen";
    private static final String NBT_ALL = "Alle";
    /** Items and Input are 0. */
    private static final byte FLUID_IN_SAVE = 1;
    private static final byte OUTPUT_IN_SAVE = 1;

    private Content content = Content.ITEMS;
    private Mode mode = Mode.INPUT;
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

    public Content content() {
        return content;
    }

    public Mode mode() {
        return mode;
    }

    public int index() {
        return index;
    }

    /** All slots at once? That does not exist for fluids. */
    public boolean all() {
        return all && content == Content.ITEMS;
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
        return device != null && index >= 0 && matches(device) ? device.number(content, mode, index) : number;
    }

    boolean matches(Device device) {
        return !isNew() && type.equals(device.type());
    }

    /** Does this device have what is set here? */
    boolean worksOn(Device device) {
        return matches(device) && (all() ? device.canUseAll(mode) : index >= 0);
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
        if (device.count(Content.ITEMS, Mode.INPUT) == 0 && device.isBeingChecked()) return false;
        return choose(device, Content.ITEMS, Mode.INPUT, 1) || choose(device, Content.ITEMS, Mode.OUTPUT, 1)
            || choose(device, Content.FLUID, Mode.INPUT, 1)
            || choose(device, Content.FLUID, Mode.OUTPUT, 1);
    }

    /** The device was replaced: same content, mode and number. */
    private boolean carryOver(Device device) {
        int newIndex = device.index(content, mode, number);
        if (newIndex < 0 && device.isBeingChecked()) return false;
        index = newIndex;
        remember(device);
        return true;
    }

    private void remember(Device device) {
        type = device.type();
        furnace = device.furnacePosition();
    }

    /** Content, mode and number stay. */
    void chooseFurnace(Device chosen) {
        furnace = chosen.furnacePosition();
    }

    /** If the device has nothing for the current mode, the other one applies. */
    boolean chooseContent(Device device, Content newContent) {
        return choose(device, newContent, mode, number) || choose(device, newContent, other(mode), number);
    }

    private static Mode other(Mode mode) {
        return mode == Mode.INPUT ? Mode.OUTPUT : Mode.INPUT;
    }

    boolean chooseMode(Device device, Mode newMode) {
        return choose(device, content, newMode, number);
    }

    boolean chooseNumber(Device device, int newNumber) {
        if (!choose(device, content, mode, newNumber)) return false;
        all = false;
        return true;
    }

    boolean chooseAll(Device device) {
        if (content == Content.FLUID || !device.canUseAll(mode)) return false;
        if (!choose(device, Content.ITEMS, mode, number)) return false;
        all = true;
        return true;
    }

    /** If this number does not exist there, 1 applies. If "All" does not work there, the number applies again. */
    private boolean choose(Device device, Content newContent, Mode newMode, int newNumber) {
        if (device.count(newContent, newMode) == 0) return false;
        content = newContent;
        mode = newMode;
        number = device.index(content, mode, newNumber) < 0 ? 1 : newNumber;
        index = device.index(content, mode, number);
        if (content == Content.ITEMS && !device.canUseAll(mode)) all = false;
        remember(device);
        return true;
    }

    void read(NBTTagCompound nbt) {
        content = nbt.getByte(NBT_CONTENT) == FLUID_IN_SAVE ? Content.FLUID : Content.ITEMS;
        mode = nbt.getByte(NBT_MODE) == OUTPUT_IN_SAVE ? Mode.OUTPUT : Mode.INPUT;
        number = nbt.getInteger(NBT_NUMBER);
        index = nbt.getInteger(NBT_SLOT);
        all = nbt.getBoolean(NBT_ALL);
        type = nbt.getString(NBT_DEVICE);
        furnace = nbt.hasKey(NBT_FURNACE) ? nbt.getIntArray(NBT_FURNACE) : null;
    }

    void write(NBTTagCompound nbt) {
        nbt.setByte(NBT_CONTENT, content == Content.FLUID ? FLUID_IN_SAVE : 0);
        nbt.setByte(NBT_MODE, mode == Mode.OUTPUT ? OUTPUT_IN_SAVE : 0);
        nbt.setInteger(NBT_NUMBER, number);
        nbt.setInteger(NBT_SLOT, index);
        nbt.setBoolean(NBT_ALL, all);
        nbt.setString(NBT_DEVICE, type);
        if (furnace != null) nbt.setIntArray(NBT_FURNACE, furnace);
    }
}
