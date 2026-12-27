package com.snellefiets.dayioplug.device;

import java.util.BitSet;

import net.minecraft.block.Block;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEBasicTank;

/** Any ordinary device right behind the plug. */
final class NeighborDevice extends Device implements Questions {

    private static final FluidTankInfo[] NO_TANKS = {};

    /** Some turn off their ticking right away and never tell anything about fluids. The plug waits this long for it. */
    private static final int PATIENCE_TICKS = 100;

    private final TileEntity tile;
    /** The other half of a double chest, otherwise null. */
    private final TileEntityChest partner;
    /** With GregTech the actual machine, otherwise null. */
    private final IMetaTileEntity machine;

    /** null = has no slots. */
    private final ItemAccess items;
    /** null = has no tank. */
    private final TankAccess tanks;

    /** How many slots there were when the plug found the device. */
    private final int slotCount;
    private final long foundAt;
    private Findings findings;

    NeighborDevice(TileEntity tile, TileEntityChest partner, IMetaTileEntity machine) {
        super(tile, type(tile, machine, slotCount(tile) + slotCount(partner)));
        this.tile = tile;
        this.partner = partner;
        this.machine = machine;
        slotCount = slotCount(tile) + slotCount(partner);
        foundAt = now();

        CrashGuard guard = new CrashGuard(this::model);
        IInventory inventory = tile instanceof IInventory own ? own : null;
        if (partner != null) inventory = Chests.combine((TileEntityChest) tile, partner);
        items = inventory == null ? null : new ItemAccess(inventory, this::now, guard);
        tanks = tile instanceof IFluidHandler own ? new TankAccess(own, guard) : null;
    }

    private static int slotCount(TileEntity tile) {
        return tile instanceof IInventory inventory ? inventory.getSizeInventory() : 0;
    }

    int slotCount() {
        return slotCount;
    }

    private long now() {
        return tile.getWorldObj()
            .getTotalWorldTime();
    }

    // region Recognizing it again

    /** The class, with GregTech also the machine number, and the number of slots. It is in the save of every plug. */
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
            // Not through the CrashGuard, it asks for the model itself
            variant = 0;
        }
        return className(tile, machine) + "@" + Block.getIdFromBlock(block) + ":" + variant;
    }

    @Override
    public boolean isStillThere() {
        if (!isPresent(tile) || partner != null && !isPresent(partner)) return false;
        if (tile instanceof TileEntityChest chest && Chests.partner(chest) != partner) return false;
        // In some devices new slots appear along with the contents
        if (items != null && inventory().getSizeInventory() != slotCount) return false;
        return !(tile instanceof IGregTechTileEntity gregTech) || gregTech.getMetaTileEntity() == machine;
    }

    private static boolean isPresent(TileEntity tile) {
        World world = tile.getWorldObj();
        return !tile.isInvalid() && world.blockExists(tile.xCoord, tile.yCoord, tile.zCoord)
            && world.getTileEntity(tile.xCoord, tile.yCoord, tile.zCoord) == tile;
    }

    // endregion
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

    @Override
    public SlotMap fixedSlots() {
        return items == null ? SlotMap.fixed(0, 0, 0, 0) : KnownDevices.fixedSlots(tile, machine, slotCount);
    }

    @Override
    public boolean neverAccepts() {
        return KnownDevices.neverAccepts(machine);
    }

    @Override
    public boolean answersYet() {
        return tanks == null || !KnownDevices.isStartingUp(tile) || now() - foundAt > PATIENCE_TICKS;
    }

    // endregion
    // region Items

    @Override
    public IInventory inventory() {
        return items == null ? null : items.inventory();
    }

    @Override
    public BitSet reachable() {
        return items == null ? new BitSet() : items.reachable();
    }

    @Override
    public ItemStack contents(int slot) {
        return items == null ? null : items.contents(slot);
    }

    @Override
    public boolean canInsert(int slot, ItemStack stack) {
        return items != null && items.canInsert(slot, stack);
    }

    @Override
    public boolean canExtract(int slot, ItemStack stack) {
        return items != null && items.canExtract(slot, stack);
    }

    // endregion
    // region Fluid

    @Override
    protected boolean acceptsFluid() {
        return tanks != null && findings().acceptsFluid(this);
    }

    @Override
    public FluidTankInfo[] allTanks() {
        return tanks == null ? NO_TANKS : tanks.tanks();
    }

    @Override
    public FluidTankInfo[] outputTanks() {
        return tanks != null && findings().givesFluid(this) ? possibleOutputTanks() : NO_TANKS;
    }

    @Override
    public FluidTankInfo[] possibleOutputTanks() {
        MTEBasicTank separate = KnownDevices.withSeparateTanks(machine);
        return separate == null ? allTanks() : KnownDevices.resultTank(separate);
    }

    @Override
    protected FluidStack inputContents() {
        if (tanks == null) return null;
        MTEBasicTank separate = KnownDevices.withSeparateTanks(machine);
        return separate != null && separate.getCapacity() > 0 ? separate.getFillableStack() : tanks.firstContents();
    }

    @Override
    public boolean canInsertFluid(Fluid fluid) {
        return tanks != null && tanks.canInsert(fluid);
    }

    @Override
    public boolean canExtractFluid(FluidStack contents) {
        return tanks != null && tanks.canExtract(contents);
    }

    @Override
    public int fill(FluidStack inflow, boolean doIt) {
        return tanks.fill(inflow, doIt);
    }

    @Override
    protected FluidStack take(FluidStack wanted, boolean doIt) {
        return tanks.take(wanted, doIt);
    }

    // endregion
}
