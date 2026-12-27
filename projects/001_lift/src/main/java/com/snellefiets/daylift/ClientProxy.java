package com.snellefiets.daylift;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

import com.snellefiets.daylift.client.BuildingRules;
import com.snellefiets.daylift.client.HiddenItems;
import com.snellefiets.daylift.client.PlatformControls;
import com.snellefiets.daylift.client.RailModels;
import com.snellefiets.daylift.client.RenderPlatform;
import com.snellefiets.daylift.client.WrenchGrid;
import com.snellefiets.daylift.platform.EntityPlatform;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Only runs on the client: renderers, keys and pictures. Classes from net.minecraft.client may only be used from here,
 * a
 * server does not have them.
 */
public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        RailModels.register();
        RenderingRegistry.registerEntityRenderingHandler(EntityPlatform.class, new RenderPlatform());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        FMLCommonHandler.instance()
            .bus()
            .register(new PlatformControls());
        MinecraftForge.EVENT_BUS.register(new WrenchGrid());
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        super.postInit(event);
        if (Loader.isModLoaded("NotEnoughItems")) {
            HiddenItems.hide(WorldMigration.horizontal);
            HiddenItems.hide(WorldMigration.horizontalWithButton);
        }
    }

    @Override
    public World clientWorld() {
        return Minecraft.getMinecraft().theWorld;
    }

    @Override
    public EntityPlayer clientPlayer() {
        return Minecraft.getMinecraft().thePlayer;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon sprite(String name) {
        return RailModels.sprite(name);
    }

    @Override
    public void showBuildingRules(String part, List<String> lines) {
        BuildingRules.show(part, lines);
    }
}
