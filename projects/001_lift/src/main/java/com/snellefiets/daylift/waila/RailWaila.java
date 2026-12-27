package com.snellefiets.daylift.waila;

import java.util.List;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;

import com.snellefiets.daylift.rail.TileGuideRailWithButton;
import com.snellefiets.daylift.structure.Finding;
import com.snellefiets.daylift.structure.StructureReport;

import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import mcp.mobius.waila.api.IWailaDataProvider;
import mcp.mobius.waila.api.IWailaRegistrar;

/** What the lift is missing, when looking at a rail with a button. Only loaded if WAILA is there. */
public class RailWaila implements IWailaDataProvider {

    private static final String REPORT = "dayliftReport";

    /** Called by WAILA, registered in the CommonProxy. */
    public static void register(IWailaRegistrar waila) {
        RailWaila provider = new RailWaila();
        waila.registerBodyProvider(provider, TileGuideRailWithButton.class);
        waila.registerNBTProvider(provider, TileGuideRailWithButton.class);
    }

    /** Runs on the server while somebody is looking at the button. */
    @Override
    public NBTTagCompound getNBTData(EntityPlayerMP player, TileEntity tile, NBTTagCompound nbt, World world, int x,
        int y, int z) {
        if (!(tile instanceof TileGuideRailWithButton button)) return nbt;
        button.refreshReport();
        StructureReport report = button.report();
        if (report == null) return nbt;
        NBTTagList list = new NBTTagList();
        for (StructureReport.Line line : report.lines()) list.appendTag(new NBTTagIntArray(line.packed()));
        nbt.setTag(REPORT, list);
        return nbt;
    }

    @Override
    public List<String> getWailaBody(ItemStack stack, List<String> lines, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        NBTTagCompound nbt = accessor.getNBTData();
        // Missing until the server has answered
        if (nbt == null || !nbt.hasKey(REPORT)) return lines;
        NBTTagList list = nbt.getTagList(REPORT, Constants.NBT.TAG_INT_ARRAY);
        for (int i = 0; i < list.tagCount(); i++) {
            StructureReport.Line line = StructureReport.Line.unpacked(list.func_150306_c(i));
            lines.add(
                color(line.finding) + StatCollector.translateToLocalFormatted(line.finding.langKey(), line.values()));
        }
        return lines;
    }

    private static EnumChatFormatting color(Finding finding) {
        return switch (finding) {
            case READY -> EnumChatFormatting.GREEN;
            case LENGTH -> EnumChatFormatting.GRAY;
            default -> EnumChatFormatting.RED;
        };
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
