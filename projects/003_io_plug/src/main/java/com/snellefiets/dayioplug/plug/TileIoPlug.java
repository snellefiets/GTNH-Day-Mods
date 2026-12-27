package com.snellefiets.dayioplug.plug;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.cleanroommc.modularui.api.IGuiHolder;
import com.cleanroommc.modularui.factory.PosGuiData;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.screen.ModularScreen;
import com.cleanroommc.modularui.screen.UISettings;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.snellefiets.dayioplug.DayIoPlug;
import com.snellefiets.dayioplug.DayIoPlugConfig;
import com.snellefiets.dayioplug.device.Content;
import com.snellefiets.dayioplug.device.Device;
import com.snellefiets.dayioplug.device.DeviceFinder;
import com.snellefiets.dayioplug.device.FurnaceDevice;
import com.snellefiets.dayioplug.device.FurnaceFinder;
import com.snellefiets.dayioplug.device.Mode;
import com.snellefiets.dayioplug.pipe.FluidOutput;
import com.snellefiets.dayioplug.pipe.ItemOutput;
import com.snellefiets.dayioplug.pipe.PipeGuard;
import com.snellefiets.dayioplug.window.PlugWindow;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.interfaces.tileentity.IMachineBlockUpdateable;
import gregtech.api.interfaces.tileentity.ITurnable;

/** The IO-Plug in the world: finds its device, remembers the settings and pushes into the pipe when set to Output. */
public class TileIoPlug extends Passage implements IGuiHolder<PosGuiData>, IMachineBlockUpdateable, ITurnable {

    private static final String NBT_MACHINE = "Maschine";

    /** After this many ticks at the latest the plug checks device and pipes. */
    private static final int CHECK_TICKS = 20;

    /** null = never turned, then the machine is opposite the hole. */
    private ForgeDirection machine;

    /** null = none found. */
    private Device device;
    /** It was last searched for in this tick. */
    private long lastSearch = Long.MIN_VALUE;
    /** null = something has changed in the wall. */
    private FurnaceFinder furnaceFinder;
    private volatile boolean wallChanged;

    private int ticksUntilCheck;
    private boolean errorReported;

    // region Device

    @Override
    public Device device() {
        if (wallChanged) {
            wallChanged = false;
            furnaceFinder = null;
            forget();
        }
        if (device != null && device.isStillThere()) return device;
        long now = worldObj.getTotalWorldTime();
        device = lastSearch == now ? null : find();
        lastSearch = now;
        if (device != null && !settings.matches(device)) checkSoon();
        return device;
    }

    /** Search again the next time, even in this tick. */
    private void forget() {
        device = null;
        lastSearch = Long.MIN_VALUE;
    }

    private Device find() {
        ForgeDirection back = machineSide();
        int x = xCoord + back.offsetX;
        int y = yCoord + back.offsetY;
        int z = zCoord + back.offsetZ;
        // Two plugs back to back would pass every question on to each other
        if (worldObj.blockExists(x, y, z) && worldObj.getTileEntity(x, y, z) instanceof TileIoPlug) return null;
        Device neighbor = DeviceFinder.find(worldObj, x, y, z, settings.type());
        if (neighbor != null) return neighbor;
        List<FurnaceDevice> furnaces = furnaces();
        int number = number(furnaces);
        return number > 0 && furnaces.get(number - 1)
            .isStillThere() ? furnaces.get(number - 1) : null;
    }

    /** The furnaces whose wall contains the brick behind the plug. */
    private List<FurnaceDevice> furnaces() {
        if (furnaceFinder == null) {
            furnaceFinder = new FurnaceFinder(worldObj, xCoord, yCoord, zCoord, machineSide());
        }
        return furnaceFinder.furnaces();
    }

    /** The number of the remembered furnace from 1, 0 = it is no longer there. A new plug takes the first one. */
    private int number(List<FurnaceDevice> furnaces) {
        if (settings.furnace() == null) return furnaces.isEmpty() ? 0 : 1;
        for (int i = 0; i < furnaces.size(); i++) {
            int[] position = furnaces.get(i)
                .furnacePosition();
            if (Arrays.equals(position, settings.furnace())) return i + 1;
        }
        return 0;
    }

    /**
     * The furnaces the player can choose between. Empty if the brick only belongs to the plug's own furnace. If the
     * remembered one is gone, even a single one can be chosen, otherwise nobody could get away from the old one.
     */
    public List<FurnaceDevice> furnaceChoice() {
        List<FurnaceDevice> furnaces = furnaces();
        return furnaces.size() == 1 && number(furnaces) == 1 ? Collections.emptyList() : furnaces;
    }

    /** The number in the choice from 1, 0 = the remembered furnace is no longer there. */
    public int furnaceNumber() {
        return number(furnaces());
    }

    /** GregTech reports every brick that is placed or removed, and it does so from a thread of its own. */
    @Override
    public void onMachineBlockUpdate() {
        wallChanged = true;
    }

    /** The plug is not a wall, the report ends here. */
    @Override
    public boolean isMachineBlockUpdateRecursive() {
        return false;
    }

    // endregion
    // region Sides

    /** The machine is on this side. */
    public ForgeDirection machineSide() {
        return machine == null ? hole().getOpposite() : machine;
    }

    // ITurnable: this tells GregTech to draw its grid while the wrench is held
    @Override
    public ForgeDirection getFrontFacing() {
        return hole();
    }

    /** Turns the hole. The machine and all settings stay. */
    @Override
    public void setFrontFacing(ForgeDirection target) {
        PipeGuard.disconnectAtHole(this);
        machine = machineSide();
        worldObj.setBlockMetadataWithNotify(xCoord, yCoord, zCoord, target.ordinal(), 3);
        changed();
        PipeGuard.connect(this);
    }

    @Override
    public ForgeDirection getBackFacing() {
        return machineSide();
    }

    @Override
    public boolean isValidFacing(ForgeDirection target) {
        return target != ForgeDirection.UNKNOWN && target != machineSide();
    }

    /** Without this the client throws the tile entity away when turning. */
    @Override
    public boolean shouldRefresh(Block before, Block after, int metaBefore, int metaAfter, World world, int x, int y,
        int z) {
        return before != after;
    }

    /** The client only needs the machine side, for the picture. It knows the hole from the metadata. */
    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound nbt = new NBTTagCompound();
        writeMachine(nbt);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, nbt);
    }

    @Override
    public void onDataPacket(NetworkManager network, S35PacketUpdateTileEntity packet) {
        readMachine(packet.func_148857_g());
        worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    /** The entry is missing on every plug that was never turned, and on all from 0.1. */
    private void readMachine(NBTTagCompound nbt) {
        machine = nbt.hasKey(NBT_MACHINE) ? ForgeDirection.getOrientation(nbt.getByte(NBT_MACHINE)) : null;
    }

    private void writeMachine(NBTTagCompound nbt) {
        if (machine != null) nbt.setByte(NBT_MACHINE, (byte) machine.ordinal());
    }

    // endregion
    // region Ticking

    @Override
    void checkSoon() {
        ticksUntilCheck = 0;
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote) return;
        if (--ticksUntilCheck <= 0) {
            ticksUntilCheck = CHECK_TICKS;
            check();
        }
        if (settings.mode() == Mode.OUTPUT && isDue(DayIoPlugConfig.Transport.outputTicks)) pushOutput();
    }

    private void check() {
        Device found = device();
        if (found != null && !settings.matches(found) && settings.adapt(found)) changed();
        PipeGuard.disconnect(this);
    }

    /** At a different time depending on the position, so that not all plugs work in the same tick. */
    private boolean isDue(int interval) {
        int offset = xCoord + 7 * yCoord + 13 * zCoord;
        return Math.floorMod(worldObj.getTotalWorldTime() + offset, (long) interval) == 0;
    }

    /** If a foreign device crashes here, it should not take the whole world down on every start. */
    private void pushOutput() {
        try {
            if (settings.content() == Content.FLUID) FluidOutput.push(this);
            else ItemOutput.push(this);
        } catch (RuntimeException | LinkageError | StackOverflowError error) {
            if (!errorReported) {
                DayIoPlug.LOG.error("IO-Plug at {}, {}, {}, device {}", xCoord, yCoord, zCoord, settings.type(), error);
            }
            errorReported = true;
        }
    }

    // endregion
    // region Settings

    public PlugSettings settings() {
        return settings;
    }

    public void chooseContent(Content content) {
        Content before = settings.content();
        choose(found -> settings.chooseContent(found, content));
        if (settings.content() != before) PipeGuard.connect(this);
    }

    public void chooseMode(Mode mode) {
        choose(found -> settings.chooseMode(found, mode));
    }

    public void chooseNumber(int number) {
        choose(found -> settings.chooseNumber(found, number));
    }

    public void chooseAll() {
        choose(settings::chooseAll);
    }

    public void chooseFurnace(int number) {
        List<FurnaceDevice> furnaces = furnaces();
        if (number < 1 || number > furnaces.size()) return;
        settings.chooseFurnace(furnaces.get(number - 1));
        forget();
        checkSoon();
        changed();
    }

    /** What the device does not have changes nothing. */
    private void choose(Predicate<Device> choice) {
        Device found = device();
        if (found != null && choice.test(found)) changed();
    }

    /** Save, and the pipes check again whether they still fit. */
    private void changed() {
        save();
        worldObj.notifyBlocksOfNeighborChange(xCoord, yCoord, zCoord, getBlockType());
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        settings.read(nbt);
        readMachine(nbt);
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        settings.write(nbt);
        writeMachine(nbt);
    }

    // endregion
    // region Window

    @Override
    public ModularPanel buildUI(PosGuiData data, PanelSyncManager sync, UISettings uiSettings) {
        return PlugWindow.build(this, data.getPlayer(), sync);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ModularScreen createScreen(PosGuiData data, ModularPanel panel) {
        return new ModularScreen(DayIoPlug.MOD_ID, panel);
    }

    // endregion
}
