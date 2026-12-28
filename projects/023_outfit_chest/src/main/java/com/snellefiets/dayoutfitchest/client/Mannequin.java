package com.snellefiets.dayoutfitchest.client;

import net.minecraft.entity.EntityLiving;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** The dummy in the window that wears the stored armor. It is only drawn and never part of the world. */
final class Mannequin extends EntityLiving {

    /** Slot 0 of an entity is its hand, the boots come next. */
    private static final int HELMET_SLOT = 4;

    Mannequin(World world) {
        super(world);
    }

    /** 0 is the helmet, 3 are the boots. */
    void wear(int fromTheTop, ItemStack armor) {
        setCurrentItemOrArmor(HELMET_SLOT - fromTheTop, armor);
    }
}
