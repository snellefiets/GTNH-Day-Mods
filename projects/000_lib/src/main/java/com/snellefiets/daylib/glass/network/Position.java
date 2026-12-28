package com.snellefiets.daylib.glass.network;

import net.minecraft.util.ChunkCoordinates;

import io.netty.buffer.ByteBuf;

/** Sends the position of a block. */
final class Position {

    private Position() {}

    static void write(ByteBuf buf, ChunkCoordinates at) {
        buf.writeInt(at.posX);
        buf.writeInt(at.posY);
        buf.writeInt(at.posZ);
    }

    static ChunkCoordinates read(ByteBuf buf) {
        return new ChunkCoordinates(buf.readInt(), buf.readInt(), buf.readInt());
    }
}
