package com.snellefiets.daywaterflows.bucket;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fluids.FluidContainerRegistry;

import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Full buckets that do not descend from Minecraft's bucket, such as the one with creosote from Railcraft. They always
 * place a full block, even where there already is one, and then 1,000 L would be gone. The class is registered in init.
 */
public final class ForeignBuckets {

    /**
     * Forge reports the click before it is the item's turn. If it is canceled here, nothing more happens with the
     * bucket.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onClick(PlayerInteractEvent event) {
        World world = event.world;
        EntityPlayer player = event.entityPlayer;
        ItemStack bucket = player.getHeldItem();
        // The client has to pass the click on, so only the server decides
        FlowingLiquid liquid = world.isRemote || event.action != PlayerInteractEvent.Action.RIGHT_CLICK_AIR ? null
            : contents(bucket);
        MovingObjectPosition target = liquid == null ? null : LiquidTargeting.solidBlock(world, player);
        if (target == null) {
            return;
        }
        ForgeDirection side = ForgeDirection.getOrientation(target.sideHit);
        int x = target.blockX + side.offsetX;
        int y = target.blockY + side.offsetY;
        int z = target.blockZ + side.offsetZ;
        if (!BucketHandler.isSameLiquid(world, x, y, z, liquid.still)
            || !world.canMineBlock(player, target.blockX, target.blockY, target.blockZ)
            || !player.canPlayerEdit(x, y, z, target.sideHit, bucket)) {
            return;
        }
        if (BucketHandler.empty(world, x, y, z, liquid.still) && !player.capabilities.isCreativeMode) {
            player.setCurrentItemOrArmor(0, FluidContainerRegistry.drainFluidContainer(bucket));
        }
        event.setCanceled(true);
        correct(player, x, y, z);
    }

    /** {@code null} if it is none of these buckets or its liquid is not on the list. */
    private static FlowingLiquid contents(ItemStack bucket) {
        if (bucket == null || bucket.getItem() instanceof ItemBucket
            || !FluidContainerRegistry.isFilledContainer(bucket)
            || !FluidContainerRegistry.isBucket(bucket)) {
            return null;
        }
        return FlowingLiquids.of(
            FluidContainerRegistry.getFluidForFilledItem(bucket)
                .getFluid()
                .getName());
    }

    /** The client has already emptied the bucket and placed a full block there. */
    private static void correct(EntityPlayer player, int x, int y, int z) {
        if (player instanceof EntityPlayerMP mp && mp.playerNetServerHandler != null) {
            mp.playerNetServerHandler.sendPacket(new S23PacketBlockChange(x, y, z, mp.worldObj));
            mp.sendContainerToPlayer(mp.inventoryContainer);
        }
    }
}
