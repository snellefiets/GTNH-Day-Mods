package com.snellefiets.dayhopperplus.hopper;

import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.inventory.IInventory;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.snellefiets.dayhopperplus.DayHopperPlus;
import com.snellefiets.dayhopperplus.DayHopperPlusConfig;

import gregtech.api.interfaces.tileentity.ITurnable;

/**
 * The Hoppy in the world. Storage, pause and saving come from the normal hopper, the moving is in {@link Transfer}. By
 * the class and the metadata, GregTech pipes see that they must not give anything back to it at the output.
 * <p>
 * Five slots are always saved. The config only says how many of them can be used.
 */
public class TileHopperPlus extends TileEntityHopper implements ITurnable {

    /** Part of the save. */
    private static final String NBT_INPUT = "Eingang";
    private static final String NBT_SIGNAL = "Powered";
    private static final String NAME = "tile.dayhopperplus.hopper_plus.name";

    /** The same pause as in the normal hopper. */
    private static final int PAUSE_TICKS = 8;
    private static final int PAUSE_AFTER_CRASH_TICKS = 200;
    private static final int NOTIFY_NEIGHBORS_AND_CLIENTS = 3;

    /** null = never turned, then it is opposite the output. */
    private ForgeDirection input;
    /**
     * Whether redstone stops it, null = not checked yet. Saved like in the normal hopper: checking after loading would
     * load the chunk next door as well, and assuming there is none would let a stopped one start.
     */
    private Boolean signal;
    private boolean loading;
    private boolean isCrashReported;

    // region Slots

    private static int slots() {
        return Math.max(1, Math.min(DayHopperPlusConfig.slots, DayHopperPlusConfig.MAX_SLOTS));
    }

    /** All of them while loading, otherwise the surplus ones would be lost. */
    @Override
    public int getSizeInventory() {
        return loading ? DayHopperPlusConfig.MAX_SLOTS : slots();
    }

    @Override
    public String getInventoryName() {
        return hasCustomInventoryName() ? super.getInventoryName() : NAME;
    }

    // endregion
    // region Moving

    /** Called by the normal hopper as soon as its pause is over. */
    @Override
    public boolean func_145887_i() {
        if (worldObj == null || worldObj.isRemote || func_145888_j()) return false;
        if (signal == null) updateSignal();
        if (signal) return false;
        try {
            boolean hasPushed = pushOut();
            boolean hasPulled = pullIn();
            if (!hasPushed && !hasPulled) return false;
            func_145896_c(PAUSE_TICKS);
        } catch (RuntimeException | LinkageError | StackOverflowError crash) {
            reportOnce(crash);
            func_145896_c(PAUSE_AFTER_CRASH_TICKS);
        }
        markDirty();
        return true;
    }

    private void reportOnce(Throwable crash) {
        if (isCrashReported) return;
        isCrashReported = true;
        DayHopperPlus.LOG.warn(
            "A storage next to the Hoppy at {} {} {} in dimension {} crashed. The Hoppy tries again every {} ticks",
            xCoord,
            yCoord,
            zCoord,
            worldObj.provider.dimensionId,
            PAUSE_AFTER_CRASH_TICKS,
            crash);
    }

    void updateSignal() {
        boolean isPowered = worldObj.isBlockIndirectlyGettingPowered(xCoord, yCoord, zCoord);
        if (signal != null && signal == isPowered) return;
        signal = isPowered;
        worldObj.markTileEntityChunkModified(xCoord, yCoord, zCoord, this);
    }

    /** Also from the surplus slots, this is how they get empty after the number was lowered. */
    private boolean pushOut() {
        if (isEmpty()) return false;
        ForgeDirection output = output();
        IInventory target = inventoryAt(output);
        return target != null && Transfer.push(this, DayHopperPlusConfig.MAX_SLOTS, target, touchedSide(output));
    }

    private boolean pullIn() {
        if (Transfer.isFull(this)) return false;
        ForgeDirection input = input();
        IInventory source = inventoryAt(input);
        return source == null ? pickUpItem(input) : Transfer.pull(this, source, touchedSide(input));
    }

    private boolean isEmpty() {
        for (int slot = 0; slot < DayHopperPlusConfig.MAX_SLOTS; slot++) {
            if (getStackInSlot(slot) != null) return false;
        }
        return true;
    }

    private static int touchedSide(ForgeDirection side) {
        return side.getOpposite()
            .ordinal();
    }

    private boolean pickUpItem(ForgeDirection side) {
        EntityItem item = func_145897_a(worldObj, xCoord + side.offsetX, yCoord + side.offsetY, zCoord + side.offsetZ);
        return item != null && func_145898_a(this, item);
    }

    /**
     * Storage or minecart on this side. Double chests come back as one storage. In a chunk that is not loaded there is
     * none, just looking would load it.
     */
    private IInventory inventoryAt(ForgeDirection side) {
        int x = xCoord + side.offsetX;
        int y = yCoord + side.offsetY;
        int z = zCoord + side.offsetZ;
        return worldObj.blockExists(x, y, z) ? func_145893_b(worldObj, x, y, z) : null;
    }

    // endregion
    // region Sides

    Sides sides() {
        return Sides.of(getBlockMetadata(), input);
    }

    public ForgeDirection output() {
        return sides().output;
    }

    public ForgeDirection input() {
        return sides().input;
    }

    // ITurnable: this tells GregTech to draw its grid while the wrench is held
    @Override
    public ForgeDirection getFrontFacing() {
        return output();
    }

    /** Moves the output to this side. If the input is there, the two swap. */
    @Override
    public void setFrontFacing(ForgeDirection target) {
        input = sides().withOutput(target).input;
        worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, target.ordinal(), NOTIFY_NEIGHBORS_AND_CLIENTS);
        markDirty();
    }

    @Override
    public ForgeDirection getBackFacing() {
        return input();
    }

    @Override
    public boolean isValidFacing(ForgeDirection target) {
        return target != ForgeDirection.UNKNOWN;
    }

    boolean canTurn(ForgeDirection target) {
        return isValidFacing(target) && target != output();
    }

    /** Without this, tile entity and contents would be gone after turning. */
    @Override
    public boolean shouldRefresh(Block before, Block after, int metaBefore, int metaAfter, World world, int x, int y,
        int z) {
        return before != after;
    }

    // endregion
    // region Saving

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        loading = true;
        try {
            super.readFromNBT(nbt);
        } finally {
            loading = false;
        }
        readInput(nbt);
        signal = nbt.hasKey(NBT_SIGNAL) ? nbt.getBoolean(NBT_SIGNAL) : null;
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        writeInput(nbt);
        if (signal != null) nbt.setBoolean(NBT_SIGNAL, signal);
    }

    private void readInput(NBTTagCompound nbt) {
        input = nbt.hasKey(NBT_INPUT) ? ForgeDirection.getOrientation(nbt.getByte(NBT_INPUT)) : null;
        if (input == ForgeDirection.UNKNOWN) input = null;
    }

    private void writeInput(NBTTagCompound nbt) {
        if (input != null) nbt.setByte(NBT_INPUT, (byte) input.ordinal());
    }

    /** The client only needs the input, for the picture. It knows the output from the metadata. */
    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound nbt = new NBTTagCompound();
        writeInput(nbt);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, nbt);
    }

    @Override
    public void onDataPacket(NetworkManager network, S35PacketUpdateTileEntity packet) {
        readInput(packet.func_148857_g());
        worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    // endregion
}
