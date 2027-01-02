package com.snellefiets.daycraftingstation.network;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;

import com.snellefiets.daycraftingstation.DayCraftingStation;
import com.snellefiets.daycraftingstation.storage.Pile;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** What is really in the drawers and barrels around the open station. */
public final class BulkContents implements IMessage {

    private static final int MAX_VAR_INT_BYTES = 5;

    public List<Pile> piles = new ArrayList<>();

    /** Forge needs this one. */
    public BulkContents() {}

    public BulkContents(List<Pile> piles) {
        this.piles = piles;
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        ByteBufUtils.writeVarInt(buffer, piles.size(), MAX_VAR_INT_BYTES);
        for (Pile pile : piles) {
            ByteBufUtils.writeItemStack(buffer, pile.item);
            buffer.writeLong(pile.amount);
        }
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        int count = ByteBufUtils.readVarInt(buffer, MAX_VAR_INT_BYTES);
        for (int i = 0; i < count; i++) {
            ItemStack item = ByteBufUtils.readItemStack(buffer);
            long amount = buffer.readLong();
            if (item != null && item.getItem() != null) piles.add(new Pile(item, amount));
        }
    }

    public static final class Handler implements IMessageHandler<BulkContents, IMessage> {

        @Override
        public IMessage onMessage(BulkContents message, MessageContext context) {
            DayCraftingStation.proxy.receive(message);
            return null;
        }
    }
}
