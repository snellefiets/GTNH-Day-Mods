package com.snellefiets.daylib.glass.client;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ChunkCoordinates;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import com.snellefiets.daylib.glass.Inspectors;
import com.snellefiets.daylib.glass.ItemInspectionGlass;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * A right-click through the glass opens the report and does nothing else. The server never hears of it. It has to come
 * before Hunger Overhaul, which harvests ripe crops on the client.
 */
public final class GlassClick {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final GlassLook look;

    public GlassClick(GlassLook look) {
        this.look = look;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void click(PlayerInteractEvent event) {
        if (!event.world.isRemote) return;
        if (isRestOfTheClick()) {
            event.setCanceled(true);
        } else if (isOnKnownBlock(event)) {
            event.setCanceled(true);
            mc.displayGuiScreen(new ReportScreen(new ChunkCoordinates(event.x, event.y, event.z), look));
        }
    }

    /** After the main hand, the game goes on with a click into the air, and Backhand with the other hand. */
    private boolean isRestOfTheClick() {
        return mc.currentScreen instanceof ReportScreen;
    }

    private static boolean isOnKnownBlock(PlayerInteractEvent event) {
        return event.action == PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK
            && ItemInspectionGlass.isHeldBy(event.entityPlayer)
            && Inspectors.registered()
                .knows(event.world, event.x, event.y, event.z);
    }
}
