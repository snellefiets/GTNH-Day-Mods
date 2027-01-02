package com.snellefiets.dayblocklabels.label;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import com.snellefiets.dayblocklabels.DayBlockLabelsBlocks;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Every right click on a line ends here, on the server. Later would be too late: a sneaking player places or uses the
 * held item without Minecraft asking the block, and some tools come first anyway.
 */
public final class RightClickHandler {

    public static final RightClickHandler INSTANCE = new RightClickHandler();

    /** Whose click is running right now and came with Ctrl. Otherwise {@code null}. */
    private EntityPlayer withCtrl;

    private RightClickHandler() {}

    /** Last, so that a protected area can say no first. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onClick(PlayerInteractEvent event) {
        if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK || event.world.isRemote) return;
        if (!isLine(event.world, event.x, event.y, event.z)) {
            // Minecraft would attach the label without looking at it
            if (isForbiddenLabel(event)) event.setCanceled(true);
            return;
        }
        // Asked first, because canceling also forbids everything
        boolean isForbidden = event.useBlock == Event.Result.DENY;
        event.setCanceled(true);
        if (isForbidden) return;
        TileLabel tile = BlockLabel.tileAt(event.world, event.x, event.y, event.z);
        if (tile == null) return;
        EntityPlayer player = event.entityPlayer;
        if (player == withCtrl && player.getCurrentEquippedItem() != null) {
            BlockLabel.showHeld(tile, event.face, player);
        } else {
            BlockLabel.openWindow(tile, event.face, player);
        }
    }

    private static boolean isForbiddenLabel(PlayerInteractEvent event) {
        ItemStack held = event.entityPlayer.getCurrentEquippedItem();
        return event.useItem == Event.Result.DENY && held != null && held.getItem() instanceof ItemLabel;
    }

    /**
     * Minecraft never tells the server about Ctrl, so such a click comes with a message of its own. It still runs
     * through Minecraft like any other, so that protected areas hear about it.
     */
    public void clickWithCtrl(EntityPlayerMP player, int x, int y, int z, int side) {
        World world = player.worldObj;
        // Without the line Minecraft would place the held block there
        if (!isInReach(player, x, y, z) || !isLine(world, x, y, z)) return;
        MinecraftServer server = MinecraftServer.getServer();
        if (server.isBlockProtected(world, x, y, z, player)) return;
        withCtrl = player;
        try {
            player.theItemInWorldManager
                .activateBlockOrUseItem(player, world, player.getCurrentEquippedItem(), x, y, z, side, 0, 0, 0);
        } finally {
            withCtrl = null;
        }
    }

    /** As far as Minecraft allows it for its own clicks. */
    private static boolean isInReach(EntityPlayerMP player, int x, int y, int z) {
        double reach = player.theItemInWorldManager.getBlockReachDistance() + 1;
        return player.getDistanceSq(x + 0.5, y + 0.5, z + 0.5) < reach * reach;
    }

    private static boolean isLine(World world, int x, int y, int z) {
        return world.getBlock(x, y, z) == DayBlockLabelsBlocks.blockLabel;
    }
}
