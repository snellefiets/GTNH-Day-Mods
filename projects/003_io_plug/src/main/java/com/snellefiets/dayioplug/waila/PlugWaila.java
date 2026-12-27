package com.snellefiets.dayioplug.waila;

import java.util.List;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.snellefiets.dayioplug.device.Content;
import com.snellefiets.dayioplug.device.Mode;
import com.snellefiets.dayioplug.plug.PlugSettings;
import com.snellefiets.dayioplug.plug.TileIoPlug;

import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import mcp.mobius.waila.api.IWailaDataProvider;
import mcp.mobius.waila.api.IWailaRegistrar;

/** The settings while looking at it, the same as in the window. Only loaded if WAILA is present. */
public class PlugWaila implements IWailaDataProvider {

    // Names of our own: until the server answers, the client gets the saved entries of the plug here
    private static final String FLUID = "dayioplugFluid";
    private static final String OUTPUT = "dayioplugOutput";
    private static final String NUMBER = "dayioplugNumber";
    private static final String ALL = "dayioplugAll";
    private static final String FURNACE = "dayioplugFurnace";

    /** Called by WAILA, registered in CommonProxy. */
    public static void register(IWailaRegistrar waila) {
        PlugWaila provider = new PlugWaila();
        waila.registerBodyProvider(provider, TileIoPlug.class);
        waila.registerNBTProvider(provider, TileIoPlug.class);
    }

    /** Runs on the server while someone looks at the plug. */
    @Override
    public NBTTagCompound getNBTData(EntityPlayerMP player, TileEntity tile, NBTTagCompound nbt, World world, int x,
        int y, int z) {
        if (tile instanceof TileIoPlug plug) {
            PlugSettings settings = plug.settings();
            nbt.setBoolean(FLUID, settings.content() == Content.FLUID);
            nbt.setBoolean(OUTPUT, settings.mode() == Mode.OUTPUT);
            nbt.setInteger(NUMBER, settings.number(plug.device()));
            nbt.setBoolean(ALL, settings.all());
            nbt.setInteger(
                FURNACE,
                plug.furnaceChoice()
                    .isEmpty() ? 0 : plug.furnaceNumber());
        }
        return nbt;
    }

    @Override
    public List<String> getWailaBody(ItemStack stack, List<String> lines, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        NBTTagCompound nbt = accessor.getNBTData();
        if (nbt == null) return lines;
        boolean all = nbt.getBoolean(ALL);
        // 0 means: nothing set yet
        if (nbt.getInteger(NUMBER) == 0 && !all) return lines;
        boolean fluid = nbt.getBoolean(FLUID);
        boolean output = nbt.getBoolean(OUTPUT);
        String line = StatCollector.translateToLocalFormatted(
            "dayioplug.waila." + lineKey(all, fluid, output),
            StatCollector.translateToLocal("dayioplug.window." + (fluid ? "fluid" : "items")),
            StatCollector.translateToLocal("dayioplug.window." + (output ? "output" : "input")),
            nbt.getInteger(NUMBER));
        int furnace = nbt.getInteger(FURNACE);
        lines.add(
            furnace == 0 ? line : StatCollector.translateToLocalFormatted("dayioplug.waila.furnace", furnace, line));
        return lines;
    }

    private static String lineKey(boolean all, boolean fluid, boolean output) {
        if (all) return "all";
        if (!fluid) return "slot";
        return output ? "tank" : "no_number";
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
