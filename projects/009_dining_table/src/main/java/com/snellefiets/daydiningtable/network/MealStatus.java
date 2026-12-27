package com.snellefiets.daydiningtable.network;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daydiningtable.DayDiningTable;
import com.snellefiets.daydiningtable.food.Meal;
import com.snellefiets.daydiningtable.food.MealState;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/**
 * What the window shows. Only sent when something has changed, so once per bite. The window moves the bar on by itself.
 */
public final class MealStatus implements IMessage {

    /** Number of the open window, as Minecraft assigns it. */
    public int windowId;
    public MealState state = MealState.IDLE;
    /** null = the player is not eating right now. */
    @Nullable
    public ItemStack bite;
    /** The player needs this many ticks for this bite. */
    public int duration;
    /** One entry per kind, the stack size says how many there were. */
    public List<ItemStack> eaten = Collections.emptyList();
    /** Food that did not fill the player up in this round, no matter what AppleCore says. */
    public List<ItemStack> ineffective = Collections.emptyList();

    /** Forge needs this one. */
    public MealStatus() {}

    public MealStatus(int windowId, Meal meal) {
        this.windowId = windowId;
        this.state = meal.state();
        this.bite = meal.bite();
        this.duration = meal.duration();
        this.eaten = meal.eaten();
        this.ineffective = meal.ineffective();
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeInt(windowId);
        buffer.writeByte(state.ordinal());
        ByteBufUtils.writeItemStack(buffer, bite);
        buffer.writeInt(duration);
        writeList(buffer, eaten);
        writeList(buffer, ineffective);
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        windowId = buffer.readInt();
        state = MealState.values()[buffer.readByte()];
        bite = ByteBufUtils.readItemStack(buffer);
        duration = buffer.readInt();
        eaten = readList(buffer);
        ineffective = readList(buffer);
    }

    private static void writeList(ByteBuf buffer, List<ItemStack> stacks) {
        buffer.writeInt(stacks.size());
        for (ItemStack stack : stacks) ByteBufUtils.writeItemStack(buffer, stack);
    }

    private static List<ItemStack> readList(ByteBuf buffer) {
        int size = buffer.readInt();
        List<ItemStack> stacks = new ArrayList<>(size);
        for (int i = 0; i < size; i++) stacks.add(ByteBufUtils.readItemStack(buffer));
        return stacks;
    }

    public static final class Handler implements IMessageHandler<MealStatus, IMessage> {

        @Override
        public IMessage onMessage(MealStatus message, MessageContext context) {
            DayDiningTable.proxy.receive(message);
            return null;
        }
    }
}
