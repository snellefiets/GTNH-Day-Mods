package com.snellefiets.dayioplug.plug;

import java.util.Arrays;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.cleanroommc.modularui.factory.GuiFactories;
import com.snellefiets.dayioplug.DayIoPlug;
import com.snellefiets.dayioplug.DayIoPlugBlocks;
import com.snellefiets.daylib.DayLib;
import com.snellefiets.daylib.DayLibBlocks;
import com.snellefiets.daylib.api.MachineBlock;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.GregTechAPI;
import gregtech.api.enums.SoundResource;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTUtility;

/**
 * The IO-Plug. The metadata holds the direction of the hole: 0 down, 1 up, 2 north, 3 south, 4 west, 5 east. The device
 * is on the opposite side until someone turns the hole. Then {@link TileIoPlug} knows where it is.
 */
public class BlockIoPlug extends MachineBlock {

    @SideOnly(Side.CLIENT)
    private IIcon frontIcon;
    @SideOnly(Side.CLIENT)
    private IIcon backIcon;

    public BlockIoPlug() {
        super(DayIoPlug.MOD_ID, DayIoPlugBlocks.IOPLUG);
        setBlockTextureName(DayLib.MOD_ID + ":" + DayLibBlocks.IRON_HULL);
    }

    /** The hole points to where the player stands when placing it: the back sits on the clicked block. */
    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        return side;
    }

    /** A chest only opens if the block above it is not solid at the bottom. */
    @Override
    public boolean isSideSolid(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
        return side != ForgeDirection.DOWN;
    }

    @Override
    public boolean hasTileEntity(int meta) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, int meta) {
        return new TileIoPlug();
    }

    // region Right-click and turning

    /**
     * Opens the window, except with a wrench in the hand. The one from GregTech turns the block before that through
     * {@link #rotateBlock}, only the wrenches of other mods get here.
     */
    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (world.isRemote) return true;
        ItemStack held = player.getCurrentEquippedItem();
        if (!GTUtility.isStackInList(held, GregTechAPI.sWrenchList)) {
            GuiFactories.tileEntity()
                .open(player, x, y, z);
            return true;
        }
        ForgeDirection target = GTUtility.determineWrenchingSide(ForgeDirection.getOrientation(side), hitX, hitY, hitZ);
        if (world.getTileEntity(x, y, z) instanceof TileIoPlug plug && plug.canTurn(target)
            && GTModHandler.damageOrDechargeItem(held, 1, 1000, player)) {
            plug.setFrontFacing(target);
            GTUtility.sendSoundToPlayers(world, SoundResource.GTCEU_OP_WRENCH, 1.0F, 1.0F, x + 0.5, y + 0.5, z + 0.5);
        }
        return true;
    }

    /** The hole may go anywhere except towards the machine. */
    @Override
    public ForgeDirection[] getValidRotations(World world, int x, int y, int z) {
        return world.getTileEntity(x, y, z) instanceof TileIoPlug plug ? Arrays.stream(ForgeDirection.VALID_DIRECTIONS)
            .filter(plug::isValidFacing)
            .toArray(ForgeDirection[]::new) : new ForgeDirection[0];
    }

    /** Turns the hole to this side. GregTech also asks on the client, but it is only turned on the server. */
    @Override
    public boolean rotateBlock(World world, int x, int y, int z, ForgeDirection target) {
        if (!(world.getTileEntity(x, y, z) instanceof TileIoPlug plug) || !plug.canTurn(target)) return false;
        if (!world.isRemote) plug.setFrontFacing(target);
        return true;
    }

    // endregion

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (!world.isRemote && world.getTileEntity(x, y, z) instanceof TileIoPlug plug) plug.checkSoon();
    }

    // region Looks

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister icons) {
        super.registerBlockIcons(icons);
        frontIcon = icons.registerIcon(DayIoPlug.MOD_ID + ":plug_front");
        backIcon = icons.registerIcon(DayIoPlug.MOD_ID + ":plug_back");
    }

    /** In the world. */
    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(IBlockAccess world, int x, int y, int z, int side) {
        ForgeDirection hole = ForgeDirection.getOrientation(world.getBlockMetadata(x, y, z));
        // The block can already be there on the client while its tile entity is not
        ForgeDirection machine = world.getTileEntity(x, y, z) instanceof TileIoPlug plug ? plug.machineSide()
            : hole.getOpposite();
        return picture(side, hole, machine);
    }

    /** In the inventory. The south side is visible there, so the hole is always on it. */
    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return picture(side, ForgeDirection.SOUTH, ForgeDirection.NORTH);
    }

    @SideOnly(Side.CLIENT)
    private IIcon picture(int side, ForgeDirection hole, ForgeDirection machine) {
        if (side == hole.ordinal()) return frontIcon;
        return side == machine.ordinal() ? backIcon : blockIcon;
    }

    // endregion
}
