package com.snellefiets.dayblocklabels.label;

import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import com.snellefiets.dayblocklabels.DayBlockLabelsBlocks;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Removes only the label that was hit. Minecraft itself would break the whole block space. */
public final class LeftClickHandler {

    /** Last, so that a protected area can say no first. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onClick(PlayerInteractEvent event) {
        if (event.action != PlayerInteractEvent.Action.LEFT_CLICK_BLOCK || event.world.isRemote) return;
        if (event.world.getBlock(event.x, event.y, event.z) != DayBlockLabelsBlocks.blockLabel) return;
        // Asked first, because canceling also forbids everything
        boolean isForbidden = event.useBlock == Event.Result.DENY || event.useItem == Event.Result.DENY;
        event.setCanceled(true);
        if (isForbidden) return;
        TileLabel tile = BlockLabel.tileAt(event.world, event.x, event.y, event.z);
        if (tile == null) return;
        if (event.entityPlayer.capabilities.isCreativeMode) {
            BlockLabel.remove(tile, event.face);
        } else {
            BlockLabel.drop(tile, event.face);
        }
    }
}
