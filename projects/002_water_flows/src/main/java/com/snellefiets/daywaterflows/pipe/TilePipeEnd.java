package com.snellefiets.daywaterflows.pipe;

import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

import com.snellefiets.daylib.api.FluidConnection;
import com.snellefiets.daywaterflows.DayWaterFlows;
import com.snellefiets.daywaterflows.config.PipeConfig;
import com.snellefiets.daywaterflows.flow.ChunkData;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;
import com.snellefiets.daywaterflows.overworld.Overworld;

import gregtech.api.interfaces.tileentity.ITurnable;

/**
 * Intake or outlet. The opening is in the metadata of the block. All other sides report a tank, that is where the pipes
 * attach.
 */
public abstract class TilePipeEnd extends TileEntity implements IFluidHandler, ITurnable {

    private static final FluidTankInfo[] NO_TANK = {};
    /** An odd number, so that neighbors in every direction get another tick. */
    private static final int MIX = 31;
    private static final int LONGEST_SHIFT = 100;

    /** Only counts on the server. */
    private int ticks;

    abstract SmallTank buffer();

    /** Only on the server. */
    public abstract PipeEndReport report();

    /** Once per cycle. */
    abstract void work();

    /** This many L are in the tank right now. */
    public final int liters() {
        return buffer().liters();
    }

    // region Tick

    /** Shifted depending on the place, so that not all of them calculate in the same tick. */
    @Override
    public void validate() {
        super.validate();
        ticks = Math.floorMod(MIX * (MIX * xCoord + yCoord) + zCoord, LONGEST_SHIFT);
    }

    @Override
    public void updateEntity() {
        if (!worldObj.isRemote) {
            ticks++;
            if (isDue(PipeConfig.ticksPerStep)) {
                work();
            }
        }
    }

    final boolean isDue(int interval) {
        return ticks % interval == 0;
    }

    // endregion
    // region Opening

    /** A tank or a machine, otherwise the block itself with what is in it in the world. */
    final Counterpart inFront() {
        ForgeDirection there = getFrontFacing();
        int x = xCoord + there.offsetX;
        int y = yCoord + there.offsetY;
        int z = zCoord + there.offsetZ;
        if (worldObj.blockExists(x, y, z) && worldObj.getTileEntity(x, y, z) instanceof IFluidHandler tank) {
            return Tank.at(tank, there.getOpposite());
        }
        return new OpenWater(worldObj, x, y, z);
    }

    // ITurnable: this tells GregTech to draw its grid while the wrench is held
    @Override
    public final ForgeDirection getFrontFacing() {
        return ForgeDirection.getOrientation(getBlockMetadata());
    }

    @Override
    public final ForgeDirection getBackFacing() {
        return getFrontFacing().getOpposite();
    }

    @Override
    public final void setFrontFacing(ForgeDirection side) {
        if (isValidFacing(side)) {
            worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, side.ordinal(), 3);
        }
    }

    /** The opening cannot be turned onto a connected pipe. */
    @Override
    public final boolean isValidFacing(ForgeDirection side) {
        return side != ForgeDirection.UNKNOWN && side != getFrontFacing()
            && !FluidConnection.isConnected(worldObj, xCoord, yCoord, zCoord, side);
    }

    /** If only the opening turns, everything else stays as it is. */
    @Override
    public final boolean shouldRefresh(Block before, Block after, int metaBefore, int metaAfter, World world, int x,
        int y, int z) {
        return before != after;
    }

    // endregion
    // region Tank to the outside

    final boolean isPipeSide(ForgeDirection side) {
        return side != getFrontFacing();
    }

    @Override
    public boolean canFill(ForgeDirection side, Fluid fluid) {
        return fluid != null && fill(side, new FluidStack(fluid, 1), false) > 0;
    }

    @Override
    public boolean canDrain(ForgeDirection side, Fluid fluid) {
        return fluid != null && drain(side, new FluidStack(fluid, 1), false) != null;
    }

    @Override
    public final FluidStack drain(ForgeDirection side, FluidStack resource, boolean doDrain) {
        return resource != null && resource.isFluidEqual(contents()) ? drain(side, resource.amount, doDrain) : null;
    }

    /** This tells a pipe of GregTech whether it may connect. */
    @Override
    public final FluidTankInfo[] getTankInfo(ForgeDirection side) {
        return isPipeSide(side) ? new FluidTankInfo[] { new FluidTankInfo(contents(), SmallTank.CAPACITY) } : NO_TANK;
    }

    /** {@code null} if it is empty or this liquid no longer exists. */
    final FluidStack contents() {
        String liquid = buffer().liquid();
        Fluid fluid = liquid == null ? null : FluidRegistry.getFluid(liquid);
        return fluid == null ? null : new FluidStack(fluid, buffer().liters());
    }

    // endregion
    // region Saving and breaking

    final void markChanged() {
        worldObj.markTileEntityChunkModified(xCoord, yCoord, zCoord, this);
    }

    /**
     * The block disappears. Whole steps stay where it was, a rest below that is lost. Outside the Overworld there are
     * no eighths, everything is gone there.
     */
    final void spill() {
        int steps = buffer().wholeSteps();
        Overworld overworld = Overworld.of(worldObj);
        if (overworld == null || steps == 0) {
            return;
        }
        String name = buffer().liquid();
        FlowingLiquid liquid = FlowingLiquids.of(name);
        ChunkData data = overworld.flow.chunk(xCoord >> 4, zCoord >> 4);
        if (data != null && liquid == null) {
            data.leftovers.rememberForeign(name, ChunkData.spot(xCoord, yCoord, zCoord), steps);
        } else if (data == null || !overworld.leftovers.remember(liquid, xCoord, yCoord, zCoord, steps)) {
            DayWaterFlows.LOG.warn("{} steps of {} lost at {} {} {}", steps, name, xCoord, yCoord, zCoord);
        }
        buffer().empty();
    }

    @Override
    public final void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        buffer().read(nbt);
    }

    @Override
    public final void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        buffer().write(nbt);
    }

    // endregion
}
