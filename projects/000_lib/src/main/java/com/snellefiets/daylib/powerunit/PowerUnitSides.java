package com.snellefiets.daylib.powerunit;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Where the vent and the pressure gauge of the Steam Power Unit sit. Plain logic without world or player, so that it
 * can be tested automatically. Gauge and vent never share a side.
 */
final class PowerUnitSides {

    /** The names are in the save files and never change. */
    private static final String NBT_VENT = "Abzug";
    private static final String NBT_GAUGE = "Anzeige";

    final ForgeDirection vent;
    final ForgeDirection gauge;

    PowerUnitSides(ForgeDirection vent, ForgeDirection gauge) {
        this.vent = vent;
        this.gauge = gauge;
    }

    /**
     * Freshly placed, the gauge faces away from the clicked block and the vent points up. Placed on top of a block or
     * below one, the vent points at the player instead.
     *
     * @param mountSide the side that touches the clicked block
     * @param player    the horizontal side the player is standing on
     */
    static PowerUnitSides whenPlaced(ForgeDirection mountSide, ForgeDirection player) {
        boolean topIsFree = mountSide != ForgeDirection.UP && mountSide != ForgeDirection.DOWN;
        return new PowerUnitSides(topIsFree ? ForgeDirection.UP : player, mountSide.getOpposite());
    }

    /** Turns the vent. If the gauge is there already, the two swap places. */
    PowerUnitSides turned(ForgeDirection target) {
        return new PowerUnitSides(target, target == gauge ? vent : gauge);
    }

    /** @return {@code null} if the unit was placed before vents existed */
    static PowerUnitSides readFromNBT(NBTTagCompound nbt) {
        if (!nbt.hasKey(NBT_VENT)) return null;
        return new PowerUnitSides(
            ForgeDirection.getOrientation(nbt.getByte(NBT_VENT)),
            ForgeDirection.getOrientation(nbt.getByte(NBT_GAUGE)));
    }

    void writeToNBT(NBTTagCompound nbt) {
        nbt.setByte(NBT_VENT, (byte) vent.ordinal());
        nbt.setByte(NBT_GAUGE, (byte) gauge.ordinal());
    }
}
