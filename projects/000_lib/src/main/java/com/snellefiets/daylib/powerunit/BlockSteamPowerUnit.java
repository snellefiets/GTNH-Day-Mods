package com.snellefiets.daylib.powerunit;

import net.minecraft.block.ITileEntityProvider;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.cleanroommc.modularui.factory.GuiFactories;
import com.gtnewhorizon.gtnhlib.api.BlockModelInfo;
import com.gtnewhorizon.structurelib.structure.ICustomBlockSetting;
import com.snellefiets.daylib.DayLib;
import com.snellefiets.daylib.DayLibBlocks;
import com.snellefiets.daylib.api.MachineBlock;
import com.snellefiets.daylib.client.PowerUnitModel;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.GregTechAPI;
import gregtech.api.enums.SoundResource;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTUtility;

/**
 * The Steam Power Unit. The metadata is the side it was placed against: 0 down, 1 up, 2 north, 3 south, 4 west, 5 east.
 * It only decides where gauge and vent start out, the unit drives a device through any side. Tank and answers are in
 * {@link TileSteamPowerUnit}, the looks in blockstates/dampfaggregat.json.
 */
public class BlockSteamPowerUnit extends MachineBlock
    implements ITileEntityProvider, ICustomBlockSetting, BlockModelInfo {

    /** Block event: it hisses. Its value is the side of the vent. */
    static final int EVENT_VENTING = 1;
    private static final int CLOUDS = 8;

    /** The side on which a player stands who looks south, west, north or east. */
    private static final ForgeDirection[] SIDE_TOWARDS_PLAYER = { ForgeDirection.NORTH, ForgeDirection.EAST,
        ForgeDirection.SOUTH, ForgeDirection.WEST };

    public BlockSteamPowerUnit() {
        super(DayLib.MOD_ID, DayLibBlocks.STEAM_POWER_UNIT);
        setBlockTextureName("gregtech:iconsets/MACHINE_BRONZEBRICKS_SIDE");
    }

    // region Looks. In the world and in the inventory GTNHLib draws the model from blockstates

    /** For everything that knows no models: hologram and map. The vent sits here as with the projector. */
    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        ForgeDirection there = ForgeDirection.getOrientation(side);
        PowerUnitSides sides = PowerUnitSides.whenPlaced(mountSide(meta), ForgeDirection.NORTH);
        if (there == sides.vent) return PowerUnitModel.sprite("power_unit_vent");
        if (there == sides.gauge) return PowerUnitModel.sprite("power_unit_gauge");
        return super.getIcon(side, meta);
    }

    @Override
    public boolean nhlib$isModeled() {
        return true;
    }

    /** Stays empty: if GTNHLib remembered the model itself, getIcon would only return the "missing" picture. */
    @Override
    public void nhlib$setModeled(boolean hasModel) {}

    // endregion

    static ForgeDirection mountSide(int meta) {
        return ForgeDirection.getOrientation(meta);
    }

    /** Remembers the side of the clicked block. */
    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ, int meta) {
        return ForgeDirection.OPPOSITES[side];
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase player, ItemStack stack) {
        if (world.getTileEntity(x, y, z) instanceof TileSteamPowerUnit unit) {
            int facing = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
            unit.placedBy(SIDE_TOWARDS_PLAYER[facing]);
        }
    }

    /** Placing with a fixed direction, as the hologram projector does. The vent is then on top, otherwise north. */
    @Override
    public void setBlock(World world, int x, int y, int z, int meta) {
        world.setBlock(x, y, z, this, meta, 3);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileSteamPowerUnit();
    }

    // region Right click and turning

    /**
     * Opens the window, unless the player holds a wrench. The one from GregTech has already turned the block through
     * {@link #rotateBlock}, only the wrenches of other mods get here.
     */
    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        ItemStack held = player.getCurrentEquippedItem();
        if (world.isRemote) return true;
        if (!GTUtility.isStackInList(held, GregTechAPI.sWrenchList)) {
            GuiFactories.tileEntity()
                .open(player, x, y, z);
            return true;
        }
        ForgeDirection target = GTUtility.determineWrenchingSide(ForgeDirection.getOrientation(side), hitX, hitY, hitZ);
        if (world.getTileEntity(x, y, z) instanceof TileSteamPowerUnit unit && unit.canTurn(target)
            && GTModHandler.damageOrDechargeItem(held, 1, 1000, player)) {
            unit.setFrontFacing(target);
            GTUtility.sendSoundToPlayers(world, SoundResource.GTCEU_OP_WRENCH, 1.0F, 1.0F, x + 0.5, y + 0.5, z + 0.5);
        }
        return true;
    }

    @Override
    public ForgeDirection[] getValidRotations(World world, int x, int y, int z) {
        return ForgeDirection.VALID_DIRECTIONS.clone();
    }

    /** Turns the vent to this side. */
    @Override
    public boolean rotateBlock(World world, int x, int y, int z, ForgeDirection target) {
        if (!(world.getTileEntity(x, y, z) instanceof TileSteamPowerUnit unit) || !unit.canTurn(target)) {
            return false;
        }
        unit.setFrontFacing(target);
        return true;
    }

    // endregion

    /**
     * Sound and clouds when it vents, with the values of the bronze machines. The server sends it to everyone nearby.
     */
    @Override
    public boolean onBlockEventReceived(World world, int x, int y, int z, int event, int value) {
        if (event != EVENT_VENTING) return super.onBlockEventReceived(world, x, y, z, event, value);
        if (world.isRemote) {
            ForgeDirection vent = ForgeDirection.getOrientation(value);
            GTUtility.doSoundAtClient(SoundResource.RANDOM_FIZZ, 5, 1.0F, x + 0.5, y + 0.5, z + 0.5);
            for (int i = 0; i < CLOUDS; i++) {
                world.spawnParticle(
                    "cloud",
                    x + world.rand.nextFloat(),
                    y + world.rand.nextFloat(),
                    z + world.rand.nextFloat(),
                    vent.offsetX / 5.0,
                    vent.offsetY / 5.0,
                    vent.offsetZ / 5.0);
            }
        }
        return true;
    }
}
