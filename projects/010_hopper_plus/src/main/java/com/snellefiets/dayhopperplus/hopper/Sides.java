package com.snellefiets.dayhopperplus.hopper;

import net.minecraftforge.common.util.ForgeDirection;

/** Where a Hoppy takes from and where it gives to. The two are never the same side. */
public final class Sides {

    public final ForgeDirection input;
    public final ForgeDirection output;

    private Sides(ForgeDirection input, ForgeDirection output) {
        this.input = input;
        this.output = output;
    }

    /**
     * @param meta  metadata of the block, the side of the output
     * @param saved null = never turned or not known yet, then the input is opposite the output
     */
    static Sides of(int meta, ForgeDirection saved) {
        ForgeDirection side = ForgeDirection.getOrientation(meta);
        ForgeDirection output = side == ForgeDirection.UNKNOWN ? ForgeDirection.DOWN : side;
        boolean isUsable = saved != null && saved != ForgeDirection.UNKNOWN && saved != output;
        return new Sides(isUsable ? saved : output.getOpposite(), output);
    }

    /** If the input is on that side, the two swap. */
    Sides withOutput(ForgeDirection target) {
        return new Sides(target == input ? output : input, target);
    }
}
