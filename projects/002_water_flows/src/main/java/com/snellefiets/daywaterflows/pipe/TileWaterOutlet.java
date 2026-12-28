package com.snellefiets.daywaterflows.pipe;

import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;

/** Collects from the pipes and places whole steps in front of its opening. */
public class TileWaterOutlet extends TilePipeEnd {

    private final OutletLogic logic = new OutletLogic(PipeSettings.CURRENT);

    @Override
    SmallTank buffer() {
        return logic.buffer;
    }

    @Override
    public PipeEndReport report() {
        return logic.report(inFront());
    }

    @Override
    void work() {
        if (logic.work(inFront()) > 0) {
            markChanged();
        }
    }

    @Override
    public int fill(ForgeDirection side, FluidStack resource, boolean doFill) {
        if (resource == null || !isPipeSide(side)) {
            return 0;
        }
        int accepted = logic.fill(
            resource.getFluid()
                .getName(),
            resource.amount,
            doFill);
        if (doFill && accepted > 0) {
            markChanged();
        }
        return accepted;
    }

    /** Nothing goes back into the pipes. */
    @Override
    public FluidStack drain(ForgeDirection side, int max, boolean doDrain) {
        return null;
    }
}
