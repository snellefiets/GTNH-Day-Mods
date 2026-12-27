package com.snellefiets.daydiningtable;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

import com.snellefiets.daydiningtable.client.TableModel;
import com.snellefiets.daydiningtable.client.TableWindow;
import com.snellefiets.daydiningtable.network.MealStatus;
import com.snellefiets.daydiningtable.table.TileDiningTable;
import com.snellefiets.daydiningtable.window.TableContainer;

import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/**
 * Runs on the client only: model and window. Classes from net.minecraft.client may only be used from here, they do not
 * exist on a server.
 */
public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        TableModel.register();
    }

    @Override
    public Object createWindow(EntityPlayer player, TileDiningTable table) {
        return new TableWindow(new TableContainer(player, table));
    }

    @Override
    public void receive(MealStatus status) {
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player != null && player.openContainer instanceof TableContainer container
            && container.windowId == status.windowId) {
            container.status = status;
        }
    }
}
