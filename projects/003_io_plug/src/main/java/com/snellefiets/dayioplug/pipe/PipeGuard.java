package com.snellefiets.dayioplug.pipe;

import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.snellefiets.dayioplug.device.Content;
import com.snellefiets.dayioplug.plug.TileIoPlug;
import com.snellefiets.daylib.api.FluidConnection;

import gregtech.api.interfaces.metatileentity.IConnectable;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEFluidPipe;
import gregtech.api.metatileentity.implementations.MTEItemPipe;

/**
 * Item pipes from GregTech connect to every inventory and never ask whether this side is right. On the plug only the
 * hole is right, so it disconnects the others itself one tick later.
 */
public final class PipeGuard {

    private PipeGuard() {}

    /** Disconnects every item pipe that is not at the hole, and when set to "Fluid" also the one at the hole. */
    public static void disconnect(TileIoPlug plug) {
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            if (side == plug.hole() && !movesFluid(plug)) continue;
            MTEItemPipe pipe = itemPipe(plug, side);
            if (pipe != null && pipe.isConnectedAtSide(side.getOpposite())) pipe.disconnect(side.getOpposite());
        }
    }

    /** Connects the pipe at the hole, so that nobody has to grab a wrench after changing the setting. */
    public static void connect(TileIoPlug plug) {
        ForgeDirection hole = plug.hole();
        IConnectable pipe = movesFluid(plug) ? fluidPipe(plug, hole) : itemPipe(plug, hole);
        if (pipe != null) pipe.connect(hole.getOpposite());
    }

    /** Disconnects the pipe at the hole before the hole moves elsewhere. */
    public static void disconnectAtHole(TileIoPlug plug) {
        ForgeDirection hole = plug.hole();
        if (machine(plug, hole) instanceof IConnectable pipe && pipe.isConnectedAtSide(hole.getOpposite())) {
            pipe.disconnect(hole.getOpposite());
        }
    }

    private static boolean movesFluid(TileIoPlug plug) {
        return plug.settings()
            .content() == Content.FLUID;
    }

    /** The item pipe from GregTech on this side, null = there is none. */
    static MTEItemPipe itemPipe(TileIoPlug plug, ForgeDirection side) {
        return machine(plug, side) instanceof MTEItemPipe pipe ? pipe : null;
    }

    /** The fluid pipe from GregTech on this side, null = there is none. */
    static MTEFluidPipe fluidPipe(TileIoPlug plug, ForgeDirection side) {
        return FluidConnection.pipe(plug.getWorldObj(), plug.xCoord, plug.yCoord, plug.zCoord, side);
    }

    /** Never loads a chunk. */
    private static IMetaTileEntity machine(TileIoPlug plug, ForgeDirection side) {
        World world = plug.getWorldObj();
        int x = plug.xCoord + side.offsetX;
        int y = plug.yCoord + side.offsetY;
        int z = plug.zCoord + side.offsetZ;
        return world.blockExists(x, y, z) && world.getTileEntity(x, y, z) instanceof IGregTechTileEntity gregTech
            ? gregTech.getMetaTileEntity()
            : null;
    }
}
