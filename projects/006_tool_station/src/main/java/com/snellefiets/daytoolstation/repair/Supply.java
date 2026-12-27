package com.snellefiets.daytoolstation.repair;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import tconstruct.library.modifier.IModifyable;
import tconstruct.library.weaponry.IAmmo;

/** What repairing fills up again. */
public enum Supply {

    DURABILITY {

        @Override
        int missing(ItemStack stack) {
            return toolTag(stack).getInteger(Tag.DAMAGE);
        }

        @Override
        ItemStack nearlyEmpty(ItemStack stack) {
            ItemStack copy = stack.copy();
            NBTTagCompound tag = toolTag(copy);
            tag.setInteger(Tag.TOTAL_DURABILITY, Integer.MAX_VALUE);
            tag.setInteger(Tag.DAMAGE, Integer.MAX_VALUE);
            return copy;
        }

        /** In percent. */
        @Override
        public int level(ItemStack stack) {
            return Percent.left(missing(stack), toolTag(stack).getInteger(Tag.TOTAL_DURABILITY));
        }
    },

    AMMO {

        @Override
        int missing(ItemStack stack) {
            return stack.getItem() instanceof IAmmo ammo ? ammo.getMaxAmmo(stack) - ammo.getAmmoCount(stack) : 0;
        }

        @Override
        ItemStack nearlyEmpty(ItemStack stack) {
            ItemStack copy = stack.copy();
            NBTTagCompound tag = toolTag(copy);
            tag.setInteger(Tag.TOTAL_DURABILITY, Integer.MAX_VALUE);
            tag.setInteger(Tag.AMMO_COUNT, 0);
            return copy;
        }

        /** In pieces. */
        @Override
        public int level(ItemStack stack) {
            return stack.getItem() instanceof IAmmo ammo ? ammo.getAmmoCount(stack) : 0;
        }
    };

    /** The names under which Tinkers saves these values in the tool. */
    private static final class Tag {

        static final String TOTAL_DURABILITY = "TotalDurability";
        static final String DAMAGE = "Damage";
        static final String AMMO_COUNT = "Ammo";
    }

    /** 0 = nothing is missing. */
    abstract int missing(ItemStack stack);

    /**
     * A copy that is missing so much that no ingot is too many. It shows what an ingot restores when fully used. The
     * gain does not depend on how much is missing.
     */
    abstract ItemStack nearlyEmpty(ItemStack stack);

    public abstract int level(ItemStack stack);

    /** Here Tinkers stores everything about the tool. */
    static NBTTagCompound toolTag(ItemStack stack) {
        return stack.getTagCompound()
            .getCompoundTag(((IModifyable) stack.getItem()).getBaseTagName());
    }
}
