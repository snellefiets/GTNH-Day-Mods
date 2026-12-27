package com.snellefiets.daylib.powerunit;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;

import com.cleanroommc.modularui.api.IGuiHolder;
import com.cleanroommc.modularui.factory.PosGuiData;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.screen.ModularScreen;
import com.cleanroommc.modularui.screen.UISettings;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.snellefiets.daylib.DayLib;
import com.snellefiets.daylib.DayLibConfig;
import com.snellefiets.daylib.api.IPowerUnit;
import com.snellefiets.daylib.api.IdleReason;
import com.snellefiets.daylib.api.PowerUnitTier;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.enums.Materials;
import gregtech.api.interfaces.tileentity.ITurnable;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTUtility;

/**
 * Tank and answers of the Steam Power Unit. It has no tick: it only works when steam arrives or a device asks.
 */
public class TileSteamPowerUnit extends TileEntity
    implements IFluidHandler, IPowerUnit, ITurnable, IGuiHolder<PosGuiData> {

    private static final FluidTankInfo[] NO_TANK = {};

    private final SteamTank tank = new SteamTank(() -> DayLibConfig.tankLiters, () -> DayLibConfig.ventLiters);
    /** Null until someone has set the sides. The rule for the projector applies then. */
    private PowerUnitSides sides;
    private boolean unloaded;

    // region Taking in steam

    /** Does this side take steam? All but the vent do, so no pipe connects there. */
    private boolean isInlet(ForgeDirection side) {
        return side != ForgeDirection.UNKNOWN && side != vent();
    }

    @Override
    public boolean canFill(ForgeDirection side, Fluid fluid) {
        return fluid != null && isInlet(side) && GTModHandler.isAnySteam(new FluidStack(fluid, 1));
    }

    @Override
    public int fill(ForgeDirection side, FluidStack inflow, boolean doIt) {
        if (inflow == null || !canFill(side, inflow.getFluid())) return 0;
        int amount = tank.roomFor(inflow.amount);
        if (amount > 0 && doIt) {
            tank.add(amount);
            markForSaving();
        }
        return amount;
    }

    @Override
    public FluidTankInfo[] getTankInfo(ForgeDirection side) {
        if (!isInlet(side)) return NO_TANK;
        FluidStack contents = steam() > 0 ? Materials.Steam.getGas(steam()) : null;
        return new FluidTankInfo[] { new FluidTankInfo(contents, tank.capacity()) };
    }

    // Nothing ever comes out through pipes
    @Override
    public boolean canDrain(ForgeDirection side, Fluid fluid) {
        return false;
    }

    @Override
    public FluidStack drain(ForgeDirection side, FluidStack wanted, boolean doIt) {
        return null;
    }

    @Override
    public FluidStack drain(ForgeDirection side, int max, boolean doIt) {
        return null;
    }

    // endregion
    // region Answers for devices

    @Override
    public long availableEU() {
        return idleReason() == IdleReason.NONE ? tank.availableEU() : 0;
    }

    @Override
    public boolean drawEU(long amount) {
        if (amount < 0 || amount > availableEU()) return false;
        tank.draw(amount);
        markForSaving();
        if (tank.isHissDue()) {
            tank.hiss();
            releaseSteam();
        }
        return true;
    }

    @Override
    public PowerUnitTier tier() {
        return PowerUnitTier.STEAM;
    }

    @Override
    public IdleReason idleReason() {
        if (!isPresent()) return IdleReason.EMPTY;
        if (hasRedstone()) return IdleReason.REDSTONE;
        if (isVentBlocked()) return IdleReason.VENT_BLOCKED;
        return tank.availableEU() == 0 ? IdleReason.EMPTY : IdleReason.NONE;
    }

    /** The side it was placed against. */
    public ForgeDirection mountSide() {
        return BlockSteamPowerUnit.mountSide(getBlockMetadata());
    }

    @Override
    public ChunkCoordinates ventPos() {
        ForgeDirection vent = vent();
        return new ChunkCoordinates(xCoord + vent.offsetX, yCoord + vent.offsetY, zCoord + vent.offsetZ);
    }

    // endregion
    // region Vent and pressure gauge

    private PowerUnitSides sides() {
        if (sides == null) sides = PowerUnitSides.whenPlaced(mountSide(), ForgeDirection.NORTH);
        return sides;
    }

    public ForgeDirection vent() {
        return sides().vent;
    }

    public ForgeDirection gauge() {
        return sides().gauge;
    }

    /** @param player the horizontal side the player is standing on */
    void placedBy(ForgeDirection player) {
        setSides(PowerUnitSides.whenPlaced(mountSide(), player));
    }

    private void setSides(PowerUnitSides changed) {
        sides = changed;
        worldObj.markTileEntityChunkModified(xCoord, yCoord, zCoord, this);
        worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
        // Makes pipes check again where they connect
        worldObj.notifyBlocksOfNeighborChange(xCoord, yCoord, zCoord, getBlockType());
    }

    /** Free means: you could walk through the block in front. Whatever is not loaded counts as free. */
    public boolean isVentBlocked() {
        ChunkCoordinates pos = ventPos();
        return worldObj.blockExists(pos.posX, pos.posY, pos.posZ)
            && GTUtility.hasBlockHitBox(worldObj, pos.posX, pos.posY, pos.posZ);
    }

    /** It hisses and scalds whoever stands right in front of the vent. GregTech decides who is protected. */
    private void releaseSteam() {
        ChunkCoordinates pos = ventPos();
        AxisAlignedBB inFront = AxisAlignedBB
            .getBoundingBox(pos.posX, pos.posY, pos.posZ, pos.posX + 1, pos.posY + 1, pos.posZ + 1);
        for (EntityLivingBase entity : worldObj.getEntitiesWithinAABB(EntityLivingBase.class, inFront)) {
            GTUtility.applyHeatDamage(entity, (float) DayLibConfig.ventDamage);
        }
        worldObj
            .addBlockEvent(xCoord, yCoord, zCoord, getBlockType(), BlockSteamPowerUnit.EVENT_VENTING, vent().ordinal());
    }

    // ITurnable tells GregTech to draw its grid while the player holds a wrench
    @Override
    public ForgeDirection getFrontFacing() {
        return vent();
    }

    @Override
    public void setFrontFacing(ForgeDirection target) {
        setSides(sides().turned(target));
    }

    @Override
    public ForgeDirection getBackFacing() {
        return vent().getOpposite();
    }

    @Override
    public boolean isValidFacing(ForgeDirection target) {
        return target != ForgeDirection.UNKNOWN;
    }

    // endregion

    /**
     * False once the block is gone or its chunk is unloaded. A device may still hold on to it.
     */
    private boolean isPresent() {
        return !unloaded && !isInvalid() && worldObj != null;
    }

    public boolean hasRedstone() {
        return worldObj.isBlockIndirectlyGettingPowered(xCoord, yCoord, zCoord);
    }

    /** In L. */
    public int steam() {
        return tank.steam();
    }

    private void markForSaving() {
        worldObj.markTileEntityChunkModified(xCoord, yCoord, zCoord, this);
    }

    @Override
    public ModularPanel buildUI(PosGuiData data, PanelSyncManager sync, UISettings settings) {
        return PowerUnitWindow.build(this, sync);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ModularScreen createScreen(PosGuiData data, ModularPanel panel) {
        return new ModularScreen(DayLib.MOD_ID, panel);
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        tank.readFromNBT(nbt);
        sides = PowerUnitSides.readFromNBT(nbt);
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        tank.writeToNBT(nbt);
        sides().writeToNBT(nbt);
    }

    /** The client only needs the sides, to draw them. The window and WAILA fetch the steam level themselves. */
    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound nbt = new NBTTagCompound();
        sides().writeToNBT(nbt);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, nbt);
    }

    @Override
    public void onDataPacket(NetworkManager network, S35PacketUpdateTileEntity packet) {
        sides = PowerUnitSides.readFromNBT(packet.func_148857_g());
        worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    @Override
    public void validate() {
        super.validate();
        unloaded = false;
    }

    @Override
    public void onChunkUnload() {
        super.onChunkUnload();
        unloaded = true;
    }

    @Override
    public boolean canUpdate() {
        return false;
    }
}
