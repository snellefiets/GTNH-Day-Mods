package com.snellefiets.dayblocklabels.label;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.ChunkPosition;
import net.minecraftforge.common.util.Constants;

/** A block space with up to six labels, one per side. Never ticks. */
public class TileLabel extends TileEntity {

    private static final String LABELS = "Labels";

    private final Label[] labels = new Label[BlockFace.SIDES];

    /** @return {@code null} if there is none on this side */
    public Label label(int side) {
        return side >= 0 && side < BlockFace.SIDES ? labels[side] : null;
    }

    public List<Label> labels() {
        List<Label> all = new ArrayList<>(BlockFace.SIDES);
        for (Label label : labels) if (label != null) all.add(label);
        return all;
    }

    void attach(Label label) {
        labels[label.side] = label;
        changed();
    }

    /** @param stack {@code null} removes the item */
    public void setItem(Label label, int slot, ItemStack stack) {
        label.setItem(slot, stack);
        changed();
    }

    public void setPosition(Label label, int position) {
        label.setPosition(position);
        changed();
    }

    public void setSize(Label label, int size) {
        label.setSize(size);
        changed();
    }

    public void rotate(Label label) {
        label.setRotation((label.rotation() + 1) % Label.ROTATIONS);
        changed();
    }

    public void setWood(Label label, int wood) {
        label.setWood(wood);
        changed();
    }

    /** @param text what to set, add or remove */
    public void changeInscription(Label label, InscriptionChange change, String text) {
        if (!change.apply(label.inscription(), text)) return;
        changed();
        MarkedKeeper.changed(worldObj, blockBehind(label.side));
    }

    /** @return whether there was one */
    boolean remove(int side) {
        if (label(side) == null) return false;
        labels[side] = null;
        changed();
        MarkedKeeper.changed(worldObj, blockBehind(side));
        return true;
    }

    /** The block the label on this side hangs on. */
    public ChunkPosition blockBehind(int side) {
        return new ChunkPosition(xCoord - Measuring.dx(side), yCoord - Measuring.dy(side), zCoord - Measuring.dz(side));
    }

    /** The face the label lies on, measured just now. */
    public BlockFace face(Label label) {
        ChunkPosition behind = blockBehind(label.side);
        return Measuring.face(worldObj, behind.chunkPosX, behind.chunkPosY, behind.chunkPosZ, label.side, label.facing);
    }

    /** A loaded place reports its labels, so blocks from before are on the list of marked blocks, too. */
    @Override
    public void validate() {
        super.validate();
        for (Label label : labels()) {
            if (label.isInscribed()) MarkedKeeper.loaded(worldObj, blockBehind(label.side));
        }
    }

    private void changed() {
        markDirty();
        worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    @Override
    public boolean canUpdate() {
        return false;
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setTag(LABELS, write());
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        read(nbt);
    }

    private NBTTagList write() {
        NBTTagList list = new NBTTagList();
        for (Label label : labels) if (label != null) list.appendTag(LabelStorage.write(label));
        return list;
    }

    private void read(NBTTagCompound nbt) {
        NBTTagList list = nbt.getTagList(LABELS, Constants.NBT.TAG_COMPOUND);
        Label[] loaded = new Label[BlockFace.SIDES];
        for (int i = 0; i < list.tagCount(); i++) {
            Label label = LabelStorage.read(list.getCompoundTagAt(i));
            if (label != null) loaded[label.side] = label;
        }
        System.arraycopy(loaded, 0, labels, 0, BlockFace.SIDES);
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setTag(LABELS, write());
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, nbt);
    }

    @Override
    public void onDataPacket(NetworkManager network, S35PacketUpdateTileEntity packet) {
        read(packet.func_148857_g());
    }

    /** Without this Minecraft also draws a block without collision behind your back. */
    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return AxisAlignedBB.getBoundingBox(xCoord - 1, yCoord - 1, zCoord - 1, xCoord + 2, yCoord + 2, zCoord + 2);
    }
}
