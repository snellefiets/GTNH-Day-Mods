package com.snellefiets.daylightball;

import net.minecraft.block.material.Material;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;

/**
 * Client only: the light of a ball that a diver holds in the hand. Angelica turns off everything that divers carry. So
 * for Angelica a ball lies here at the eyes of the diver.
 * <p>
 * It never enters the world. That is why it is not drawn, saved, picked up or found by other mods, and
 * {@link DiverLights} has to move it along.
 */
final class UnderwaterLight extends EntityItem {

    UnderwaterLight(EntityPlayer diver) {
        super(diver.worldObj, diver.posX, diver.posY, diver.posZ, new ItemStack(DayLightBallItems.lightBall));
        // Angelica tells lights apart by their number. Those from the server are never negative
        setEntityId(Integer.MIN_VALUE + diver.getEntityId());
    }

    void follow(EntityPlayer diver) {
        setPosition(diver.posX, diver.posY + diver.getEyeHeight(), diver.posZ);
        // Usually the world does this. Angelica uses it to find the chunks that need new lighting
        chunkCoordX = MathHelper.floor_double(posX) >> 4;
        chunkCoordY = MathHelper.floor_double(posY) >> 4;
        chunkCoordZ = MathHelper.floor_double(posZ) >> 4;
        ++ticksExisted;
        onUpdate();
    }

    void turnOff() {
        setDead();
        onUpdate();
    }

    /** Do not fall, do not age, only notify Angelica. It is hooked into onEntityUpdate. */
    @Override
    public void onUpdate() {
        UnderwaterGlow.during(this::onEntityUpdate);
    }

    /** Otherwise Angelica turns off this light too. */
    @Override
    public boolean isInsideOfMaterial(Material material) {
        return false;
    }

    /** Otherwise it splashes while diving. */
    @Override
    public boolean handleWaterMovement() {
        return false;
    }
}
