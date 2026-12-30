package com.snellefiets.daywaterflows.mop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.Test;

import com.snellefiets.daywaterflows.pipe.Counterpart;
import com.snellefiets.daywaterflows.pipe.PipeEndState;

class MopContentsTest {

    private static final String WATER = "water";
    private static final String CREOSOTE = "creosote";

    @Test
    void holdsEightSteps() {
        MopContents contents = MopContents.EMPTY;
        for (int i = 1; i <= 8; i++) {
            assertTrue(contents.fits(WATER), "step " + i);
            contents = contents.plus(WATER, 1);
            assertEquals(i, contents.steps);
            assertEquals(i * 125, contents.liters());
        }
        assertFalse(contents.fits(WATER));
    }

    /** 3/8 are inside, a full block has 8/8: 5/8 still fit. */
    @Test
    void takesWhatStillFits() {
        MopContents contents = MopContents.of(WATER, 3);
        assertEquals(5, contents.room());
        MopContents full = contents.plus(WATER, contents.room());
        assertEquals(8, full.steps);
        assertEquals(0, full.room());
        assertTrue(full.isFull());
        assertFalse(contents.isFull());
        assertFalse(MopContents.EMPTY.isFull());
        assertEquals(8, MopContents.EMPTY.room());
    }

    @Test
    void onlyOneLiquid() {
        MopContents water = MopContents.of(WATER, 3);
        assertFalse(water.fits(CREOSOTE));
        assertTrue(water.fits(WATER));
        assertTrue(MopContents.EMPTY.fits(CREOSOTE));
    }

    @Test
    void theRestStays() {
        MopContents leftover = MopContents.of(WATER, 5)
            .minus(2);
        assertEquals(3, leftover.steps);
        assertEquals(WATER, leftover.liquid);
        assertSame(MopContents.EMPTY, leftover.minus(3), "Empty it has no liquid anymore");
    }

    @Test
    void nonsenseFromTheSave() {
        assertSame(MopContents.EMPTY, MopContents.of(WATER, -1));
        assertSame(MopContents.EMPTY, MopContents.of("", 4));
        assertSame(MopContents.EMPTY, MopContents.of(null, 4));
        assertEquals(8, MopContents.of(WATER, 100).steps);
    }

    @Test
    void writtenAndReadIsTheSame() {
        for (int steps = 0; steps <= MopContents.CAPACITY; steps++) {
            MopContents contents = MopContents.of(CREOSOTE, steps);
            NBTTagCompound nbt = new NBTTagCompound();
            contents.write(nbt);
            MopContents again = MopContents.read(nbt);
            assertEquals(contents.steps, again.steps);
            assertEquals(contents.liquid, again.liquid);
        }
    }

    /** The names are in every world in which someone has such a bucket. */
    @Test
    void staysReadableForOldWorlds() {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setString("Liquid", WATER);
        nbt.setByte("Steps", (byte) 3);
        NBTTagCompound written = new NBTTagCompound();
        MopContents.read(nbt)
            .write(written);
        assertEquals(nbt, written);
    }

    @Test
    void anEmptyOneLeavesNoTrace() {
        NBTTagCompound nbt = new NBTTagCompound();
        MopContents.of(WATER, 3)
            .write(nbt);
        MopContents.EMPTY.write(nbt);
        assertTrue(nbt.hasNoTags());
        assertSame(MopContents.EMPTY, MopContents.read(nbt));
        assertSame(MopContents.EMPTY, MopContents.read(null));
    }

    /** The tank has room for 3 of the 5 steps, the other 2 stay in the bucket. */
    @Test
    void keepsWhatDoesNotFitIntoTheTank() {
        Tank tank = new Tank(3);
        MopContents after = MopContents.of(WATER, 5)
            .pouredInto(tank);
        assertEquals(2, after.steps);
        assertEquals(WATER, after.liquid);
        assertEquals(0, tank.room);
        assertTrue(
            MopContents.of(WATER, 5)
                .pouredInto(new Tank(8))
                .isEmpty());
    }

    @Test
    void staysTheSameIfTheTankTakesNothing() {
        MopContents before = MopContents.of(WATER, 5);
        assertSame(before, before.pouredInto(new Tank(0)));
    }

    /** Has room for this many steps. */
    private static final class Tank implements Counterpart {

        private int room;

        private Tank(int room) {
            this.room = room;
        }

        @Override
        public PipeEndState obstacle() {
            return null;
        }

        @Override
        public String offers(String only) {
            return null;
        }

        @Override
        public boolean give(String liquid) {
            return false;
        }

        @Override
        public boolean fits(String only) {
            return room > 0;
        }

        @Override
        public boolean accept(String liquid) {
            if (room == 0) {
                return false;
            }
            room--;
            return true;
        }
    }
}
