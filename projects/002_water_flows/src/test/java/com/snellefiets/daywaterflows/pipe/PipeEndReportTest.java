package com.snellefiets.daywaterflows.pipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.Test;

class PipeEndReportTest {

    @Test
    void theClientReadsWhatTheServerHasWritten() {
        for (PipeEndState state : PipeEndState.values()) {
            NBTTagCompound nbt = new NBTTagCompound();
            new PipeEndReport(state, 375).write(nbt);
            assertEquals(state.ordinal(), nbt.getByte("daywaterflowsState"));
            assertEquals(375, nbt.getInteger("daywaterflowsSpeed"));
            PipeEndReport read = PipeEndReport.read(nbt);
            assertEquals(state, read.state);
            assertEquals(375, read.litersPerSecond);
        }
    }

    /** Server and client may have different versions of the mod. */
    @Test
    void whatItDoesNotKnowItDoesNotShow() {
        assertNull(PipeEndReport.read(new NBTTagCompound()));
        for (int unknown : new int[] { -1, PipeEndState.values().length, 100 }) {
            NBTTagCompound nbt = new NBTTagCompound();
            nbt.setByte("daywaterflowsState", (byte) unknown);
            assertNull(PipeEndReport.read(nbt));
        }
    }
}
