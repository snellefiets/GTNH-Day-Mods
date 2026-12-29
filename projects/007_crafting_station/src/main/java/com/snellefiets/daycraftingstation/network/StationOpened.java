package com.snellefiets.daycraftingstation.network;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daycraftingstation.DayCraftingStation;
import com.snellefiets.daycraftingstation.storage.CombinedStorage;
import com.snellefiets.daycraftingstation.storage.Offset;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/**
 * The window of a Crafting Station is about to open, and this is how its list is laid out. Minecraft sends the contents
 * afterwards, as for every chest.
 */
public final class StationOpened implements IMessage {

    private static final int MAX_VAR_INT_BYTES = 5;

    public int x;
    public int y;
    public int z;
    public boolean toolStation;
    public boolean clickIntoGrid;
    /** null = there is nothing around it. */
    @Nullable
    public CombinedStorage.Layout layout;

    /** Forge needs this one. */
    public StationOpened() {}

    public StationOpened(int x, int y, int z, boolean toolStation, boolean clickIntoGrid,
        @Nullable CombinedStorage.Layout layout) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.toolStation = toolStation;
        this.clickIntoGrid = clickIntoGrid;
        this.layout = layout;
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeInt(x);
        buffer.writeInt(y);
        buffer.writeInt(z);
        buffer.writeBoolean(toolStation);
        buffer.writeBoolean(clickIntoGrid);
        buffer.writeBoolean(layout != null);
        if (layout == null) return;
        buffer.writeByte(layout.parts.length);
        for (CombinedStorage.Part part : layout.parts) {
            buffer.writeBoolean(part.bulk);
            ByteBufUtils.writeVarInt(buffer, part.stackLimit, MAX_VAR_INT_BYTES);
            buffer.writeByte(part.positions.length * Offset.BYTES);
            for (Offset position : part.positions) buffer.writeBytes(position.toBytes());
            ByteBufUtils.writeUTF8String(buffer, part.name);
        }
        ByteBufUtils.writeVarInt(buffer, layout.occupied, MAX_VAR_INT_BYTES);
        ByteBufUtils.writeVarInt(buffer, layout.storageOf.length, MAX_VAR_INT_BYTES);
        for (int i = 0; i < layout.storageOf.length; i++) {
            buffer.writeByte(layout.storageOf[i]);
            ByteBufUtils.writeVarInt(buffer, layout.slotInStorage[i], MAX_VAR_INT_BYTES);
        }
        buffer.writeByte(layout.openTab);
        buffer.writeByte(layout.mainChest);
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        x = buffer.readInt();
        y = buffer.readInt();
        z = buffer.readInt();
        toolStation = buffer.readBoolean();
        clickIntoGrid = buffer.readBoolean();
        if (!buffer.readBoolean()) return;
        CombinedStorage.Part[] parts = new CombinedStorage.Part[buffer.readByte()];
        for (int i = 0; i < parts.length; i++) {
            boolean bulk = buffer.readBoolean();
            int stackLimit = ByteBufUtils.readVarInt(buffer, MAX_VAR_INT_BYTES);
            Offset[] positions = readPositions(buffer);
            parts[i] = new CombinedStorage.Part(bulk, stackLimit, positions, ByteBufUtils.readUTF8String(buffer));
        }
        int occupied = ByteBufUtils.readVarInt(buffer, MAX_VAR_INT_BYTES);
        int[] storageOf = new int[ByteBufUtils.readVarInt(buffer, MAX_VAR_INT_BYTES)];
        int[] slotInStorage = new int[storageOf.length];
        for (int i = 0; i < storageOf.length; i++) {
            storageOf[i] = buffer.readByte();
            slotInStorage[i] = ByteBufUtils.readVarInt(buffer, MAX_VAR_INT_BYTES);
        }
        int openTab = buffer.readByte();
        layout = new CombinedStorage.Layout(parts, storageOf, slotInStorage, occupied, openTab, buffer.readByte());
    }

    private static Offset[] readPositions(ByteBuf buffer) {
        Offset[] positions = new Offset[buffer.readByte() / Offset.BYTES];
        for (int i = 0; i < positions.length; i++) {
            byte[] bytes = new byte[Offset.BYTES];
            buffer.readBytes(bytes);
            positions[i] = Offset.fromBytes(bytes);
        }
        return positions;
    }

    public static final class Handler implements IMessageHandler<StationOpened, IMessage> {

        @Override
        public IMessage onMessage(StationOpened message, MessageContext context) {
            DayCraftingStation.proxy.receive(message);
            return null;
        }
    }
}
