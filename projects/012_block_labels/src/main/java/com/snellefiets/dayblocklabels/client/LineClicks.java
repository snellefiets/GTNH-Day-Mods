package com.snellefiets.dayblocklabels.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import com.snellefiets.dayblocklabels.DayBlockLabels;
import com.snellefiets.dayblocklabels.DayBlockLabelsBlocks;
import com.snellefiets.dayblocklabels.network.CtrlClickMessage;
import com.snellefiets.dayblocklabels.network.Network;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Passes every right click on a line on to the server, and keeps Minecraft from using the held item for it. Many
 * players sneak with Ctrl, so Ctrl counts before sneaking.
 */
public final class LineClicks {

    /** Last, so that others can say no first. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onClick(PlayerInteractEvent event) {
        if (!event.world.isRemote || !isAimingAtLine()) return;
        if (event.action == PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK) {
            event.setCanceled(true);
            send(event);
        } else if (event.action == PlayerInteractEvent.Action.RIGHT_CLICK_AIR) {
            // After a canceled click Minecraft goes on as if it had hit nothing, and would eat the food
            event.setCanceled(true);
        }
    }

    private static boolean isAimingAtLine() {
        Minecraft mc = Minecraft.getMinecraft();
        MovingObjectPosition target = mc.objectMouseOver;
        return target != null && target.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK
            && mc.theWorld.getBlock(target.blockX, target.blockY, target.blockZ) == DayBlockLabelsBlocks.blockLabel;
    }

    /**
     * The server does not hear about a click that was canceled here. It does not care where exactly the line was hit.
     */
    private static void send(PlayerInteractEvent event) {
        ItemStack held = event.entityPlayer.getCurrentEquippedItem();
        if (held != null && GuiScreen.isCtrlKeyDown()) {
            Network.CHANNEL.sendToServer(new CtrlClickMessage(event.x, event.y, event.z, event.face));
        } else {
            DayBlockLabels.proxy.sendClick(event.x, event.y, event.z, event.face, held, 0, 0, 0);
        }
        event.entityPlayer.swingItem();
    }
}
