package com.snellefiets.daycreatures.animal;

import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/** A small animal that is in nobody's way. It weighs nothing, drops nothing and never disappears by itself. */
public abstract class EntitySmallAnimal extends EntityCreature {

    /** Saved worlds know it by this name, it must never change. */
    private static final String GUEST = "Guest";

    private boolean cameForAWhile;

    protected EntitySmallAnimal(World world) {
        super(world);
    }

    /** From now on it is only here as long as somebody steers the animals. */
    public void beGuest() {
        cameForAWhile = true;
    }

    /** Nobody remembers it once it is gone. One that got a name belongs to a player. */
    public boolean isGuest() {
        return cameForAWhile && isWild();
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        if (cameForAWhile) tag.setBoolean(GUEST, true);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        cameForAWhile = tag.getBoolean(GUEST);
    }

    /** The yaw for looking into this direction. */
    public static float yaw(double x, double z) {
        return (float) (Math.atan2(z, x) * 180 / Math.PI) - 90;
    }

    /** From now on it is this one, that was in the world before. */
    public void setIdentity(UUID id) {
        entityUniqueID = id;
    }

    /** A wild animal comes and goes, one with a name stays. */
    public boolean isWild() {
        return !isNoDespawnRequired() && !hasCustomNameTag();
    }

    /** Stays where it was put. The limbs swing as far as it was moved. */
    protected void stayWithoutPhysics() {
        motionX = motionY = motionZ = 0;
        fallDistance = 0;
        double x = posX - prevPosX;
        double y = posY - prevPosY;
        double z = posZ - prevPosZ;
        float pace = Math.min(1, MathHelper.sqrt_double(x * x + y * y + z * z) * 8);
        prevLimbSwingAmount = limbSwingAmount;
        limbSwingAmount += (pace - limbSwingAmount) * 0.5F;
        limbSwing += limbSwingAmount;
    }

    @Override
    protected boolean isAIEnabled() {
        return true;
    }

    /** Minecraft would take it away from 32 blocks on, and forget it further out, where nothing moves any more. */
    @Override
    protected void despawnEntity() {}

    @Override
    protected boolean canDespawn() {
        return false;
    }

    @Override
    public boolean doesEntityNotTriggerPressurePlate() {
        return true;
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    /** Without a fall there is neither damage nor trampled farmland. */
    @Override
    protected void updateFallState(double distance, boolean onGround) {
        fallDistance = 0;
    }

    @Override
    protected void fall(float distance) {}

    @Override
    public boolean canBePushed() {
        return false;
    }

    @Override
    protected void collideWithNearbyEntities() {}

    @Override
    public void applyEntityCollision(Entity other) {}

    @Override
    public boolean allowLeashing() {
        return false;
    }

    /** Neither carts nor boats pick it up. */
    @Override
    public void mountEntity(Entity vehicle) {}

    @Override
    public void setInPortal() {}

    @Override
    protected String getHurtSound() {
        return null;
    }

    @Override
    protected String getDeathSound() {
        return null;
    }

    @Override
    protected void dropFewItems(boolean byPlayer, int looting) {}

    @Override
    protected void dropEquipment(boolean byPlayer, int looting) {}

    @Override
    protected int getExperiencePoints(EntityPlayer player) {
        return 0;
    }
}
