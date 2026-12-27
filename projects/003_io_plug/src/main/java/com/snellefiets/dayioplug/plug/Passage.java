package com.snellefiets.dayioplug.plug;

import java.util.function.Function;
import java.util.stream.IntStream;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

import org.jetbrains.annotations.NotNull;

import com.gtnewhorizon.gtnhlib.capability.CapabilityProvider;
import com.gtnewhorizon.gtnhlib.capability.item.ItemIO;
import com.snellefiets.dayioplug.DayIoPlug;
import com.snellefiets.dayioplug.DayIoPlugBlocks;
import com.snellefiets.dayioplug.device.Device;

import buildcraft.api.transport.IPipeConnection;
import buildcraft.api.transport.IPipeTile;
import cpw.mods.fml.common.Optional;

/**
 * What pipes and hoppers see of the plug: a chest or a tank, and both only at the hole. The chest has a single slot,
 * with "All" as many as the device.
 * <p>
 * Every access goes straight to the device. Nothing is ever stored here, so nothing can get lost either.
 */
@Optional.Interface(iface = "buildcraft.api.transport.IPipeConnection", modid = Passage.BUILDCRAFT)
public abstract class Passage extends TileEntity
    implements ISidedInventory, IFluidHandler, CapabilityProvider, IPipeConnection {

    static final String BUILDCRAFT = "BuildCraft|Transport";

    private static final int[] ONE_SLOT = { 0 };
    private static final int[] NO_SLOT = {};
    private static final FluidTankInfo[] NO_TANK = {};
    /** So that a pipe stays at the hole if someone removes the device for a moment. */
    private static final FluidTankInfo[] EMPTY_TANK = { new FluidTankInfo(null, 0) };

    protected final PlugSettings settings = new PlugSettings();

    /** If the device in turn asked the plug again, this would go round in circles forever. */
    private boolean isAsking;

    /** This is what the slots at the hole look like with "All": 0, 1, 2 and so on. */
    private int[] allSlots = ONE_SLOT;

    // For "All", last looked up: is there a partial stack of this item anywhere?
    private ItemStack searchedItem;
    private long searchedTick;
    private boolean partialStackFound;

    // Someone last saw this stack at the hole, see writeBack
    private ItemStack shown;
    private int shownSlot;
    private int shownAmount;
    private long shownTick;

    /** The hole points this way. */
    public final ForgeDirection hole() {
        return ForgeDirection.getOrientation(getBlockMetadata());
    }

    /** The device at the back, null = none. Only on the server. */
    public abstract Device device();

    /** Something may have changed next door. */
    abstract void checkSoon();

    /**
     * Passes a question on to the device.
     *
     * @param fluid    the plug has to be set like this for it
     * @param fallback the answer if it is not, if there is no device or if the slot does not exist there
     */
    private <T> T ask(boolean fluid, T fallback, Function<Device, T> question) {
        if (isAsking || worldObj == null || worldObj.isRemote || settings.fluid() != fluid) return fallback;
        Device device = device();
        if (device == null || !settings.worksOn(device)) return fallback;
        isAsking = true;
        try {
            return question.apply(device);
        } finally {
            isAsking = false;
        }
    }

    // region Items

    private interface SlotQuestion<T> {

        /** @param index the slot in the device */
        T ask(Device device, int index);
    }

    /** @param slot at the hole */
    private <T> T atSlot(int slot, T fallback, SlotQuestion<T> question) {
        return ask(false, fallback, device -> {
            int index = settings.all() ? device.index(false, settings.output(), slot + 1) : settings.index();
            return index < 0 ? fallback : question.ask(device, index);
        });
    }

    @Override
    public int getSizeInventory() {
        return settings.all() ? ask(false, ONE_SLOT.length, device -> device.count(false, settings.output()))
            : ONE_SLOT.length;
    }

    @Override
    public int[] getAccessibleSlotsFromSide(int side) {
        if (settings.fluid() || side != hole().ordinal()) return NO_SLOT;
        int count = getSizeInventory();
        if (allSlots.length != count) {
            allSlots = IntStream.range(0, count)
                .toArray();
        }
        return allSlots;
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        if (settings.output() || stack == null) return false;
        return atSlot(
            slot,
            false,
            (device, index) -> device.canInsert(index, stack) && !belongsOnStack(device, index, stack));
    }

    /**
     * With "All" an empty slot stays closed as long as some of this item still fits on a stack elsewhere. That is
     * because hoppers simply take the first slot that says yes.
     */
    private boolean belongsOnStack(Device device, int index, ItemStack stack) {
        if (!settings.all() || device.contents(index) != null) return false;
        long now = worldObj.getTotalWorldTime();
        if (searchedItem == null || searchedTick != now || !isSame(searchedItem, stack)) {
            searchedItem = stack.copy();
            searchedTick = now;
            partialStackFound = hasPartialStack(device, stack);
        }
        return partialStackFound;
    }

    private static boolean hasPartialStack(Device device, ItemStack stack) {
        int full = Math.min(
            stack.getMaxStackSize(),
            device.inventory()
                .getInventoryStackLimit());
        for (int number = 1; number <= device.count(false, false); number++) {
            ItemStack contents = device.contents(device.index(false, false, number));
            if (contents != null && contents.stackSize < full && isSame(contents, stack)) return true;
        }
        return false;
    }

    private static boolean isSame(ItemStack first, ItemStack second) {
        return first.isItemEqual(second) && ItemStack.areItemStackTagsEqual(first, second);
    }

    @Override
    public boolean canInsertItem(int slot, ItemStack stack, int side) {
        return side == hole().ordinal() && isItemValidForSlot(slot, stack);
    }

    @Override
    public boolean canExtractItem(int slot, ItemStack stack, int side) {
        return side == hole().ordinal() && settings.output()
            && stack != null
            && atSlot(slot, false, (device, index) -> device.canExtract(index, stack));
    }

    /** Hoppers raise the amount directly on this stack. So it must not be a copy. */
    @Override
    public ItemStack getStackInSlot(int slot) {
        shown = atSlot(slot, null, Device::contents);
        if (shown != null) {
            shownSlot = slot;
            shownAmount = shown.stackSize;
            shownTick = worldObj.getTotalWorldTime();
        }
        return shown;
    }

    /**
     * Some devices only show a copy themselves, such as the crafting table of Logistics Pipes. What a hopper adds there
     * would otherwise be gone.
     */
    private void writeBack() {
        ItemStack stack = shown;
        shown = null;
        if (stack == null || stack.stackSize <= shownAmount || shownTick != worldObj.getTotalWorldTime()) {
            return;
        }
        atSlot(shownSlot, null, (device, index) -> {
            ItemStack actual = device.contents(index);
            if (actual != null && actual != stack && actual.stackSize == shownAmount && isSame(actual, stack)) {
                device.inventory()
                    .setInventorySlotContents(index, stack);
            }
            return null;
        });
    }

    @Override
    public ItemStack decrStackSize(int slot, int amount) {
        searchedItem = null;
        shown = null;
        return atSlot(
            slot,
            null,
            (device, index) -> device.inventory()
                .decrStackSize(index, amount));
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        searchedItem = null;
        shown = null;
        atSlot(slot, null, (device, index) -> {
            device.inventory()
                .setInventorySlotContents(index, stack);
            return null;
        });
    }

    /** Something has changed in the slot of the device, so the device has to save. */
    @Override
    public void markDirty() {
        searchedItem = null;
        writeBack();
        ask(false, null, device -> {
            device.inventory()
                .markDirty();
            return null;
        });
    }

    /** Saves the plug itself. */
    protected final void save() {
        super.markDirty();
    }

    @Override
    public int getInventoryStackLimit() {
        return ask(
            false,
            64,
            device -> device.inventory()
                .getInventoryStackLimit());
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        return null;
    }

    @Override
    public String getInventoryName() {
        return "tile." + DayIoPlug.MOD_ID + "." + DayIoPlugBlocks.IOPLUG + ".name";
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    /** There is no window with places for items. */
    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return false;
    }

    @Override
    public void openInventory() {}

    @Override
    public void closeInventory() {}

    // endregion
    // region Fluid

    private boolean isTank(ForgeDirection side, boolean output) {
        return settings.fluid() && settings.output() == output && side == hole();
    }

    @Override
    public FluidTankInfo[] getTankInfo(ForgeDirection side) {
        if (!settings.fluid() || side != hole()) return NO_TANK;
        FluidTankInfo[] tanks = ask(true, NO_TANK, settings.output() ? this::selectedTank : Device::allTanks);
        return tanks.length == 0 ? EMPTY_TANK : tanks;
    }

    private FluidTankInfo[] selectedTank(Device device) {
        FluidTankInfo[] tanks = device.outputTanks();
        int index = settings.index();
        return index < tanks.length ? new FluidTankInfo[] { tanks[index] } : NO_TANK;
    }

    @Override
    public boolean canFill(ForgeDirection side, Fluid fluid) {
        return isTank(side, false);
    }

    @Override
    public int fill(ForgeDirection side, FluidStack inflow, boolean doIt) {
        if (inflow == null || !isTank(side, false)) return 0;
        return ask(true, 0, device -> device.fill(inflow, doIt));
    }

    @Override
    public boolean canDrain(ForgeDirection side, Fluid fluid) {
        return isTank(side, true);
    }

    @Override
    public FluidStack drain(ForgeDirection side, FluidStack wanted, boolean doIt) {
        FluidStack offer = wanted == null ? null : drain(side, wanted.amount, false);
        return offer == null || !offer.isFluidEqual(wanted) ? null : drain(side, wanted.amount, doIt);
    }

    @Override
    public FluidStack drain(ForgeDirection side, int amount, boolean doIt) {
        if (!isTank(side, true)) return null;
        return ask(true, null, device -> device.take(settings.index(), amount, doIt));
    }

    // endregion
    // region Questions before connecting

    /** Item pipes from GregTech ask here. The plug cannot forbid it to them, it can only clean up afterwards. */
    @Override
    public <T> T getCapability(@NotNull Class<T> capability, @NotNull ForgeDirection side) {
        if (capability == ItemIO.class) checkSoon();
        return null;
    }

    /** Pipes from BuildCraft and Logistics Pipes ask here, separately for items and fluid. */
    @Override
    @Optional.Method(modid = BUILDCRAFT)
    public ConnectOverride overridePipeConnection(IPipeTile.PipeType pipe, ForgeDirection side) {
        IPipeTile.PipeType matching = settings.fluid() ? IPipeTile.PipeType.FLUID : IPipeTile.PipeType.ITEM;
        return side == hole() && pipe == matching ? ConnectOverride.DEFAULT : ConnectOverride.DISCONNECT;
    }

    // endregion
}
