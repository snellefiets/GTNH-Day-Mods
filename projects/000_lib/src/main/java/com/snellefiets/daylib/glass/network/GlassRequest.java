package com.snellefiets.daylib.glass.network;

import java.util.Collections;
import java.util.List;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;

import com.snellefiets.daylib.api.Inspection;
import com.snellefiets.daylib.api.ServerThread;
import com.snellefiets.daylib.glass.Inspectors;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** A player is looking at a block through the glass. */
public final class GlassRequest implements IMessage {

    /** Nobody looks further than this, not even with a long arm from another mod. */
    private static final int REACH = 32;

    private ChunkCoordinates at;

    /** Forge needs this one. */
    public GlassRequest() {}

    public GlassRequest(ChunkCoordinates at) {
        this.at = at;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        Position.write(buf, at);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        at = Position.read(buf);
    }

    private void answer(EntityPlayerMP player) {
        GlassNetwork.CHANNEL.sendTo(new GlassReply(at, inspect(player)), player);
    }

    private List<Inspection> inspect(EntityPlayerMP player) {
        World world = player.worldObj;
        boolean isNear = player.getDistanceSq(at.posX, at.posY, at.posZ) <= REACH * REACH;
        if (!isNear || !world.blockExists(at.posX, at.posY, at.posZ)) return Collections.emptyList();
        return Inspectors.registered()
            .inspect(world, at.posX, at.posY, at.posZ);
    }

    public static final class Handler implements IMessageHandler<GlassRequest, IMessage> {

        @Override
        public IMessage onMessage(GlassRequest message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            ServerThread.run(() -> message.answer(player));
            return null;
        }
    }
}
