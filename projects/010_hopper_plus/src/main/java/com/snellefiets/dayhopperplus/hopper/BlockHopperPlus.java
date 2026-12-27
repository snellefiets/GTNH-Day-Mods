package com.snellefiets.dayhopperplus.hopper;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.snellefiets.dayhopperplus.DayHopperPlus;
import com.snellefiets.dayhopperplus.DayHopperPlusBlocks;
import com.snellefiets.dayhopperplus.DayHopperPlusConfig;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.GregTechAPI;
import gregtech.api.enums.SoundResource;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTUtility;

/**
 * The Hoppy. The metadata holds the side of the output: 0 down, 1 up, 2 north, 3 south, 4 west, 5 east.
 * {@link TileHopperPlus} knows the input.
 */
public class BlockHopperPlus extends Block {

    /** What one turn with the wrench costs, for wrenches that wear out and for electric ones. */
    private static final int WRENCH_WEAR = 1;
    private static final int WRENCH_EU = 1000;

    /** Set by the client as soon as it can draw the block. */
    public static int renderType;

    @SideOnly(Side.CLIENT)
    private IIcon inside;
    @SideOnly(Side.CLIENT)
    private IIcon rim;

    public BlockHopperPlus() {
        super(Material.iron);
        setBlockName(DayHopperPlus.MOD_ID + "." + DayHopperPlusBlocks.HOPPER_PLUS);
        setCreativeTab(CreativeTabs.tabRedstone);
        // Like the normal hopper
        setHardness(3.0F);
        setResistance(8.0F);
        setStepSound(soundTypeMetal);
        // The wrench. The pickaxe works too, because of the material
        setHarvestLevel("wrench", 0);
    }

    /** The input is at the block that was clicked, the output is opposite. */
    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        return side;
    }

    /** If it was renamed in an anvil, the window shows that name too. */
    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        if (stack.hasDisplayName() && world.getTileEntity(x, y, z) instanceof TileHopperPlus hopper) {
            hopper.func_145886_a(stack.getDisplayName());
        }
    }

    @Override
    public boolean hasTileEntity(int meta) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, int meta) {
        return new TileHopperPlus();
    }

    // region Right-click and turning

    /**
     * Opens the window, except with a wrench in hand. The one of GregTech has already turned the block through
     * {@link #rotateBlock}, only the wrenches of other mods get here.
     */
    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (world.isRemote) return true;
        if (!(world.getTileEntity(x, y, z) instanceof TileHopperPlus hopper)) return true;
        ItemStack held = player.getCurrentEquippedItem();
        if (!GTUtility.isStackInList(held, GregTechAPI.sWrenchList)) {
            // The number of the window is the number of slots, that tells the client what is set on the server
            player.openGui(DayHopperPlus.instance, hopper.getSizeInventory(), world, x, y, z);
            return true;
        }
        ForgeDirection target = GTUtility.determineWrenchingSide(ForgeDirection.getOrientation(side), hitX, hitY, hitZ);
        if (hopper.canTurn(target) && GTModHandler.damageOrDechargeItem(held, WRENCH_WEAR, WRENCH_EU, player)) {
            hopper.setFrontFacing(target);
            GTUtility.sendSoundToPlayers(world, SoundResource.GTCEU_OP_WRENCH, 1.0F, 1.0F, x + 0.5, y + 0.5, z + 0.5);
        }
        return true;
    }

    @Override
    public ForgeDirection[] getValidRotations(World world, int x, int y, int z) {
        return ForgeDirection.VALID_DIRECTIONS.clone();
    }

    /** Moves the output to this side. GregTech asks on the client too, but only the server turns the block. */
    @Override
    public boolean rotateBlock(World world, int x, int y, int z, ForgeDirection target) {
        if (!(world.getTileEntity(x, y, z) instanceof TileHopperPlus hopper) || !hopper.canTurn(target)) return false;
        if (!world.isRemote) hopper.setFrontFacing(target);
        return true;
    }

    // endregion
    // region Redstone and breaking

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (!world.isRemote && world.getTileEntity(x, y, z) instanceof TileHopperPlus hopper) hopper.updateSignal();
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        return world.getTileEntity(x, y, z) instanceof TileHopperPlus hopper
            ? Container.calcRedstoneFromInventory(hopper)
            : 0;
    }

    /** All five slots, even those that cannot be used right now. */
    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (world.getTileEntity(x, y, z) instanceof TileHopperPlus hopper) {
            for (int i = 0; i < DayHopperPlusConfig.MAX_SLOTS; i++) {
                ItemStack stack = hopper.getStackInSlotOnClosing(i);
                if (stack != null) dropItem(world, x, y, z, stack);
            }
            world.func_147453_f(x, y, z, block);
        }
        super.breakBlock(world, x, y, z, block, meta);
    }

    private static void dropItem(World world, int x, int y, int z, ItemStack stack) {
        if (!world.isRemote) world.spawnEntityInWorld(new EntityItem(world, x + 0.5, y + 0.5, z + 0.5, stack));
    }

    // endregion
    // region Shape

    /** For aiming, the whole block counts, so that the grid of the wrench can be hit everywhere. */
    @Override
    public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB area, List<AxisAlignedBB> list,
        Entity entity) {
        Sides sides = sidesAt(world, x, y, z);
        for (double[] box : Shape.collisionBoxes(sides.input.ordinal(), sides.output.ordinal())) {
            AxisAlignedBB bounds = AxisAlignedBB.getBoundingBox(box[0], box[1], box[2], box[3], box[4], box[5])
                .offset(x, y, z);
            if (area.intersectsWith(bounds)) list.add(bounds);
        }
    }

    /** On the client the block can be there already while its tile entity is not. Then the input is a guess. */
    public static Sides sidesAt(IBlockAccess world, int x, int y, int z) {
        return world.getTileEntity(x, y, z) instanceof TileHopperPlus hopper ? hopper.sides()
            : Sides.of(world.getBlockMetadata(x, y, z), null);
    }

    /** No side is solid, otherwise the chest below would not open. */
    @Override
    public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
        return false;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    // endregion
    // region Look

    @Override
    public int getRenderType() {
        return renderType;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean shouldSideBeRendered(IBlockAccess world, int x, int y, int z, int side) {
        return true;
    }

    /** The pictures of the normal hopper, so it fits resource packs too. Only the light rim is our own. */
    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister iconRegister) {
        blockIcon = iconRegister.registerIcon("hopper_outside");
        inside = iconRegister.registerIcon("hopper_inside");
        rim = iconRegister.registerIcon(DayHopperPlus.MOD_ID + ":output");
    }

    /** The floor inside the opening. */
    @SideOnly(Side.CLIENT)
    public IIcon inside() {
        return inside;
    }

    /** The last pixel at the output. */
    @SideOnly(Side.CLIENT)
    public IIcon rim() {
        return rim;
    }

    // endregion
}
