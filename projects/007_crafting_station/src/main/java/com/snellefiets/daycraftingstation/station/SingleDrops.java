package com.snellefiets.daycraftingstation.station;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Full buckets always drop one by one, no matter who breaks the station. Picking up a pile would otherwise put it into
 * the inventory as it is.
 */
public final class SingleDrops {

    @SubscribeEvent
    public void onDrop(EntityJoinWorldEvent event) {
        if (event.world.isRemote || !(event.entity instanceof EntityItem drop)) return;
        // Loaded with its chunk: Minecraft is just going through its entities, no new ones may appear
        if (drop.addedToChunk) return;
        ItemStack stack = drop.getEntityItem();
        if (!LiquidContainers.isPile(stack)) return;
        ItemStack rest = LiquidContainers.takeAllButOne(stack);
        drop.setEntityItemStack(stack);
        while (rest.stackSize > 0) event.world.spawnEntityInWorld(copyWith(drop, rest.splitStack(1)));
    }

    private static EntityItem copyWith(EntityItem drop, ItemStack contents) {
        EntityItem copy = new EntityItem(drop.worldObj, drop.posX, drop.posY, drop.posZ, contents);
        copy.motionX = drop.motionX;
        copy.motionY = drop.motionY;
        copy.motionZ = drop.motionZ;
        copy.delayBeforeCanPickup = drop.delayBeforeCanPickup;
        return copy;
    }
}
