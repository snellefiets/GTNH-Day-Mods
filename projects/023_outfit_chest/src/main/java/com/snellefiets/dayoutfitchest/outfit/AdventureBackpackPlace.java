package com.snellefiets.dayoutfitchest.outfit;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import com.darkona.adventurebackpack.playerProperties.BackpackProperty;

/** Adventure Backpack: the backpack, copter pack or jetpack on the back. */
final class AdventureBackpackPlace extends Place {

    AdventureBackpackPlace() {
        super("adventurebackpack");
    }

    @Override
    public int slotCount(EntityPlayer player) {
        return BackpackProperty.get(player) == null ? 0 : 1;
    }

    @Override
    public ItemStack get(EntityPlayer player, int slot) {
        return BackpackProperty.get(player)
            .getWearable();
    }

    @Override
    public void set(EntityPlayer player, int slot, @Nullable ItemStack stack) {
        BackpackProperty back = BackpackProperty.get(player);
        if (back.getWearable() != null) back.executeWearableUnequipProtocol();
        back.setWearable(stack);
        if (stack != null) back.executeWearableEquipProtocol();
    }

    @Override
    public void sync(EntityPlayerMP player) {
        BackpackProperty.sync(player);
    }
}
