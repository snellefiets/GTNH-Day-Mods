package com.snellefiets.daywaterflows.pipe;

import java.util.List;

import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidHandler;

import com.snellefiets.daylib.api.FluidConnection;
import com.snellefiets.daylib.api.IPowerUnit;
import com.snellefiets.daylib.api.PowerUnits;

/** Takes in water in front of its opening and pushes it into everything that is connected. */
public class TileWaterIntake extends TilePipeEnd {

    /** The pipes of GregTech also distribute this often. Less often, less would get through full pipes. */
    private static final int TICKS_PER_PUSH = 5;

    private final IntakeLogic logic = new IntakeLogic(PipeSettings.CURRENT);
    private final TakingTurns turns = new TakingTurns(ForgeDirection.VALID_DIRECTIONS.length);

    @Override
    SmallTank buffer() {
        return logic.buffer;
    }

    @Override
    public PipeEndReport report() {
        return logic.report(inFront(), units(), isConnected());
    }

    private List<IPowerUnit> units() {
        return PowerUnits.touching(worldObj, xCoord, yCoord, zCoord);
    }

    @Override
    public void updateEntity() {
        super.updateEntity();
        if (!worldObj.isRemote && isDue(TICKS_PER_PUSH)) {
            push();
        }
    }

    @Override
    void work() {
        if (logic.work(inFront(), units(), isConnected()) > 0) {
            markChanged();
        }
    }

    private boolean isConnected() {
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            if (target(side) != null) {
                return true;
            }
        }
        return false;
    }

    /** A unit has a tank too, but only for steam. */
    private IFluidHandler target(ForgeDirection side) {
        IFluidHandler target = isPipeSide(side) ? FluidConnection.target(worldObj, xCoord, yCoord, zCoord, side) : null;
        return target instanceof IPowerUnit ? null : target;
    }

    private void push() {
        FluidStack contents = contents();
        if (contents == null || !PipeSettings.CURRENT.isRunning(buffer().liquid())) {
            return;
        }
        int gone = turns.handOut(contents.amount, (side, liters) -> {
            contents.amount = liters;
            return pushTo(ForgeDirection.getOrientation(side), contents);
        });
        if (gone > 0) {
            buffer().remove(gone);
            markChanged();
        }
    }

    private int pushTo(ForgeDirection side, FluidStack offered) {
        IFluidHandler target = target(side);
        return target == null ? 0 : FluidConnection.push(target, side, offered);
    }

    /** Something only comes in through the opening. */
    @Override
    public int fill(ForgeDirection side, FluidStack resource, boolean doFill) {
        return 0;
    }

    /** For pipes of other mods that pull by themselves. */
    @Override
    public FluidStack drain(ForgeDirection side, int max, boolean doDrain) {
        FluidStack taken = isPipeSide(side) ? contents() : null;
        if (taken == null || max <= 0 || !PipeSettings.CURRENT.isRunning(buffer().liquid())) {
            return null;
        }
        taken.amount = Math.min(taken.amount, max);
        if (doDrain) {
            buffer().remove(taken.amount);
            markChanged();
        }
        return taken;
    }
}
