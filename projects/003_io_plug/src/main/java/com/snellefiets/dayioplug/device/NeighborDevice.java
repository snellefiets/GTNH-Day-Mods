package com.snellefiets.dayioplug.device;

import java.util.Arrays;
import java.util.BitSet;

import net.minecraft.block.Block;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

import cpw.mods.fml.common.Loader;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEBasicMachine;
import gregtech.api.metatileentity.implementations.MTEBasicTank;
import gregtech.api.metatileentity.implementations.MTEHatchOutputBus;
import gregtech.common.tileentities.machines.outputme.MTEHatchOutputBusME;

/**
 * Any ordinary device. The plug asks it like a pipe would, but on all six sides: it does not matter on which one it
 * sits. If a foreign device crashes on a question, that counts as a no.
 */
final class NeighborDevice extends Device {

    private static final int SIDES = ForgeDirection.VALID_DIRECTIONS.length;
    private static final FluidTankInfo[] NO_TANKS = {};

    private static final boolean HAS_ENDER_IO = Loader.isModLoaded("EnderIO");

    /**
     * From Avaritiaddons. Its last slot is only for dropping things in, what goes in there is in another slot
     * afterwards.
     */
    private static final String INFINITY_CHEST = "wanion.avaritiaddons.block.chest.infinity.TileEntityInfinityChest";

    /** Devices from GregTech tell nothing about fluids in the first ticks after loading. */
    private static final int STARTUP_TICKS = 5;

    /** Some turn off their ticking right away and never tell anything. The plug waits this long for it. */
    private static final int PATIENCE_TICKS = 100;

    /** The plug offers this many L as a sample. Some machines refuse a drop of steam. */
    private static final int SAMPLE_LITERS = 1000;

    private final TileEntity tile;
    /** The other half of a double chest, otherwise null. */
    private final TileEntityChest partner;
    /** With GregTech the actual machine, otherwise null. */
    private final IMetaTileEntity machine;

    /** null = has none. */
    private final IInventory inventory;
    /** null = no rules per side, all slots are accessible. */
    private final ISidedInventory sideRules;
    /** null = has none. */
    private final IFluidHandler tank;

    /** This many slots there were when the plug found the device. */
    private final int slotCount;
    private final long foundAt;

    /** Per side the slots that are accessible, read once per tick. */
    private final BitSet[] accessible = new BitSet[SIDES];
    private long accessibleTick = Long.MIN_VALUE;
    /** Slots that keep asking themselves endlessly when asked about an item. That takes time, so only once. */
    private final BitSet endless = new BitSet();

    private Findings findings;

    NeighborDevice(TileEntity tile, TileEntityChest partner, IMetaTileEntity machine) {
        super(tile, type(tile, machine, slotCount(tile) + slotCount(partner)));
        slotCount = slotCount(tile) + slotCount(partner);
        foundAt = tile.getWorldObj()
            .getTotalWorldTime();
        this.tile = tile;
        this.partner = partner;
        this.machine = machine;
        if (partner != null) {
            inventory = Chests.combine((TileEntityChest) tile, partner);
        } else {
            inventory = tile instanceof IInventory ownInventory ? ownInventory : null;
        }
        sideRules = inventory instanceof ISidedInventory rules ? rules : null;
        tank = tile instanceof IFluidHandler ownTank ? ownTank : null;
    }

    /** The class, with GregTech also the machine number, and the number of slots. */
    static String type(TileEntity tile, IMetaTileEntity machine, int slots) {
        return className(tile, machine) + "/" + slots;
    }

    private static String className(TileEntity tile, IMetaTileEntity machine) {
        String name = tile.getClass()
            .getName();
        return machine == null ? name
            : name + "#"
                + machine.getBaseMetaTileEntity()
                    .getMetaTileID();
    }

    /** Some mods have a single class for very different devices. Only the block tells which one it is. */
    String model() {
        Block block = tile.getBlockType();
        int variant;
        try {
            // Not the metadata itself, in many blocks it only holds the direction
            variant = block.damageDropped(tile.getBlockMetadata());
        } catch (RuntimeException | LinkageError | StackOverflowError error) {
            variant = 0;
        }
        return className(tile, machine) + "@" + Block.getIdFromBlock(block) + ":" + variant;
    }

    int slotCount() {
        return slotCount;
    }

    private static int slotCount(TileEntity tile) {
        return tile instanceof IInventory inventory ? inventory.getSizeInventory() : 0;
    }

    @Override
    public boolean isStillThere() {
        if (!isPresent(tile) || partner != null && !isPresent(partner)) return false;
        if (tile instanceof TileEntityChest chest && Chests.partner(chest) != partner) return false;
        // In some devices new slots appear along with the contents
        if (inventory != null && inventory.getSizeInventory() != slotCount) return false;
        return !(tile instanceof IGregTechTileEntity gregTech) || gregTech.getMetaTileEntity() == machine;
    }

    private static boolean isPresent(TileEntity tile) {
        World world = tile.getWorldObj();
        return !tile.isInvalid() && world.blockExists(tile.xCoord, tile.yCoord, tile.zCoord)
            && world.getTileEntity(tile.xCoord, tile.yCoord, tile.zCoord) == tile;
    }

    // region Findings

    private Findings findings() {
        if (findings == null) findings = SlotChecker.findings(this);
        return findings;
    }

    @Override
    protected SlotMap slots() {
        return findings().slots();
    }

    @Override
    public boolean isStorage() {
        return findings().isStorage(this);
    }

    @Override
    public void askAgain(ItemStack... carried) {
        findings().askAgain(this, carried);
    }

    @Override
    public boolean isBeingChecked() {
        if (!answersYet()) return true;
        SlotChecker.enqueue(findings(), this);
        return findings().isUnfinished();
    }

    /** Is it fixed what is input and what is output, as in machines from GregTech? null = the plug has to ask. */
    SlotMap fixedSlots() {
        if (inventory == null) return SlotMap.fixed(0, 0, 0, 0);
        if (machine instanceof MTEBasicMachine m) {
            return SlotMap.fixed(m.getInputSlot(), m.mInputSlotCount, m.getOutputSlot(), m.mOutputItems.length);
        }
        if (INFINITY_CHEST.equals(
            tile.getClass()
                .getName())) {
            return SlotMap.fixed(0, slotCount - 1, 0, slotCount - 1);
        }
        return HAS_ENDER_IO ? EnderSlots.of(tile) : null;
    }

    /** If this is certain from the start, the plug skips the thorough check. */
    boolean neverAccepts() {
        // The one for ME has a slot for the storage cell
        return machine instanceof MTEHatchOutputBus && !(machine instanceof MTEHatchOutputBusME);
    }

    // endregion
    // region Items

    /** Slots that the device makes accessible on any side. */
    BitSet reachable() {
        BitSet slots = new BitSet();
        if (sideRules == null) {
            slots.set(0, inventory.getSizeInventory());
        } else {
            for (int side = 0; side < SIDES; side++) slots.or(accessible(side));
        }
        for (int slot = slots.nextSetBit(0); slot >= 0; slot = slots.nextSetBit(slot + 1)) {
            if (!exists(slot)) slots.clear(slot);
        }
        return slots;
    }

    /** If just looking into the slot crashes, it is no good for items either. */
    private boolean exists(int slot) {
        try {
            inventory.getStackInSlot(slot);
            return true;
        } catch (RuntimeException | LinkageError | StackOverflowError error) {
            return false;
        }
    }

    private BitSet accessible(int side) {
        long now = tile.getWorldObj()
            .getTotalWorldTime();
        if (accessibleTick != now) {
            accessibleTick = now;
            for (int i = 0; i < SIDES; i++) accessible[i] = readAccessible(i);
        }
        return accessible[side];
    }

    private BitSet readAccessible(int side) {
        BitSet slots = new BitSet();
        try {
            int[] given = sideRules.getAccessibleSlotsFromSide(side);
            int slotCount = inventory.getSizeInventory();
            for (int slot : given == null ? new int[0] : given) {
                if (slot >= 0 && slot < slotCount) slots.set(slot);
            }
        } catch (RuntimeException | LinkageError | StackOverflowError error) {
            slots.clear();
        }
        return slots;
    }

    @Override
    public IInventory inventory() {
        return inventory;
    }

    @Override
    public ItemStack contents(int slot) {
        if (inventory == null || slot < 0 || slot >= inventory.getSizeInventory()) return null;
        try {
            return inventory.getStackInSlot(slot);
        } catch (RuntimeException | LinkageError | StackOverflowError error) {
            return null;
        }
    }

    @Override
    public boolean canInsert(int slot, ItemStack stack) {
        if (endless.get(slot)) return false;
        try {
            if (!inventory.isItemValidForSlot(slot, stack)) return false;
            if (sideRules == null) return true;
            for (int side = 0; side < SIDES; side++) {
                if (accessible(side).get(slot) && sideRules.canInsertItem(slot, stack, side)) return true;
            }
        } catch (StackOverflowError error) {
            endless.set(slot);
            return false;
        } catch (RuntimeException | LinkageError error) {
            return false;
        }
        return false;
    }

    @Override
    public boolean canExtract(int slot, ItemStack stack) {
        if (sideRules == null) return true;
        try {
            for (int side = 0; side < SIDES; side++) {
                if (accessible(side).get(slot) && sideRules.canExtractItem(slot, stack, side)) return true;
            }
        } catch (RuntimeException | LinkageError | StackOverflowError error) {
            return false;
        }
        return false;
    }

    // endregion
    // region Fluid

    /** Does the device tell anything about fluids yet? */
    boolean answersYet() {
        if (tank == null || !(tile instanceof IGregTechTileEntity gregTech) || gregTech.getTimer() > STARTUP_TICKS) {
            return true;
        }
        return tile.getWorldObj()
            .getTotalWorldTime() - foundAt > PATIENCE_TICKS;
    }

    @Override
    protected boolean acceptsFluid() {
        return tank != null && findings().acceptsFluid(this);
    }

    @Override
    public FluidTankInfo[] outputTanks() {
        return tank != null && findings().givesFluid(this) ? possibleOutputTanks() : NO_TANKS;
    }

    /** If GregTech separates ingredient and result, only the tank with the result counts. */
    FluidTankInfo[] possibleOutputTanks() {
        if (!(machine instanceof MTEBasicTank gregTech) || !gregTech.isDrainableStackSeparate()) return allTanks();
        if (gregTech.getCapacity() <= 0 || !makesFluid(gregTech)) return NO_TANKS;
        return new FluidTankInfo[] { new FluidTankInfo(gregTech.getDrainableStack(), gregTech.getCapacity()) };
    }

    /** Does this machine have any recipes with a fluid result at all? */
    private static boolean makesFluid(MTEBasicTank machine) {
        return !(machine instanceof MTEBasicMachine m) || m.getRecipeMap() == null
            || m.getRecipeMap()
                .getFrontend()
                .getUIProperties().maxFluidOutputs > 0;
    }

    @Override
    public FluidTankInfo[] allTanks() {
        if (tank == null) return NO_TANKS;
        FluidTankInfo[] most = NO_TANKS;
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            FluidTankInfo[] tanks = tanks(side);
            if (tanks.length > most.length) most = tanks;
        }
        return most;
    }

    private FluidTankInfo[] tanks(ForgeDirection side) {
        try {
            FluidTankInfo[] reported = tank.getTankInfo(side);
            if (reported == null) return NO_TANKS;
            int valid = 0;
            FluidTankInfo[] tanks = new FluidTankInfo[reported.length];
            for (FluidTankInfo info : reported) {
                if (info != null && info.capacity > 0) tanks[valid++] = info;
            }
            return Arrays.copyOf(tanks, valid);
        } catch (RuntimeException | LinkageError | StackOverflowError error) {
            return NO_TANKS;
        }
    }

    @Override
    protected FluidStack inputContents() {
        if (tank == null) return null;
        if (machine instanceof MTEBasicTank gregTech && gregTech.isDrainableStackSeparate()
            && gregTech.getCapacity() > 0) {
            return gregTech.getFillableStack();
        }
        for (FluidTankInfo info : allTanks()) {
            if (info.fluid != null && info.fluid.amount > 0) return info.fluid;
        }
        return null;
    }

    boolean canInsertFluid(Fluid fluid) {
        try {
            return fill(new FluidStack(fluid, SAMPLE_LITERS), false) > 0;
        } catch (RuntimeException | LinkageError | StackOverflowError error) {
            return false;
        }
    }

    boolean canExtractFluid(FluidStack contents) {
        try {
            return take(contents, false) != null;
        } catch (RuntimeException | LinkageError | StackOverflowError error) {
            return false;
        }
    }

    @Override
    public int fill(FluidStack inflow, boolean doIt) {
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            int taken = tank.fill(side, inflow.copy(), doIt);
            if (taken > 0) return taken;
        }
        return 0;
    }

    /** Some devices can only be asked for an amount, not for a fluid. Hence two questions. */
    @Override
    protected FluidStack take(FluidStack wanted, boolean doIt) {
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            FluidStack offer = tank.drain(side, wanted.copy(), false);
            if (isWanted(offer, wanted)) return doIt ? tank.drain(side, wanted.copy(), true) : offer;
            offer = tank.drain(side, wanted.amount, false);
            if (isWanted(offer, wanted)) return doIt ? tank.drain(side, wanted.amount, true) : offer;
        }
        return null;
    }

    private static boolean isWanted(FluidStack offer, FluidStack wanted) {
        return offer != null && offer.amount > 0 && offer.isFluidEqual(wanted);
    }

    // endregion
}
