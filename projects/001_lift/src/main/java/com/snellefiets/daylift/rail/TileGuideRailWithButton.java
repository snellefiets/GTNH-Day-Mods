package com.snellefiets.daylift.rail;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

import com.snellefiets.daylift.structure.StructureChecker;
import com.snellefiets.daylift.structure.StructureReport;
import com.snellefiets.daylift.track.BlockPos;
import com.snellefiets.daylift.track.ICallButton;
import com.snellefiets.daylift.track.RailMeta;
import com.snellefiets.daylift.track.Track;
import com.snellefiets.daylift.track.TrackMap;

/**
 * Knows whether the button is lit and remembers for a moment what the lift is missing. There is no tick. WAILA and the
 * hologram projector only find the block with a tile entity.
 */
public class TileGuideRailWithButton extends TileEntity implements ICallButton {

    /** A result is valid for this many ticks, no matter how many players are looking. */
    private static final int VALID_TICKS = 20;
    private static final String NBT_LIT = "Leuchtet";

    private boolean lit;
    private StructureReport report;
    private Track track;
    private long checkedAt;

    /** The front of the rail, UNKNOWN if it does not run up and down. */
    public ForgeDirection columnFront() {
        return RailMeta.columnFront(getBlockMetadata());
    }

    public BlockPos pos() {
        return new BlockPos(xCoord, yCoord, zCoord);
    }

    // region Lit while the platform is on its way here

    public boolean isLit() {
        return lit;
    }

    @Override
    public void setLit(boolean on) {
        if (lit == on) return;
        lit = on;
        markDirty();
        worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        lit = nbt.getBoolean(NBT_LIT);
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setBoolean(NBT_LIT, lit);
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setBoolean(NBT_LIT, lit);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, nbt);
    }

    /** Only on the client. The block has to be drawn again afterwards. */
    @Override
    public void onDataPacket(NetworkManager network, S35PacketUpdateTileEntity packet) {
        lit = packet.func_148857_g()
            .getBoolean(NBT_LIT);
        worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    // endregion

    // region What the lift is missing

    /** What is shown at the button, null if there is nothing to say. Only on the server. */
    public StructureReport report() {
        return report;
    }

    /** Looks again if the last result is too old. Only on the server. */
    public void refreshReport() {
        long now = worldObj.getTotalWorldTime();
        boolean isStillValid = report != null && !track.isOutdated() && now - checkedAt < VALID_TICKS;
        if (isStillValid) return;
        checkedAt = now;
        report = null;
        TrackMap map = TrackMap.of(worldObj);
        track = map.at(pos());
        if (track == null) return;
        map.cleanUpButtons(track);
        report = StructureChecker.checkForButton(worldObj, track);
    }

    // endregion

    @Override
    public boolean canUpdate() {
        return false;
    }
}
