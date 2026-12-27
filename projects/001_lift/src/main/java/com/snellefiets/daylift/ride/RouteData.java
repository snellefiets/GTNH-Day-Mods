package com.snellefiets.daylift.ride;

import java.util.ArrayList;
import java.util.List;

import net.minecraftforge.common.util.ForgeDirection;

import com.snellefiets.daylift.track.BlockPos;
import com.snellefiets.daylift.track.StopPoint;

import io.netty.buffer.ByteBuf;

/**
 * How a route goes to the client. Only the first stop is written in full. Every other one fits into one byte:
 * direction, kind of step, where the cart is facing, snaps.
 */
public final class RouteData {

    private static final int DIRECTION_BITS = 7;
    private static final int OUTER = 8;
    private static final int INNER = 16;
    private static final int CART_SHIFT = 5;
    private static final int CART_BITS = 3;
    private static final int SNAPS = 128;

    private RouteData() {}

    public static void write(Route route, ByteBuf data) {
        data.writeFloat((float) route.cornerLength());
        data.writeDouble(route.position(0));
        Stop first = route.stop(0);
        data.writeInt(first.point.rail.x);
        data.writeInt(first.point.rail.y);
        data.writeInt(first.point.rail.z);
        data.writeByte(first.point.face.ordinal());
        data.writeByte(first.cartFacing.ordinal());
        data.writeBoolean(route.snapsAt(0));
        data.writeShort(route.count());
        for (int i = 1; i < route.count(); i++) {
            data.writeByte(packed(route.stop(i - 1).point, route.stop(i), route.snapsAt(i)));
        }
    }

    private static int packed(StopPoint from, Stop to, boolean snaps) {
        int data = Step.direction(from, to.point)
            .ordinal() | (to.cartFacing.ordinal() & CART_BITS) << CART_SHIFT;
        if (Step.isOuter(from, to.point)) data |= OUTER;
        if (Step.isInner(from, to.point)) data |= INNER;
        return snaps ? data | SNAPS : data;
    }

    public static Route read(ByteBuf data) {
        double cornerLength = data.readFloat();
        double position = data.readDouble();
        BlockPos rail = new BlockPos(data.readInt(), data.readInt(), data.readInt());
        StopPoint point = new StopPoint(rail, ForgeDirection.getOrientation(data.readByte()));
        List<Stop> stops = new ArrayList<>();
        stops.add(new Stop(point, ForgeDirection.getOrientation(data.readByte())));
        boolean firstSnaps = data.readBoolean();
        boolean[] snaps = new boolean[data.readShort()];
        snaps[0] = firstSnaps;
        for (int i = 1; i < snaps.length; i++) {
            int packed = data.readUnsignedByte();
            ForgeDirection direction = ForgeDirection.getOrientation(packed & DIRECTION_BITS);
            point = Step.target(point, direction, (packed & OUTER) != 0, (packed & INNER) != 0);
            stops.add(new Stop(point, cartFacing(packed >> CART_SHIFT & CART_BITS)));
            snaps[i] = (packed & SNAPS) != 0;
        }
        return Route.received(cornerLength, stops, snaps, position);
    }

    /** Horizontal sides have the numbers 2 to 5, only the lower two bits of them arrive. */
    private static ForgeDirection cartFacing(int bits) {
        return ForgeDirection.getOrientation(bits < 2 ? bits + CART_BITS + 1 : bits);
    }
}
