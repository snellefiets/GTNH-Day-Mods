package com.snellefiets.dayblocklabels.label;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.snellefiets.dayblocklabels.DayBlockLabels;
import com.snellefiets.dayblocklabels.DayBlockLabelsBlocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * The block space in front of a labeled side. When aiming it is only there where lines are, it lets everything else
 * through. As the side that was hit it always reports the labeled one. That way the server knows which label is
 * meant, too.
 */
public class BlockLabel extends BlockContainer {

    /** The target stands this far in front of the face, in pixels. */
    private static final double DEPTH = 1;

    public BlockLabel() {
        // Like a torch: water washes it away, a piston breaks it off
        super(Material.circuits);
        setBlockName(DayBlockLabels.MOD_ID + "." + DayBlockLabelsBlocks.BLOCK_LABEL);
        setCreativeTab(CreativeTabs.tabDecorations);
        setHardness(0.0F);
        setStepSound(soundTypeWood);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileLabel();
    }

    static TileLabel tileAt(IBlockAccess world, int x, int y, int z) {
        return world.getTileEntity(x, y, z) instanceof TileLabel tile ? tile : null;
    }

    // region Aiming

    @Override
    public MovingObjectPosition collisionRayTrace(World world, int x, int y, int z, Vec3 from, Vec3 to) {
        TileLabel tile = tileAt(world, x, y, z);
        if (tile == null) return null;
        MovingObjectPosition nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (Label label : tile.labels()) {
            AxisAlignedBB line = lineBox(world, tile, label);
            MovingObjectPosition hit = line == null ? null : line.calculateIntercept(from, to);
            if (hit == null) continue;
            double distance = from.squareDistanceTo(hit.hitVec);
            if (distance >= nearestDistance) continue;
            nearestDistance = distance;
            nearest = new MovingObjectPosition(x, y, z, label.side, hit.hitVec);
        }
        return nearest;
    }

    /** @return what you hit at the line, in the world. {@code null} while the block behind it is not loaded */
    private static AxisAlignedBB lineBox(World world, TileLabel tile, Label label) {
        ChunkPosition behind = tile.blockBehind(label.side);
        if (!world.blockExists(behind.chunkPosX, behind.chunkPosY, behind.chunkPosZ)) return null;
        BlockFace face = tile.face(label);
        double[] box = face.box(label.layout(face).hitArea, DEPTH);
        return AxisAlignedBB.getBoundingBox(box[0], box[1], box[2], box[3], box[4], box[5])
            .offset(behind.chunkPosX, behind.chunkPosY, behind.chunkPosZ);
    }

    /** The outline when aiming, only around the line that was hit. */
    @Override
    @SideOnly(Side.CLIENT)
    public AxisAlignedBB getSelectedBoundingBoxFromPool(World world, int x, int y, int z) {
        MovingObjectPosition target = DayBlockLabels.proxy.aimedAt();
        TileLabel tile = tileAt(world, x, y, z);
        if (tile != null && target != null && target.blockX == x && target.blockY == y && target.blockZ == z) {
            Label label = tile.label(target.sideHit);
            AxisAlignedBB line = label == null ? null : lineBox(world, tile, label);
            if (line != null) return line;
        }
        return AxisAlignedBB.getBoundingBox(x, y, z, x, y, z);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null;
    }

    // endregion
    // region Clicks

    /** Only for those who ask the block directly. The clicks of players end in {@link RightClickHandler}. */
    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        TileLabel tile = tileAt(world, x, y, z);
        if (!world.isRemote && tile != null) openWindow(tile, side, player);
        return true;
    }

    /** Puts the held item into the first slot, the player keeps it. */
    static void showHeld(TileLabel tile, int side, EntityPlayer player) {
        Label label = tile.label(side);
        if (label != null) tile.setItem(label, 0, player.getCurrentEquippedItem());
    }

    /** Only on the server, it tells the client. Nothing opens if there is no label on this side. */
    static void openWindow(TileLabel tile, int side, EntityPlayer player) {
        player.openGui(DayBlockLabels.instance, side, tile.getWorldObj(), tile.xCoord, tile.yCoord, tile.zCoord);
    }

    /**
     * The client waits for the server, which only removes the label that was hit ({@link LeftClickHandler}).
     * Otherwise the others in the block space would be gone for a moment.
     */
    @Override
    @SuppressWarnings("deprecation")
    public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z) {
        return !world.isRemote && super.removedByPlayer(world, player, x, y, z);
    }

    // endregion
    // region Replacing and dropping

    @Override
    public boolean isReplaceable(IBlockAccess world, int x, int y, int z) {
        return true;
    }

    /** If the block behind a label is gone, the label drops. */
    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (world.isRemote) return;
        TileLabel tile = tileAt(world, x, y, z);
        if (tile == null) return;
        for (Label label : tile.labels()) {
            ChunkPosition behind = tile.blockBehind(label.side);
            int bx = behind.chunkPosX;
            int by = behind.chunkPosY;
            int bz = behind.chunkPosZ;
            if (!world.blockExists(bx, by, bz) || AttachRules.canHold(world, bx, by, bz)) continue;
            drop(tile, label.side);
        }
    }

    /** Removes one, and with the last one also the block. */
    static void remove(TileLabel tile, int side) {
        if (tile.remove(side)) clearIfEmpty(tile);
    }

    /** Like {@link #remove}, and the label falls to the ground. */
    static void drop(TileLabel tile, int side) {
        if (!tile.remove(side)) return;
        DayBlockLabelsBlocks.blockLabel.dropLabel(tile.getWorldObj(), tile.xCoord, tile.yCoord, tile.zCoord);
        clearIfEmpty(tile);
    }

    private static void clearIfEmpty(TileLabel tile) {
        World world = tile.getWorldObj();
        List<Label> left = tile.labels();
        if (left.isEmpty()) world.setBlockToAir(tile.xCoord, tile.yCoord, tile.zCoord);
    }

    private void dropLabel(World world, int x, int y, int z) {
        dropBlockAsItem(world, x, y, z, new ItemStack(this));
    }

    /** If the whole block space disappears, no matter how, all labels drop here. */
    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        TileLabel tile = tileAt(world, x, y, z);
        List<ChunkPosition> behind = new ArrayList<>();
        if (tile != null && !world.isRemote) {
            for (Label label : tile.labels()) {
                dropLabel(world, x, y, z);
                behind.add(tile.blockBehind(label.side));
            }
        }
        super.breakBlock(world, x, y, z, block, meta);
        for (ChunkPosition marked : behind) MarkedKeeper.changed(world, marked);
    }

    /** Water and pistons report the breaking in addition. If something came out here, every label would exist twice. */
    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        return new ArrayList<>();
    }

    @Override
    public int quantityDropped(Random random) {
        return 0;
    }

    // endregion
    // region Appearance

    /** Everything is drawn in LabelRenderer. */
    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    /** No side is solid, otherwise the chest below would not open. */
    @Override
    public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
        return false;
    }

    /** For the particles when breaking. */
    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister iconRegister) {
        blockIcon = iconRegister.registerIcon("planks_oak");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public String getItemIconName() {
        return DayBlockLabels.MOD_ID + ":" + DayBlockLabelsBlocks.BLOCK_LABEL;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Item getItem(World world, int x, int y, int z) {
        return Item.getItemFromBlock(this);
    }

    // endregion
}
