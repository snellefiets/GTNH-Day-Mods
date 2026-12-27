package com.snellefiets.daylift.rail;

import net.minecraft.block.Block;
import net.minecraft.block.BlockPistonBase;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.gtnewhorizon.gtnhlib.api.BlockModelInfo;
import com.gtnewhorizon.structurelib.structure.ICustomBlockSetting;
import com.snellefiets.daylib.api.Wrench;
import com.snellefiets.daylift.DayLift;
import com.snellefiets.daylift.track.BlockPos;
import com.snellefiets.daylift.track.ClickSpot;
import com.snellefiets.daylift.track.DirectionChoice;
import com.snellefiets.daylift.track.ITrackBlock;
import com.snellefiets.daylift.track.RailEnd;
import com.snellefiets.daylift.track.RailMeta;
import com.snellefiets.daylift.track.TrackMap;
import com.snellefiets.daylift.track.TrackPart;
import com.snellefiets.daylift.track.TrackPartType;
import com.snellefiets.daylift.track.WorldView;
import com.snellefiets.daylift.track.WrenchRotation;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * A part of the track: a stone with scaffold and grooves on one or more sides. Everything it remembers is in the
 * metadata. {@link TrackPartType} knows what they mean, {@link ItemTrackPart} the direction when placed.
 */
public abstract class BlockTrackPart extends Block implements ITrackBlock, ICustomBlockSetting, BlockModelInfo {

    public final TrackPartType type;
    /** The name without the mod id, like in {@link com.snellefiets.daylift.DayLiftBlocks}. */
    final String name;
    private final String front;

    /** @param front picture of the front from textures/blocks */
    BlockTrackPart(TrackPartType type, String name, String front) {
        super(Material.rock);
        this.type = type;
        this.name = name;
        this.front = front;
        setBlockName(DayLift.MOD_ID + "." + name);
        setBlockTextureName("stone");
        setCreativeTab(CreativeTabs.tabTransport);
        setHardness(1.5F);
        setResistance(10.0F);
        setStepSound(soundTypePiston);
        setHarvestLevel("pickaxe", 0);
    }

    @Override
    public final TrackPart trackPart(int meta) {
        return new TrackPart(type, meta, hasButton());
    }

    boolean hasButton() {
        return false;
    }

    // region Looks. In the world and in the inventory GTNHLib draws the model from blockstates

    /** For everything that does not know models: hologram and map. */
    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        boolean isFront = type.hasFace(meta, ForgeDirection.getOrientation(side));
        return isFront ? DayLift.proxy.sprite(front(meta)) : super.getIcon(side, meta);
    }

    String front(int meta) {
        return front;
    }

    @Override
    public boolean nhlib$isModeled() {
        return true;
    }

    /** Stays empty: if GTNHLib remembers the model itself, getIcon only returns the picture for "missing". */
    @Override
    public void nhlib$setModeled(boolean hasModel) {}

    // endregion

    /** Placing with a fixed direction, this is how the hologram projector does it. */
    @Override
    public void setBlock(World world, int x, int y, int z, int meta) {
        world.setBlock(x, y, z, this, meta, 3);
    }

    /** With a part in the hand the track grows at its end, with a wrench this part turns. */
    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        ItemStack held = player.getCurrentEquippedItem();
        if (held == null) return false;
        BlockPos pos = new BlockPos(x, y, z);
        ClickSpot spot = new ClickSpot(ForgeDirection.getOrientation(side), hitX, hitY, hitZ);
        if (held.getItem() instanceof ItemTrackPart) {
            if (!world.isRemote) new TrackExtender(world, player, held).extendFrom(pos, spot);
            return true;
        }
        if (!isTurnable() || !Wrench.isWrench(held)) return false;
        if (!world.isRemote) turnWithWrench(world, pos, player, spot);
        return true;
    }

    // region Placing and breaking

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        super.onBlockAdded(world, x, y, z);
        TrackMap.changed(world, x, y, z);
    }

    /** If a platform hangs in front of it, it drops. The new block is already in the world here. */
    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        super.breakBlock(world, x, y, z, block, meta);
        TrackMap.changed(world, x, y, z);
    }

    // endregion
    // region Turning

    /** Can it be turned with the wrench? Then the client shows the grid. */
    public boolean isTurnable() {
        return false;
    }

    /** The new metadata after a click on this field, see {@link WrenchRotation}. */
    int turned(int meta, ForgeDirection side, ForgeDirection field) {
        return TrackPartType.NO_META;
    }

    /** If this changes nothing, it costs nothing. */
    private void turnWithWrench(World world, BlockPos pos, EntityPlayer player, ClickSpot spot) {
        int newMeta = turned(world.getBlockMetadata(pos.x, pos.y, pos.z), spot.side, WrenchRotation.field(spot));
        if (newMeta == TrackPartType.NO_META || !Wrench.wearDown(player)) return;
        setMeta(world, pos, newMeta);
        Wrench.playSound(world, pos.x, pos.y, pos.z);
    }

    /** The part points somewhere else from now on. Only on the server. */
    void setMeta(World world, BlockPos pos, int meta) {
        world.setBlockMetadataWithNotify(pos.x, pos.y, pos.z, meta, 3);
        TrackMap.changed(world, pos.x, pos.y, pos.z);
    }

    /**
     * Stays empty: otherwise the wrench of GregTech turns it itself, and it does not say which field was clicked. This
     * way the click arrives at {@link #onBlockActivated}.
     */
    @Override
    public ForgeDirection[] getValidRotations(World world, int x, int y, int z) {
        return new ForgeDirection[0];
    }

    /** Wrenches of other mods only know the side. That works like a click in the center. */
    @Override
    public boolean rotateBlock(World world, int x, int y, int z, ForgeDirection side) {
        int newMeta = turned(world.getBlockMetadata(x, y, z), side, side);
        if (newMeta == TrackPartType.NO_META) return false;
        if (!world.isRemote) setMeta(world, new BlockPos(x, y, z), newMeta);
        return true;
    }

    // endregion
    // region Direction when placed

    /**
     * Next to the part on this side. {@link TrackPartType#NO_META} if none there runs towards this spot or it does not
     * fit.
     */
    final int metaConnectingTo(World world, BlockPos pos, ForgeDirection side) {
        TrackPart neighbor = WorldView.partAt(world, pos.plus(side));
        if (neighbor == null) return TrackPartType.NO_META;
        for (RailEnd end : neighbor.ends()) {
            if (end.direction == side.getOpposite()) return type.metaWithEnd(end.counterpart());
        }
        return TrackPartType.NO_META;
    }

    /**
     * No matching part was clicked. If something next door runs towards this spot, it goes on there. Otherwise it
     * points to the player, like a piston: vertically in the wall, in the floor it runs away from the player.
     */
    final int metaByDefault(World world, BlockPos pos, EntityPlayer player) {
        ForgeDirection towardsPlayer = RailMeta.front(RailMeta.facingPlayer(player));
        int pistonSide = BlockPistonBase.determineOrientation(world, pos.x, pos.y, pos.z, player);
        boolean inFloor = pistonSide == ForgeDirection.UP.ordinal();
        RailEnd preferred = inFloor ? new RailEnd(ForgeDirection.UP, towardsPlayer)
            : new RailEnd(towardsPlayer, ForgeDirection.UP);
        return DirectionChoice.whenPlaced(type, end -> WorldView.isConnected(world, pos, end), preferred);
    }

    // endregion
}
