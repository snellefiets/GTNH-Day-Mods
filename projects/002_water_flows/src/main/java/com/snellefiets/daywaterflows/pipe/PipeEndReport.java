package com.snellefiets.daywaterflows.pipe;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

import com.snellefiets.daywaterflows.DayWaterFlows;

/** What intake and outlet say about themselves. */
public final class PipeEndReport {

    private static final String TEXT = DayWaterFlows.MOD_ID + ".pipe.";
    private static final String STATE = DayWaterFlows.MOD_ID + "State";
    private static final String SPEED = DayWaterFlows.MOD_ID + "Speed";

    public final PipeEndState state;
    /** This much has really flowed lately. */
    public final int litersPerSecond;

    public PipeEndReport(PipeEndState state, int litersPerSecond) {
        this.state = state;
        this.litersPerSecond = litersPerSecond;
    }

    /** For the client, which cannot know it by itself. */
    public void write(NBTTagCompound nbt) {
        nbt.setByte(STATE, (byte) state.ordinal());
        nbt.setInteger(SPEED, litersPerSecond);
    }

    /** {@code null} if there is none in it, or one of a version of the mod that knows other states. */
    public static PipeEndReport read(NBTTagCompound nbt) {
        PipeEndState[] states = PipeEndState.values();
        int number = nbt.hasKey(STATE) ? nbt.getByte(STATE) : states.length;
        return number < 0 || number >= states.length ? null : new PipeEndReport(states[number], nbt.getInteger(SPEED));
    }

    /** For showing. The client picks the language itself. */
    public IChatComponent line() {
        IChatComponent line = state == PipeEndState.RUNNING
            ? new ChatComponentTranslation(TEXT + state.name, litersPerSecond)
            : new ChatComponentTranslation(TEXT + state.name);
        if (state.builtWrong) {
            line.getChatStyle()
                .setColor(EnumChatFormatting.RED);
        }
        return line;
    }
}
