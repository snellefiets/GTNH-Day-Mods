package com.snellefiets.dayioplug.pipe;

import net.minecraftforge.common.util.ForgeDirection;

import com.gtnewhorizon.gtnhlib.item.ItemTransfer;
import com.snellefiets.dayioplug.DayIoPlugConfig;
import com.snellefiets.dayioplug.plug.TileIoPlug;

import gregtech.api.metatileentity.implementations.MTEItemPipe;

/** Pipes from GregTech do not fetch anything, so the plug pushes into them. All others help themselves. */
public final class ItemOutput {

    private ItemOutput() {}

    /** At most one stack. What the pipe does not take stays in the device. */
    public static void push(TileIoPlug plug) {
        ForgeDirection hole = plug.hole();
        MTEItemPipe pipe = PipeGuard.itemPipe(plug, hole);
        if (pipe == null || !pipe.isConnectedAtSide(hole.getOpposite())) return;
        ItemTransfer transfer = new ItemTransfer();
        transfer.push(plug, hole, pipe.getBaseMetaTileEntity());
        transfer.setMaxItemsPerTransfer(DayIoPlugConfig.Transport.outputItems);
        transfer.transfer();
    }
}
