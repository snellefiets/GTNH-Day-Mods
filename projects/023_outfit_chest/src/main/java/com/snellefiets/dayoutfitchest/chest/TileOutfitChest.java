package com.snellefiets.dayoutfitchest.chest;

import java.util.List;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

import com.snellefiets.dayoutfitchest.outfit.Dressing;
import com.snellefiets.dayoutfitchest.outfit.GuardedPlace;
import com.snellefiets.dayoutfitchest.outfit.Outfit;
import com.snellefiets.dayoutfitchest.outfit.Places;

/**
 * The outfit in the chest. On purpose no IInventory: a hopper or pipe would take things out one by one, and then nobody
 * knows where they belong.
 */
public class TileOutfitChest extends TileEntity {

    private static final double REACH_SQUARED = 64;
    private static final int PICKUP_DELAY_TICKS = 10;
    private static final float RUSTLE_VOLUME = 0.6F;

    public final Outfit outfit = new Outfit();
    /** Goes up with every change, so that an open window knows when to look again. */
    private int changes;

    /** It has nothing to do per tick. */
    @Override
    public boolean canUpdate() {
        return false;
    }

    /** Returns false if the player had to keep something. */
    public boolean store(EntityPlayerMP player) {
        List<GuardedPlace> places = Places.of(player);
        try {
            return new Dressing(outfit, places).store();
        } finally {
            finish(player, places);
        }
    }

    /** Returns false if something had to stay in the chest. */
    public boolean take(EntityPlayerMP player) {
        List<GuardedPlace> places = Places.of(player);
        try {
            return new Dressing(outfit, places).take(player.inventory.mainInventory);
        } finally {
            finish(player, places);
        }
    }

    /** Has to happen even after a failure, or the world saves something else than the player carries. */
    private void finish(EntityPlayerMP player, List<GuardedPlace> places) {
        changes++;
        markDirty();
        player.inventory.markDirty();
        for (GuardedPlace place : places) place.sync();
        // While a window is open, Minecraft only keeps that window up to date and not the inventory of the player
        player.sendContainerToPlayer(player.inventoryContainer);
        worldObj.playSoundEffect(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, "mob.horse.leather", RUSTLE_VOLUME, 1.0F);
    }

    public int changes() {
        return changes;
    }

    public boolean isUseableByPlayer(EntityPlayer player) {
        return worldObj.getTileEntity(xCoord, yCoord, zCoord) == this
            && player.getDistanceSq(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5) <= REACH_SQUARED;
    }

    /** The chest is being broken, everything falls out. */
    void dropContents() {
        for (ItemStack stack : outfit.removeAll()) {
            EntityItem item = new EntityItem(
                worldObj,
                xCoord + randomOffset(),
                yCoord + randomOffset(),
                zCoord + randomOffset(),
                stack);
            item.delayBeforeCanPickup = PICKUP_DELAY_TICKS;
            worldObj.spawnEntityInWorld(item);
        }
    }

    /** Somewhere in the block, but not at the edge. */
    private double randomOffset() {
        return 0.1 + 0.8 * worldObj.rand.nextFloat();
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        outfit.read(nbt);
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        outfit.write(nbt);
    }
}
