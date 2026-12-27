package com.snellefiets.dayioplug.device;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;

/**
 * What the plug wants to know about a device. An index stands for a slot or tank and counts from 0 as in the device, a
 * number counts from 1 as in the window.
 */
public abstract class Device {

    /** The window reads the name from this block. */
    public final int x;
    public final int y;
    public final int z;
    private final String type;

    protected Device(TileEntity tile, String type) {
        x = tile.xCoord;
        y = tile.yCoord;
        z = tile.zCoord;
        this.type = type;
    }

    /** Tells the plug whether a device of the same kind is still there. It is in the save of every plug. */
    public final String type() {
        return type;
    }

    /** Where is the controller, seen from the plug? null = not a furnace, the device is right behind the plug. */
    public int[] furnacePosition() {
        return null;
    }

    /** Is it still there, loaded and unchanged? */
    public abstract boolean isStillThere();

    protected abstract SlotMap slots();

    /** Does it only store things, so are all slots the same? */
    public boolean isStorage() {
        return false;
    }

    /**
     * Does "All" work here? For Output wherever something comes out. For Input only in a storage, otherwise every raw
     * material would end up in every slot.
     */
    public final boolean canUseAll(Mode mode) {
        return mode == Mode.OUTPUT ? slots().count(Mode.OUTPUT) > 0 : isStorage();
    }

    /** null = the device has no slots. */
    public abstract IInventory inventory();

    /** What is in the slot? The stack of the device, not a copy. */
    public abstract ItemStack contents(int slot);

    /** Would the device take this item into this slot, no matter on which side? */
    public abstract boolean canInsert(int slot, ItemStack stack);

    /** Would the device give this item out of this slot, no matter on which side? */
    public abstract boolean canExtract(int slot, ItemStack stack);

    /** All tanks, as the device reports them on the side with the most. */
    public abstract FluidTankInfo[] allTanks();

    protected abstract boolean acceptsFluid();

    /** The tanks something can come out of, in a fixed order. */
    public abstract FluidTankInfo[] outputTanks();

    /** The contents of the first tank that holds something and can be filled. */
    protected abstract FluidStack inputContents();

    /** What is in this tank? Do not change it, it may be the real contents. */
    public final FluidStack fluidContents(Mode mode, int index) {
        if (mode == Mode.INPUT) return inputContents();
        FluidTankInfo[] tanks = outputTanks();
        return index < 0 || index >= tanks.length ? null : tanks[index].fluid;
    }

    /**
     * Offers something to the device on all sides. The first one that takes anything counts.
     *
     * @return this many L fit in
     */
    public abstract int fill(FluidStack inflow, boolean doIt);

    /**
     * Takes out exactly this fluid only. If the device offers something else, that stays inside.
     *
     * @return null = nothing
     */
    protected abstract FluidStack take(FluidStack wanted, boolean doIt);

    /** Takes at most this many L out of this tank. */
    public final FluidStack take(int index, int amount, boolean doIt) {
        FluidStack contents = fluidContents(Mode.OUTPUT, index);
        int liters = contents == null ? 0 : Math.min(amount, contents.amount);
        return liters <= 0 ? null : take(new FluidStack(contents, liters), doIt);
    }

    /**
     * Asks everything again that was a no so far. Maybe the device is in a different state now.
     *
     * @param carried what the player has in the inventory. A gene sequence, for example, only fits with saved data
     */
    public void askAgain(ItemStack... carried) {}

    /** Can it still turn out that more is possible? */
    public boolean isBeingChecked() {
        return false;
    }

    public final boolean has(Content content) {
        return count(content, Mode.INPUT) > 0 || count(content, Mode.OUTPUT) > 0;
    }

    /** How many numbers there are to choose from. Only one for Fluid Input, there the device chooses the tank. */
    public final int count(Content content, Mode mode) {
        if (content == Content.ITEMS) return slots().count(mode);
        if (mode == Mode.OUTPUT) return outputTanks().length;
        return acceptsFluid() ? 1 : 0;
    }

    /** The index for a number, -1 = it does not exist here. */
    public final int index(Content content, Mode mode, int number) {
        if (content == Content.ITEMS) return slots().slot(mode, number);
        return number < 1 || number > count(Content.FLUID, mode) ? -1 : number - 1;
    }

    /** The number for an index, 0 = cannot be chosen. */
    public final int number(Content content, Mode mode, int index) {
        if (content == Content.ITEMS) return slots().number(mode, index);
        return index < 0 || index >= count(Content.FLUID, mode) ? 0 : index + 1;
    }
}
