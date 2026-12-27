package com.snellefiets.daydiningtable.table;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.gtnewhorizon.gtnhlib.api.BlockModelInfo;
import com.snellefiets.daydiningtable.DayDiningTable;
import com.snellefiets.daydiningtable.DayDiningTableBlocks;

/**
 * The dining table. The metadata holds the side with the latch of the chest, as with the chest of Minecraft: 2 north, 3
 * south, 4 west, 5 east. blockstates/dining_table.json says what it looks like.
 */
public class BlockDiningTable extends BlockContainer implements BlockModelInfo {

    /** A player looking south, west, north or east stands on this side. */
    private static final ForgeDirection[] SIDE_TOWARDS_PLAYER = { ForgeDirection.NORTH, ForgeDirection.EAST,
        ForgeDirection.SOUTH, ForgeDirection.WEST };
    private static final float FULL_TURN = 360.0F;
    /** Tells the players nearby, but not the neighboring blocks. */
    private static final int SEND_TO_CLIENTS = 2;

    public BlockDiningTable() {
        super(Material.wood);
        setBlockName(DayDiningTable.MOD_ID + "." + DayDiningTableBlocks.DINING_TABLE);
        // For the crumbs when breaking it and for maps
        setBlockTextureName("planks_oak");
        setCreativeTab(CreativeTabs.tabDecorations);
        setHardness(2.5F);
        setStepSound(soundTypeWood);
        setHarvestLevel("axe", 0);
    }

    // region Look. In the world and in the inventory GTNHLib draws the model from blockstates

    @Override
    public boolean nhlib$isModeled() {
        return true;
    }

    /** Stays empty: if GTNHLib remembers the model itself, getIcon only returns the picture for "missing". */
    @Override
    public void nhlib$setModeled(boolean hasModel) {}

    /** You can see through between the legs. */
    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    /** Torches and lamps can stand on the top. */
    @Override
    public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
        return side == ForgeDirection.UP;
    }

    // endregion

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileDiningTable();
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
        int sides = SIDE_TOWARDS_PLAYER.length;
        int facing = MathHelper.floor_double(player.rotationYaw * sides / FULL_TURN + 0.5D) & (sides - 1);
        world.setBlockMetadataWithNotify(x, y, z, SIDE_TOWARDS_PLAYER[facing].ordinal(), SEND_TO_CLIENTS);
    }

    /** The side with the latch. Commands and other mods may place a table without one, then it is the south. */
    public static ForgeDirection frontSide(int meta) {
        ForgeDirection side = ForgeDirection.getOrientation(meta);
        boolean isHorizontal = side.offsetX != 0 || side.offsetZ != 0;
        return isHorizontal ? side : ForgeDirection.SOUTH;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (!world.isRemote) player.openGui(DayDiningTable.instance, 0, world, x, y, z);
        return true;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (world.getTileEntity(x, y, z) instanceof TileDiningTable table) {
            table.dropContents();
            world.func_147453_f(x, y, z, block);
        }
        super.breakBlock(world, x, y, z, block, meta);
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        return world.getTileEntity(x, y, z) instanceof TileDiningTable table
            ? Container.calcRedstoneFromInventory(table)
            : 0;
    }
}
