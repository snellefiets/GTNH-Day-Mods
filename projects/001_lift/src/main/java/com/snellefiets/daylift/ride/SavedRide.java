package com.snellefiets.daylift.ride;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

import com.snellefiets.daylift.track.BlockPos;
import com.snellefiets.daylift.track.RailMeta;
import com.snellefiets.daylift.track.StopPoint;

/** What of a ride is in the save. The names are final. */
public final class SavedRide {

    private static final String NBT_STATE = "Zustand";
    /** Where the cart is facing, see {@link RailMeta}. */
    private static final String NBT_FRONT = "Vorderseite";
    /** The last stop point: x, y, z of the rail and the number of the face. */
    private static final String NBT_LAST_STOP = "Platz";
    /** For a call the stop point of the button. */
    private static final String NBT_TARGET_STOP = "ZielPlatz";
    private static final int STOP_NUMBERS = 4;

    public final State state;
    public final Stop lastStop;
    /** The stop point of the button if it is on its way there, otherwise null. */
    public final StopPoint calledTo;

    public SavedRide(State state, Stop lastStop, StopPoint calledTo) {
        this.state = state;
        this.lastStop = lastStop;
        this.calledTo = calledTo;
    }

    /** Was it moving without a rider? A rider is never loaded along, so their ride ends here. */
    public boolean wasOnTheWayEmpty() {
        return calledTo != null || state == State.SINKING;
    }

    public void write(NBTTagCompound nbt) {
        nbt.setByte(NBT_STATE, (byte) state.ordinal());
        nbt.setByte(NBT_FRONT, (byte) RailMeta.of(lastStop.cartFacing));
        nbt.setIntArray(NBT_LAST_STOP, numbers(lastStop.point));
        if (calledTo != null) nbt.setIntArray(NBT_TARGET_STOP, numbers(calledTo));
    }

    /** @param pos the block that the platform is in */
    public static SavedRide read(NBTTagCompound nbt, BlockPos pos) {
        State state = State.of(nbt.getByte(NBT_STATE));
        ForgeDirection cartFacing = RailMeta.front(nbt.getByte(NBT_FRONT));
        StopPoint lastStop = stopPoint(nbt.getIntArray(NBT_LAST_STOP));
        // Before 0.4.0 there were only columns, and only the position of the platform was saved
        if (lastStop == null) lastStop = new StopPoint(pos.plus(cartFacing.getOpposite()), cartFacing);
        StopPoint calledTo = state == State.CALLED ? stopPoint(nbt.getIntArray(NBT_TARGET_STOP)) : null;
        return new SavedRide(state, new Stop(lastStop, cartFacing), calledTo);
    }

    private static int[] numbers(StopPoint stopPoint) {
        return new int[] { stopPoint.rail.x, stopPoint.rail.y, stopPoint.rail.z, stopPoint.face.ordinal() };
    }

    private static StopPoint stopPoint(int[] numbers) {
        if (numbers.length != STOP_NUMBERS) return null;
        return new StopPoint(
            new BlockPos(numbers[0], numbers[1], numbers[2]),
            ForgeDirection.getOrientation(numbers[STOP_NUMBERS - 1]));
    }
}
