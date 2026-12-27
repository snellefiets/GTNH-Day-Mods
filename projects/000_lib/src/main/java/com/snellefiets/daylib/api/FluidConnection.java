package com.snellefiets.daylib.api;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.IFluidHandler;

import gregtech.api.interfaces.metatileentity.IConnectable;
import gregtech.api.metatileentity.BaseMetaPipeEntity;
import gregtech.api.metatileentity.implementations.MTEFluidPipe;

/**
 * For devices that push fluid into pipes. GregTech pipes fetch nothing on their own, and they accept fluid even when
 * they are not connected at all. That is why this class checks the connection.
 * <p>
 * A side is always the one seen from the device. Chunks are never loaded.
 */
public final class FluidConnection {

    private FluidConnection() {}

    /**
     * @return the GregTech fluid pipe on this side, connected or not. {@code null} if there is none
     */
    public static MTEFluidPipe pipe(World world, int x, int y, int z, ForgeDirection side) {
        return neighbor(world, x, y, z, side) instanceof BaseMetaPipeEntity base
            && base.getMetaTileEntity() instanceof MTEFluidPipe pipe ? pipe : null;
    }

    /** Is there a GregTech fluid pipe on this side that is connected to the device? */
    public static boolean isConnected(World world, int x, int y, int z, ForgeDirection side) {
        return pipe(world, x, y, z, side) != null
            && isOpen((BaseMetaPipeEntity) neighbor(world, x, y, z, side), side.getOpposite());
    }

    /**
     * Connects the GregTech fluid pipe on this side. The pipe asks the device for its tanks, so the block has to be in
     * place already. Without a pipe nothing happens.
     */
    public static void connect(World world, int x, int y, int z, ForgeDirection side) {
        MTEFluidPipe pipe = pipe(world, x, y, z, side);
        if (pipe != null) {
            pipe.connect(side.getOpposite());
        }
    }

    /**
     * Whatever can take fluid on this side: a connected GregTech pipe or any other block with a tank.
     *
     * @return {@code null} if nothing is connected there
     */
    public static IFluidHandler target(World world, int x, int y, int z, ForgeDirection side) {
        TileEntity there = neighbor(world, x, y, z, side);
        if (there instanceof BaseMetaPipeEntity base
            && !(base.getMetaTileEntity() instanceof MTEFluidPipe && isOpen(base, side.getOpposite()))) {
            return null;
        }
        return there instanceof IFluidHandler target ? target : null;
    }

    /**
     * Pushes in as much as fits.
     *
     * @param target from {@link #target}
     * @param side   the same side as there
     * @param fluid  stays unchanged
     * @return how many L really arrived. The caller has to subtract them
     */
    public static int push(IFluidHandler target, ForgeDirection side, FluidStack fluid) {
        int fits = Math.min(fluid.amount, target.fill(side.getOpposite(), fluid.copy(), false));
        return fits <= 0 ? 0 : target.fill(side.getOpposite(), new FluidStack(fluid, fits), true);
    }

    /** On the client only the outer tile entity knows what a pipe is connected to. */
    private static boolean isOpen(BaseMetaPipeEntity base, ForgeDirection side) {
        return base.isClientSide() ? (base.mConnections & side.flag) != 0
            : base.getMetaTileEntity() instanceof IConnectable pipe && pipe.isConnectedAtSide(side);
    }

    private static TileEntity neighbor(World world, int x, int y, int z, ForgeDirection side) {
        int nx = x + side.offsetX;
        int ny = y + side.offsetY;
        int nz = z + side.offsetZ;
        return world.blockExists(nx, ny, nz) ? world.getTileEntity(nx, ny, nz) : null;
    }
}
