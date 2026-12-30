package com.snellefiets.daylib.api.window;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.snellefiets.daylib.body.PlaceIds;

import cpw.mods.fml.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;

/**
 * One slot of a player. Which slots there are only the server knows, so it sends this list to whoever shows them. A mod
 * that opens a window over them sends it with its own message.
 */
public final class BodySlotId {

    /** One of {@link PlaceIds}. */
    public final String place;
    /** The number of the slot within its place. */
    public final int slot;

    public BodySlotId(String place, int slot) {
        this.place = place;
        this.slot = slot;
    }

    public static void write(ByteBuf buf, List<BodySlotId> slots) {
        buf.writeShort(slots.size());
        for (BodySlotId id : slots) {
            ByteBufUtils.writeUTF8String(buf, id.place);
            buf.writeShort(id.slot);
        }
    }

    public static List<BodySlotId> read(ByteBuf buf) {
        int count = buf.readShort();
        List<BodySlotId> slots = new ArrayList<>();
        for (int i = 0; i < count; i++) slots.add(new BodySlotId(ByteBufUtils.readUTF8String(buf), buf.readShort()));
        return slots;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof BodySlotId id && slot == id.slot && place.equals(id.place);
    }

    @Override
    public int hashCode() {
        return Objects.hash(place, slot);
    }

    @Override
    public String toString() {
        return place + " " + slot;
    }
}
