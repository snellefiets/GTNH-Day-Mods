package com.snellefiets.daywaterflows.waila;

import java.util.List;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.snellefiets.daywaterflows.pipe.PipeEndReport;
import com.snellefiets.daywaterflows.pipe.TilePipeEnd;

import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import mcp.mobius.waila.api.IWailaDataProvider;
import mcp.mobius.waila.api.IWailaRegistrar;

/** What intake or outlet is doing right now when you look at it. Only loaded if WAILA is there. */
public class PipeEndWaila implements IWailaDataProvider {

    /** Called by WAILA, registered in the CommonProxy. */
    public static void register(IWailaRegistrar waila) {
        PipeEndWaila provider = new PipeEndWaila();
        waila.registerBodyProvider(provider, TilePipeEnd.class);
        waila.registerNBTProvider(provider, TilePipeEnd.class);
    }

    /** Runs on the server as long as someone is looking. */
    @Override
    public NBTTagCompound getNBTData(EntityPlayerMP player, TileEntity tile, NBTTagCompound nbt, World world, int x,
        int y, int z) {
        if (tile instanceof TilePipeEnd pipeEnd) {
            pipeEnd.report()
                .write(nbt);
        }
        return nbt;
    }

    @Override
    public List<String> getWailaBody(ItemStack stack, List<String> lines, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        NBTTagCompound nbt = accessor.getNBTData();
        PipeEndReport report = nbt == null ? null : PipeEndReport.read(nbt);
        if (report != null) {
            lines.add(
                report.line()
                    .getFormattedText());
        }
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
