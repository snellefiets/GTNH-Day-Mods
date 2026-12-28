package com.snellefiets.daylib.player;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import com.snellefiets.daylib.api.Stage;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** Watches what the players own and where they are. Runs only on the server, and only if a mod wants to know. */
public final class ProgressEvents {

    private static final int OVERWORLD = 0;
    private static final int TICKS_PER_SECOND = 20;
    private static final int SECONDS_PER_LOOK = 5;

    private static boolean registered;

    private int ticks;

    private ProgressEvents() {}

    public static void register() {
        if (registered) return;
        registered = true;
        ProgressEvents events = new ProgressEvents();
        MinecraftForge.EVENT_BUS.register(events);
        FMLCommonHandler.instance()
            .bus()
            .register(events);
    }

    /** The Overworld always ticks, no matter where the players are. */
    @SubscribeEvent
    public void onTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.isRemote) return;
        if (event.world.provider.dimensionId != OVERWORLD || ++ticks % TICKS_PER_SECOND != 0) return;
        ProgressData data = null;
        for (Object o : MinecraftServer.getServer()
            .getConfigurationManager().playerEntityList) {
            EntityPlayer player = (EntityPlayer) o;
            if (player.isDead) continue;
            if (data == null) data = ProgressData.of(event.world.mapStorage);
            if (ticks % (TICKS_PER_SECOND * SECONDS_PER_LOOK) == 0) lookThrough(player, data);
            if (player.dimension == OVERWORLD) {
                data.homes(player.getUniqueID())
                    .second(player.posX, player.posZ);
            }
        }
        if (data != null) data.markDirty();
    }

    private static void lookThrough(EntityPlayer player, ProgressData data) {
        Stage best = Stage.STONE;
        for (ItemStack stack : player.inventory.mainInventory) {
            Stage stage = GregTechStages.of(stack);
            if (stage.isAbove(best)) best = stage;
        }
        data.reached(player.getUniqueID(), best);
    }

    @SubscribeEvent
    public void onClick(PlayerInteractEvent event) {
        if (event.world.isRemote || event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK) return;
        Stage stage = GregTechStages.of(event.world.getTileEntity(event.x, event.y, event.z));
        if (stage != Stage.STONE) {
            ProgressData.of(event.world.mapStorage)
                .reached(event.entityPlayer.getUniqueID(), stage);
        }
    }
}
