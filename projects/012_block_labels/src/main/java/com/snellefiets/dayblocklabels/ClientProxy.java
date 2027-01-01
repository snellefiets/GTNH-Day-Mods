package com.snellefiets.dayblocklabels;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.common.MinecraftForge;

import com.snellefiets.dayblocklabels.client.InscriptionHologram;
import com.snellefiets.dayblocklabels.client.LabelRenderer;
import com.snellefiets.dayblocklabels.client.LabelWindow;
import com.snellefiets.dayblocklabels.client.LineClicks;
import com.snellefiets.dayblocklabels.client.NeiDragHandler;
import com.snellefiets.dayblocklabels.label.TileLabel;
import com.snellefiets.dayblocklabels.window.LabelContainer;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.event.FMLInitializationEvent;

/**
 * Runs only on the client: drawing, window and the click message. Classes from net.minecraft.client may only be used
 * from here, they do not exist on a server.
 */
public class ClientProxy extends CommonProxy {

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        ClientRegistry.bindTileEntitySpecialRenderer(TileLabel.class, new LabelRenderer());
        MinecraftForge.EVENT_BUS.register(new LineClicks());
        if (Loader.isModLoaded("NotEnoughItems")) NeiDragHandler.register();
        if (Loader.isModLoaded("holoinventory")) MinecraftForge.EVENT_BUS.register(new InscriptionHologram());
    }

    /** The same message Minecraft sends with every right click on a block. */
    @Override
    public void sendClick(int x, int y, int z, int side, ItemStack stack, float hitX, float hitY, float hitZ) {
        Minecraft.getMinecraft()
            .getNetHandler()
            .addToSendQueue(new C08PacketPlayerBlockPlacement(x, y, z, side, stack, hitX, hitY, hitZ));
    }

    @Override
    public MovingObjectPosition aimedAt() {
        return Minecraft.getMinecraft().objectMouseOver;
    }

    @Override
    public Object window(LabelContainer container) {
        return new LabelWindow(container);
    }
}
