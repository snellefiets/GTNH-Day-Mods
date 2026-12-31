package com.snellefiets.daycreatures.arrive;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.event.world.WorldEvent;

import com.snellefiets.daycreatures.life.AnimalLife;
import com.snellefiets.daycreatures.life.Inhabitant;
import com.snellefiets.daycreatures.life.LedgerData;
import com.snellefiets.daycreatures.life.LifeRunner;
import com.snellefiets.daycreatures.life.LifeTask;
import com.snellefiets.daycreatures.nut.Sprouting;
import com.snellefiets.daycreatures.place.EntityRemains;
import com.snellefiets.daycreatures.place.HomesData;
import com.snellefiets.daycreatures.place.Wildlife;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** What happens in a world apart from the animals themselves: trees, homes, new animals. */
public final class WorldTicker {

    private static final int SECOND = 20;

    private Spawner spawner = new Spawner();
    private LifeRunner runner = new LifeRunner();

    public static void register() {
        WorldTicker ticker = new WorldTicker();
        FMLCommonHandler.instance()
            .bus()
            .register(ticker);
        MinecraftForge.EVENT_BUS.register(ticker);
    }

    @SubscribeEvent
    public void onTick(TickEvent.WorldTickEvent event) {
        World world = event.world;
        if (event.phase != TickEvent.Phase.END || world.isRemote) return;
        if (world.provider.dimensionId == 0) overworld(world, world.getTotalWorldTime());
        Wildlife wildlife = Wildlife.known(world);
        if (wildlife == null) return;
        wildlife.tick();
        if (world.getTotalWorldTime() % SECOND == 0) lonely(world);
    }

    private void overworld(World world, long now) {
        boolean isFullSecond = now % SECOND == 0;
        if (isFullSecond) homes(world);
        spawner.tick(world, Wildlife.of(world), now);
        if (!LifeTask.goesOn(world)) return;
        runner.tick(world);
        if (!isFullSecond) return;
        Returning.tick(world);
        nuts(world);
    }

    private static void nuts(World world) {
        int round = LedgerData.of(world).ledger.round;
        List<double[]> homes = HomesData.of(world)
            .middles();
        Sprouting.tick(world, Wildlife.of(world).look, round, homes);
    }

    /** While a world starts nobody is in it yet, and the animals have to stay. */
    private static void lonely(World world) {
        if (MinecraftServer.getServer()
            .getCurrentPlayerCount() == 0) {
            return;
        }
        for (Object o : world.loadedEntityList) {
            if (!(o instanceof Inhabitant)) continue;
            AnimalLife life = ((Inhabitant) o).life();
            life.leaveIfLonely();
        }
    }

    private static void homes(World world) {
        if (world.playerEntities.isEmpty()) return;
        HomesData data = HomesData.of(world);
        for (Object o : world.playerEntities) {
            EntityPlayer player = (EntityPlayer) o;
            if (!player.isDead) data.second(player.getUniqueID(), player.posX, player.posZ);
        }
    }

    /** Forge calls this before the chunk is saved, so an animal that is remembered now is not saved twice. */
    @SubscribeEvent
    public void onChunkUnload(ChunkEvent.Unload event) {
        if (event.world.isRemote) return;
        for (List<?> layer : event.getChunk().entityLists) layer.forEach(WorldTicker::leavesWithChunk);
    }

    private static void leavesWithChunk(Object entity) {
        if (entity instanceof EntityRemains) ((EntityRemains) entity).leaveWithChunk();
        if (LifeTask.goesOn(((Entity) entity).worldObj)) remember(entity);
    }

    private static void remember(Object entity) {
        if (entity instanceof EntityRemains) ((EntityRemains) entity).goToOthers();
        if (!(entity instanceof Inhabitant) || !((Inhabitant) entity).isWild()) return;
        AnimalLife life = ((Inhabitant) entity).life();
        life.leave();
    }

    @SubscribeEvent
    public void onSave(WorldEvent.Save event) {
        if (!event.world.isRemote && event.world.provider.dimensionId == 0) LedgerData.save(event.world);
    }

    @SubscribeEvent
    public void onUnload(WorldEvent.Unload event) {
        if (event.world.isRemote) return;
        Wildlife.forget(event.world);
        if (event.world.provider.dimensionId != 0) return;
        spawner = new Spawner();
        runner = new LifeRunner();
    }
}
