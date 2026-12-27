package com.snellefiets.daylift;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;
import com.snellefiets.daylift.buildguide.LiftBuildGuide;
import com.snellefiets.daylift.network.LiftNetwork;
import com.snellefiets.daylift.network.RidePacket;
import com.snellefiets.daylift.platform.ChunkTickets;
import com.snellefiets.daylift.platform.Dismount;
import com.snellefiets.daylift.track.TrackMap;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLInterModComms;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Runs on client and server. */
public class CommonProxy {

    /** Read the config, then register blocks, items and tile entities. */
    public void preInit(FMLPreInitializationEvent event) {
        DayLift.LOG.info("{} {}", DayLift.MOD_NAME, Tags.VERSION);
        ConfigurationManager.registerConfig(DayLiftConfig.Column.class);
        ConfigurationManager.registerConfig(DayLiftConfig.Ride.class);
        DayLiftBlocks.register();
        WorldMigration.register();
        DayLiftItems.register();
        DayLiftEntities.register();
    }

    /** Packets, build guide for the projector and event handlers. */
    public void init(FMLInitializationEvent event) {
        LiftNetwork.register();
        LiftBuildGuide.register();
        FMLCommonHandler.instance()
            .bus()
            .register(new Dismount());
        MinecraftForge.EVENT_BUS.register(new TrackMap.Events());
        MinecraftForge.EVENT_BUS.register(new RidePacket.Watchers());
        ChunkTickets.register();
        if (Loader.isModLoaded("Waila")) {
            FMLInterModComms.sendMessage("Waila", "register", "com.snellefiets.daylift.waila.RailWaila.register");
        }
    }

    /** Recipes and the migration of old worlds. From here on the items and materials of the other mods are known. */
    public void postInit(FMLPostInitializationEvent event) {
        DayLiftRecipes.register();
        WorldMigration.migrate();
    }

    /** The world that the player at this computer sees. Only exists on the client. */
    public World clientWorld() {
        throw new IllegalStateException("Only on the client");
    }

    /** The player at this computer. Only exists on the client. */
    public EntityPlayer clientPlayer() {
        throw new IllegalStateException("Only on the client");
    }

    /** A picture from textures/blocks. Only exists on the client. */
    @SideOnly(Side.CLIENT)
    public IIcon sprite(String name) {
        throw new IllegalStateException("Only on the client");
    }

    /** The tooltip of a part. Only exists on the client. */
    public void showBuildingRules(String part, List<String> lines) {
        throw new IllegalStateException("Only on the client");
    }
}
