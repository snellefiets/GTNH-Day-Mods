package com.snellefiets.dayioplug.device;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;

/** A made-up device with freely chosen slots and tanks. It holds nothing, it only says what it has. */
public final class TestDevice extends Device {

    private final SlotMap slots;
    private final boolean isStorage;
    private boolean isBeingChecked;
    private boolean acceptsFluid;
    private int outputTanks;
    private int[] furnace;

    private TestDevice(String type, SlotMap slots, boolean isStorage) {
        super(new TileEntity(), type);
        this.slots = slots;
        this.isStorage = isStorage;
    }

    /** The inputs come first, then the outputs. */
    public static TestDevice machine(String type, int inputs, int outputs) {
        return new TestDevice(type, SlotMap.fixed(0, inputs, inputs, outputs), false);
    }

    /** Every slot is input and output. */
    public static TestDevice chest(String type, int slots) {
        return new TestDevice(type, SlotMap.fixed(0, slots, 0, slots), true);
    }

    public TestDevice withTanks(boolean input, int outputs) {
        acceptsFluid = input;
        outputTanks = outputs;
        return this;
    }

    public TestDevice beingChecked() {
        isBeingChecked = true;
        return this;
    }

    public TestDevice withFurnaceAt(int... position) {
        furnace = position;
        return this;
    }

    @Override
    public int[] furnacePosition() {
        return furnace;
    }

    @Override
    public boolean isStillThere() {
        return true;
    }

    @Override
    protected SlotMap slots() {
        return slots;
    }

    @Override
    public boolean isStorage() {
        return isStorage;
    }

    @Override
    public boolean isBeingChecked() {
        return isBeingChecked;
    }

    @Override
    public IInventory inventory() {
        return null;
    }

    @Override
    public ItemStack contents(int slot) {
        return null;
    }

    @Override
    public boolean canInsert(int slot, ItemStack stack) {
        return false;
    }

    @Override
    public boolean canExtract(int slot, ItemStack stack) {
        return false;
    }

    @Override
    public FluidTankInfo[] allTanks() {
        return outputTanks();
    }

    @Override
    protected boolean acceptsFluid() {
        return acceptsFluid;
    }

    @Override
    public FluidTankInfo[] outputTanks() {
        return new FluidTankInfo[outputTanks];
    }

    @Override
    protected FluidStack inputContents() {
        return null;
    }

    @Override
    public int fill(FluidStack inflow, boolean doIt) {
        return 0;
    }

    @Override
    protected FluidStack take(FluidStack wanted, boolean doIt) {
        return null;
    }
}
