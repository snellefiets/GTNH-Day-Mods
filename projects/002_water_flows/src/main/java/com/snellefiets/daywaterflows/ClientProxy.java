package com.snellefiets.daywaterflows;

import net.minecraft.client.Minecraft;
import net.minecraft.world.World;

import com.snellefiets.daylib.api.client.ItemLabel;
import com.snellefiets.daywaterflows.client.PipeEndModel;
import com.snellefiets.daywaterflows.client.WorldFlowPrompt;
import com.snellefiets.daywaterflows.flow.LiquidFlow;
import com.snellefiets.daywaterflows.mop.ItemMopBucket;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

/**
 * Runs only on the client: renderers, keys, GUIs. Classes from net.minecraft.client may only be used from here, on a
 * server they do not exist.
 */
public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        PipeEndModel.register();
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        ItemLabel.register(DayWaterFlowsItems.mopBucket, ItemMopBucket::label, ItemMopBucket::isFull);
        registerOnBothBuses(new WorldFlowPrompt());
    }

    @Override
    public boolean isClientWhereItFlows() {
        World world = Minecraft.getMinecraft().theWorld;
        return world != null && LiquidFlow.isHere(world);
    }
}
