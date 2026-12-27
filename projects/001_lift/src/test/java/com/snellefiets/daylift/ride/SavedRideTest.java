package com.snellefiets.daylift.ride;

import static com.snellefiets.daylift.track.TrackKit.stopPoint;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylift.track.BlockPos;
import com.snellefiets.daylift.track.StopPoint;

/** What stands in worlds that somebody plays in. Names and numbers never change anymore. */
class SavedRideTest {

    /** Only used by worlds from before 0.4.0. */
    private static final BlockPos ELSEWHERE = new BlockPos(1000, 100, 1000);
    private static final StopPoint BUTTON = stopPoint(-7, 70, 12, ForgeDirection.EAST);

    private static SavedRide copy(SavedRide ride) {
        NBTTagCompound nbt = new NBTTagCompound();
        ride.write(nbt);
        return SavedRide.read(nbt, ELSEWHERE);
    }

    @Test
    void everythingComesBack() {
        for (State state : State.values()) {
            for (ForgeDirection cartFacing : new ForgeDirection[] { ForgeDirection.SOUTH, ForgeDirection.WEST,
                ForgeDirection.NORTH, ForgeDirection.EAST }) {
                Stop lastStop = new Stop(stopPoint(-300, 5, 40000, ForgeDirection.UP), cartFacing);
                SavedRide loaded = copy(new SavedRide(state, lastStop, state == State.CALLED ? BUTTON : null));
                assertSame(state, loaded.state);
                assertEquals(lastStop, loaded.lastStop);
                assertEquals(state == State.CALLED ? BUTTON : null, loaded.calledTo);
            }
        }
    }

    @Test
    void namesInTheSave() {
        NBTTagCompound nbt = new NBTTagCompound();
        Stop lastStop = new Stop(stopPoint(1, 2, 3, ForgeDirection.UP), ForgeDirection.WEST);
        new SavedRide(State.CALLED, lastStop, BUTTON).write(nbt);
        assertEquals(4, nbt.getByte("Zustand"));
        assertEquals(1, nbt.getByte("Vorderseite"));
        assertArrayEquals(new int[] { 1, 2, 3, 1 }, nbt.getIntArray("Platz"));
        assertArrayEquals(new int[] { -7, 70, 12, 5 }, nbt.getIntArray("ZielPlatz"));
    }

    @Test
    void numbersOfTheStates() {
        assertArrayEquals(
            new State[] { State.STANDING, State.DRIVING, State.COASTING, State.SINKING, State.CALLED },
            State.values());
        // From a newer version
        assertSame(State.STANDING, State.of(99));
        assertSame(State.STANDING, State.of(-1));
    }

    /** Back then there was no stop point yet. The platform hung in front of a column, facing away from it. */
    @Test
    void fromBefore040() {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setByte("Vorderseite", (byte) 3);
        SavedRide loaded = SavedRide.read(nbt, new BlockPos(5, 64, 9));
        assertEquals(stopPoint(4, 64, 9, ForgeDirection.EAST), loaded.lastStop.point);
        assertEquals(ForgeDirection.EAST, loaded.lastStop.cartFacing);
        assertSame(State.STANDING, loaded.state);
        assertNull(loaded.calledTo);
    }

    @Test
    void onlyWhatDroveWithoutARiderGoesOn() {
        Stop lastStop = new Stop(BUTTON, ForgeDirection.EAST);
        assertTrue(new SavedRide(State.CALLED, lastStop, BUTTON).wasOnTheWayEmpty());
        assertTrue(new SavedRide(State.SINKING, lastStop, null).wasOnTheWayEmpty());
        assertFalse(new SavedRide(State.DRIVING, lastStop, null).wasOnTheWayEmpty());
        assertFalse(new SavedRide(State.COASTING, lastStop, null).wasOnTheWayEmpty());
        assertFalse(new SavedRide(State.STANDING, lastStop, null).wasOnTheWayEmpty());
    }
}
