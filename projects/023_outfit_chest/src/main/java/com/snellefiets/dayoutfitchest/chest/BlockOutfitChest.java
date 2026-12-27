package com.snellefiets.dayoutfitchest.chest;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.gtnewhorizon.gtnhlib.api.BlockModelInfo;
import com.snellefiets.dayoutfitchest.DayOutfitChest;
import com.snellefiets.dayoutfitchest.DayOutfitChestBlocks;

/**
 * The chest on its stand. The metadata holds the front, as with the chest of Minecraft: 2 north, 3 south, 4 west, 5
 * east. blockstates/outfit_chest.json says what it looks like.
 */
public class BlockOutfitChest extends BlockContainer implements BlockModelInfo {

    /** A player looking south, west, north or east stands on this side. */
    private static final ForgeDirection[] SIDE_TOWARDS_PLAYER = { ForgeDirection.NORTH, ForgeDirection.EAST,
        ForgeDirection.SOUTH, ForgeDirection.WEST };

    private static final float EDGE = 2 / 16F;
    /** As hard as the Iron Chest. */
    private static final float HARDNESS = 3;
    private static final float RESISTANCE = 10;
    /** Flag of setBlockMetadataWithNotify. */
    private static final int TELL_PLAYERS = 2;

    public BlockOutfitChest() {
        super(Material.iron);
        setBlockName(DayOutfitChest.MOD_ID + "." + DayOutfitChestBlocks.OUTFIT_CHEST);
        // For the crumbs when breaking it and for maps
        setBlockTextureName(DayOutfitChest.MOD_ID + ":" + DayOutfitChestBlocks.OUTFIT_CHEST + "_side");
        setCreativeTab(CreativeTabs.tabDecorations);
        setHardness(HARDNESS);
        setResistance(RESISTANCE);
        setStepSound(soundTypeMetal);
        setHarvestLevel("pickaxe", 0);
        setBlockBounds(EDGE, 0, EDGE, 1 - EDGE, 1, 1 - EDGE);
    }

    // region Look. In the world and in the inventory GTNHLib draws the model from blockstates

    @Override
    public boolean nhlib$isModeled() {
        return true;
    }

    /** Stays empty: if GTNHLib remembers the model itself, getIcon only returns the picture for "missing". */
    @Override
    public void nhlib$setModeled(boolean hasModel) {}

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    // endregion

    /** Whoever has just stored everything has no pickaxe anymore. The chest is not lost because of that. */
    @Override
    public boolean canHarvestBlock(EntityPlayer player, int meta) {
        return true;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileOutfitChest();
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
        int facing = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
        world.setBlockMetadataWithNotify(x, y, z, SIDE_TOWARDS_PLAYER[facing].ordinal(), TELL_PLAYERS);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (!world.isRemote) player.openGui(DayOutfitChest.instance, 0, world, x, y, z);
        return true;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (world.getTileEntity(x, y, z) instanceof TileOutfitChest chest) chest.dropContents();
        super.breakBlock(world, x, y, z, block, meta);
    }
}
