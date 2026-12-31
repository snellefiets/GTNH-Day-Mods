package com.snellefiets.daycreatures.animal;

import java.util.Random;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/** A small animal that is in nobody's way. It weighs nothing, drops nothing and never disappears by itself. */
public abstract class EntitySmallAnimal extends PathfinderMob {

    /** Everything we save is in there. The name must never change. */
    private static final String SAVED = "DayCreatures";
    private static final double SPEED = 0.3;
    /** So far it looks for a way, in blocks. */
    private static final double FINDS_WAYS = 20;
    /** Minecraft never leads anybody over a block that costs this much. */
    private static final float NO_WAY = -1;

    private final Random dice = new Random();
    /** It is about to be taken out of the world, and must not be saved any more. */
    public boolean isLeaving;

    protected EntitySmallAnimal(EntityType<? extends EntitySmallAnimal> type, Level world) {
        super(type, world);
        setPathfindingMalus(PathType.WATER, NO_WAY);
        setPathfindingMalus(PathType.DOOR_OPEN, NO_WAY);
        // Only for those that have fallen in
        getNavigation().setCanFloat(true);
    }

    public static AttributeSupplier attributes(double health) {
        return createMobAttributes().add(Attributes.MAX_HEALTH, health)
            .add(Attributes.MOVEMENT_SPEED, SPEED)
            .add(Attributes.FOLLOW_RANGE, FINDS_WAYS)
            .build();
    }

    /** How big it is, 1 for an adult, less for the young. */
    public float scale() {
        return 1;
    }

    /** As big as it is now, for whoever runs into it. */
    protected final void fit() {
        if (getBbWidth() != getDimensions(getPose()).width()) refreshDimensions();
    }

    @Override
    public final float getAgeScale() {
        return scale();
    }

    /** The number it has in the world. A client does not know it yet while the animal is made, and never asks later. */
    public final int number() {
        return level().isClientSide() ? 0 : getId();
    }

    public final Random dice() {
        return dice;
    }

    /** The yaw for looking into this direction. */
    public static float yaw(double x, double z) {
        return (float) (Math.atan2(z, x) * 180 / Math.PI) - 90;
    }

    /** From head to tail, at once. */
    public void turnTo(double x, double z) {
        setYRot(yaw(x, z));
        yBodyRot = getYRot();
        yHeadRot = getYRot();
    }

    /** From now on it is this one, that was in the world before. */
    public void setIdentity(UUID id) {
        setUUID(id);
    }

    /** A wild animal comes and goes, one with a name stays. */
    public boolean isWild() {
        return !isPersistenceRequired() && !hasCustomName();
    }

    /** Stays where it was put. */
    protected void stayWithoutPhysics() {
        setDeltaMovement(Vec3.ZERO);
        resetFallDistance();
    }

    /** The limbs swing as far as it was moved, no matter how. */
    @Override
    public void calculateEntityAnimation(boolean useY) {
        float pace = (float) Mth.length(getX() - xo, getY() - yo, getZ() - zo);
        walkAnimation.update(Math.min(1, pace * limbs()), 0.5F, 1);
    }

    /** How fast the limbs go, compared to its pace. */
    protected float limbs() {
        return 4;
    }

    // Saving -----------------------------------------------------------------------------------

    protected abstract void save(CompoundTag tag);

    protected abstract void load(CompoundTag tag);

    @Override
    protected final void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        CompoundTag tag = new CompoundTag();
        save(tag);
        output.store(SAVED, CompoundTag.CODEC, tag);
    }

    @Override
    protected final void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        input.read(SAVED, CompoundTag.CODEC)
            .ifPresent(this::load);
    }

    @Override
    public boolean shouldBeSaved() {
        return !isLeaving && super.shouldBeSaved();
    }

    // In nobody's way --------------------------------------------------------------------------

    /** Minecraft would take it away from 32 blocks on, and forget it further out, where nothing moves any more. */
    @Override
    public void checkDespawn() {}

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }

    /** Without a fall there is neither damage nor trampled farmland. */
    @Override
    protected void checkFallDamage(boolean onGround, BlockState on, BlockPos at) {
        resetFallDistance();
    }

    @Override
    public boolean causeFallDamage(double distance, float part, DamageSource source) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushEntities() {}

    @Override
    public void push(Entity other) {}

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    /** Neither carts nor boats pick it up. */
    @Override
    protected boolean canRide(Entity vehicle) {
        return false;
    }

    @Override
    public boolean canUsePortal(boolean ignorePassenger) {
        return false;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return null;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return null;
    }

    // What it leaves behind --------------------------------------------------------------------

    /** @param byPlayer has a human killed it? */
    protected void dropFewItems(ServerLevel level, boolean byPlayer) {}

    @Override
    protected final void dropFromLootTable(ServerLevel level, DamageSource source, boolean byPlayer) {
        dropFewItems(level, byPlayer);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean byPlayer) {}

    @Override
    public boolean shouldDropExperience() {
        return false;
    }
}
