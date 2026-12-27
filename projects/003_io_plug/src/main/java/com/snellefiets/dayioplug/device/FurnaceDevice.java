package com.snellefiets.dayioplug.device;

import java.util.EnumSet;
import java.util.Set;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;

import com.snellefiets.dayioplug.DayIoPlug;

import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.common.tileentities.machines.multi.MTEBrickedBlastFurnace;
import gregtech.common.tileentities.machines.multi.MTECokeOven;

/**
 * Bricked Blast Furnace or Coke Oven. Both say no to every pipe, so the plug accesses the slots directly, just like a
 * player in the window of the furnace.
 */
public final class FurnaceDevice extends Device {

    private static final FluidTankInfo[] NO_TANKS = {};
    /** For these furnaces the log already says that they no longer match. */
    private static final Set<FurnacePlan> REPORTED = EnumSet.noneOf(FurnacePlan.class);

    private final World world;
    private final FurnacePlan plan;
    private final int[] position;
    /** The brick the plug sits on, measured from the controller. */
    private final int dx;
    private final int dy;
    private final int dz;

    /** The controller when it was last looked up. null = gone or not loaded. */
    private IGregTechTileEntity controller;

    /** @param position of the controller, seen from the plug. It tells the plug which furnace was its own */
    FurnaceDevice(IGregTechTileEntity controller, FurnacePlan plan, int[] position, int brickX, int brickY,
        int brickZ) {
        super(
            (TileEntity) controller,
            NeighborDevice.type((TileEntity) controller, controller.getMetaTileEntity(), slots(plan)));
        world = controller.getWorld();
        this.plan = plan;
        this.position = position;
        dx = brickX - x;
        dy = brickY - y;
        dz = brickZ - z;
    }

    private static int slots(FurnacePlan plan) {
        return plan.inputs + plan.outputs;
    }

    @Override
    public int[] furnacePosition() {
        return position;
    }

    /** The center of the furnace at the height of the controller, measured from the brick: x, y, z. */
    public int[] center() {
        ForgeDirection front = controller.getFrontFacing();
        return new int[] { -front.offsetX - dx, -dy, -front.offsetZ - dz };
    }

    /** The controller may have been removed or turned since the last time. */
    void lookUpController() {
        controller = world.blockExists(x, y, z) && world.getTileEntity(x, y, z) instanceof IGregTechTileEntity tile
            && FurnacePlan.of(tile.getMetaTileEntity()) == plan ? tile : null;
    }

    /** Does the brick belong to this furnace, as last looked up? The furnace may be unfinished. */
    boolean hasBrick() {
        if (controller == null || !plan.contains(controller.getFrontFacing(), dx, dy, dz)) return false;
        boolean atController = dx == 0 && dy == 0 && dz == 0;
        return atController
            || plan.isBrick(world.getBlock(x + dx, y + dy, z + dz), world.getBlockMetadata(x + dx, y + dy, z + dz));
    }

    /** The furnace itself keeps track of whether its wall is complete. */
    @Override
    public boolean isStillThere() {
        lookUpController();
        return hasBrick() && isComplete() && isFullyLoaded() && slotsMatch();
    }

    private boolean isComplete() {
        IMetaTileEntity furnace = controller.getMetaTileEntity();
        return furnace instanceof MTEBrickedBlastFurnace bbf ? bbf.mMachine : ((MTECokeOven) furnace).mMachine;
    }

    private boolean isFullyLoaded() {
        ForgeDirection front = controller.getFrontFacing();
        int centerX = x - front.offsetX;
        int centerZ = z - front.offsetZ;
        return world.checkChunksExist(centerX - 1, y, centerZ - 1, centerX + 1, y, centerZ + 1);
    }

    /** If an update of GregTech has changed the slots, nothing should end up in the wrong one. */
    private boolean slotsMatch() {
        int found = controller.getSizeInventory();
        if (found == slots(plan)) return true;
        if (REPORTED.add(plan)) {
            DayIoPlug.LOG
                .error("{} has {} slots instead of {}. The IO-Plug leaves it alone.", plan, found, slots(plan));
        }
        return false;
    }

    // region Items

    @Override
    protected SlotMap slots() {
        return SlotMap.fixed(0, plan.inputs, plan.inputs, plan.outputs);
    }

    @Override
    public IInventory inventory() {
        return controller;
    }

    @Override
    public ItemStack contents(int slot) {
        return slot < 0 || slot >= slots(plan) ? null : controller.getStackInSlot(slot);
    }

    @Override
    public boolean canInsert(int slot, ItemStack stack) {
        return slot < plan.inputs;
    }

    @Override
    public boolean canExtract(int slot, ItemStack stack) {
        return slot >= plan.inputs;
    }

    // endregion
    // region Fluid, only the creosote in the Coke Oven

    @Override
    public FluidTankInfo[] allTanks() {
        return controller.getMetaTileEntity() instanceof MTECokeOven furnace
            ? new FluidTankInfo[] { new FluidTankInfo(furnace.getFluid(), MTECokeOven.FLUID_CAPACITY) }
            : NO_TANKS;
    }

    @Override
    public FluidTankInfo[] outputTanks() {
        return allTanks();
    }

    @Override
    protected boolean acceptsFluid() {
        return false;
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
        return controller.getMetaTileEntity() instanceof MTECokeOven furnace && wanted.isFluidEqual(furnace.getFluid())
            ? furnace.drain(ForgeDirection.UNKNOWN, wanted.amount, doIt)
            : null;
    }

    // endregion
}
