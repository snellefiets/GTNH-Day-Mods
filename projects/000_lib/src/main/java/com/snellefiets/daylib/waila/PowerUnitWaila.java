package com.snellefiets.daylib.waila;

import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;

import java.util.List;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.snellefiets.daylib.DayLibConfig;
import com.snellefiets.daylib.powerunit.TileSteamPowerUnit;

import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import mcp.mobius.waila.api.IWailaDataProvider;
import mcp.mobius.waila.api.IWailaRegistrar;

/** Steam level and state while looking at it, the same values as in the window. Only loaded if WAILA is present. */
public class PowerUnitWaila implements IWailaDataProvider {

    // Names of our own: until the server answers, the client gets the saved entries of the unit here
    private static final String LEVEL = "daylibLevel";
    private static final String TANK = "daylibTank";
    private static final String REDSTONE = "daylibRedstone";
    private static final String BLOCKED = "daylibBlocked";

    /** Called by WAILA, registered in CommonProxy. */
    public static void register(IWailaRegistrar waila) {
        PowerUnitWaila provider = new PowerUnitWaila();
        waila.registerBodyProvider(provider, TileSteamPowerUnit.class);
        waila.registerNBTProvider(provider, TileSteamPowerUnit.class);
    }

    /** Runs on the server while someone looks at the unit. */
    @Override
    public NBTTagCompound getNBTData(EntityPlayerMP player, TileEntity tile, NBTTagCompound nbt, World world, int x,
        int y, int z) {
        if (tile instanceof TileSteamPowerUnit unit) {
            nbt.setInteger(LEVEL, unit.steam());
            nbt.setInteger(TANK, DayLibConfig.tankLiters);
            nbt.setBoolean(REDSTONE, unit.hasRedstone());
            nbt.setBoolean(BLOCKED, unit.isVentBlocked());
        }
        return nbt;
    }

    @Override
    public List<String> getWailaBody(ItemStack stack, List<String> lines, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        NBTTagCompound nbt = accessor.getNBTData();
        if (nbt == null || !nbt.hasKey(LEVEL)) return lines;
        lines.add(
            StatCollector.translateToLocalFormatted(
                "daylib.powerunit.steam",
                formatNumber(nbt.getInteger(LEVEL)),
                formatNumber(nbt.getInteger(TANK))));
        boolean redstone = nbt.getBoolean(REDSTONE);
        boolean blocked = nbt.getBoolean(BLOCKED);
        if (redstone) lines.add(StatCollector.translateToLocal("daylib.powerunit.off_redstone"));
        if (blocked) {
            lines.add(EnumChatFormatting.RED + StatCollector.translateToLocal("daylib.powerunit.vent_blocked"));
        }
        if (!redstone && !blocked) lines.add(StatCollector.translateToLocal("daylib.powerunit.on"));
        return lines;
    }

    @Override
    public ItemStack getWailaStack(IWailaDataAccessor accessor, IWailaConfigHandler config) {
        return null;
    }

    @Override
    public List<String> getWailaHead(ItemStack stack, List<String> lines, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        return lines;
    }

    @Override
    public List<String> getWailaTail(ItemStack stack, List<String> lines, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        return lines;
    }
}
