package com.snellefiets.daycreatures.goose;

import java.util.Random;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import com.snellefiets.daycreatures.DayCreatures;
import com.snellefiets.daycreatures.WildGooseConfig;
import com.snellefiets.daycreatures.compat.LocalRain;
import com.snellefiets.daycreatures.tree.WorldLook;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

/** Lets a flock pass over somebody every few days. */
public final class WildGeese {

    private static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(DayCreatures.MOD_ID);
    /** Whoever is this close sees them too, in blocks. */
    private static final double SEEN_FROM = 300;

    private final FlockTimer timer = new FlockTimer(new Random());

    private WildGeese() {}

    public static void register() {
        CHANNEL.registerMessage(FlockMessage.Handler.class, FlockMessage.class, 0, Side.CLIENT);
        FMLCommonHandler.instance()
            .bus()
            .register(new WildGeese());
    }

    @SubscribeEvent
    public void onTick(TickEvent.WorldTickEvent event) {
        World world = event.world;
        if (event.phase != TickEvent.Phase.END || world.isRemote || world.provider.dimensionId != 0) return;
        if (world.playerEntities.isEmpty()) return;
        EntityPlayer player = (EntityPlayer) world.playerEntities.get(world.rand.nextInt(world.playerEntities.size()));
        boolean canFly = world.isDaytime() && !LocalRain.isFallingOn(player);
        if (!timer.tick(WildGooseConfig.daysBetweenFlocks, canFly)) return;
        passOver(world, new double[] { player.posX, player.posY, player.posZ });
    }

    /**
     * Right now, no matter what time it is.
     *
     * @param point x, y and z
     * @return whether there is room for them in the sky
     */
    public static boolean passOver(World world, double[] point) {
        FlockRoute route = FlockRoute.over(new WorldLook(world), point, world.rand);
        if (route == null) return false;
        NetworkRegistry.TargetPoint around = new NetworkRegistry.TargetPoint(
            world.provider.dimensionId,
            point[0],
            point[1],
            point[2],
            SEEN_FROM);
        CHANNEL.sendToAllAround(new FlockMessage(route), around);
        return true;
    }
}
