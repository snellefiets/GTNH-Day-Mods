package com.snellefiets.daycreatures.goose;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import com.snellefiets.daycreatures.DayCreaturesEntities;
import com.snellefiets.daycreatures.place.Wildlife;

/**
 * Wild geese in the sky. It stays where the human was they pass over, because further out nothing moves. The clients
 * draw the flock where its route says.
 */
public final class EntityWildGeese extends Entity {

    public static final float WIDTH = 0.5F;
    public static final float HEIGHT = 0.5F;

    private static final int ABOVE_THE_WORLD = 10;

    // See FlockRoute
    private static final EntityDataAccessor<Float> X = data(EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> Z = data(EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DIRECTION = data(EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HIGH = data(EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> SEED = data(EntityDataSerializers.INT);
    /** When they set out, {@link #NEVER} as long as they did not. */
    private static final EntityDataAccessor<Long> SINCE = data(EntityDataSerializers.LONG);
    private static final long NEVER = -1;

    private FlockRoute route;

    private static <T> EntityDataAccessor<T> data(EntityDataSerializer<T> kind) {
        return SynchedEntityData.defineId(EntityWildGeese.class, kind);
    }

    public EntityWildGeese(Level world) {
        super(DayCreaturesEntities.WILD_GEESE, world);
        noPhysics = true;
    }

    /** {@code null} until the client has heard of it. */
    public FlockRoute route() {
        return route;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder data) {
        data.define(X, 0F);
        data.define(Z, 0F);
        data.define(DIRECTION, 0F);
        data.define(HIGH, 0F);
        data.define(SEED, 0);
        data.define(SINCE, NEVER);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            if (route == null && entityData.get(SINCE) != NEVER) route = told();
            return;
        }
        if (route == null) setOut();
        if (route == null || age(0) >= route.ticks()) discard();
    }

    private void setOut() {
        Wildlife wildlife = Wildlife.of(level());
        route = FlockRoute.over(wildlife.look, new double[] { getX(), getY(), getZ() }, wildlife.random);
        if (route == null) return;
        // Minecraft hides who is behind something, but not who is above the world
        setPos(getX(), level().getMaxY() + ABOVE_THE_WORLD, getZ());
        entityData.set(X, (float) route.x);
        entityData.set(Z, (float) route.z);
        entityData.set(DIRECTION, (float) route.direction);
        entityData.set(HIGH, (float) route.height);
        entityData.set(SEED, route.seed);
        entityData.set(SINCE, level().getGameTime());
    }

    private FlockRoute told() {
        double[] start = { entityData.get(X), entityData.get(Z) };
        return new FlockRoute(start, entityData.get(DIRECTION), entityData.get(HIGH), entityData.get(SEED));
    }

    /** How long they have been on their way, in ticks. The same for everybody who sees them. */
    public float age(float partialTicks) {
        return level().getGameTime() - entityData.get(SINCE) + partialTicks;
    }

    /** From 0, just setting out or about to vanish, to 1. */
    public float presence(float partialTicks, int fadeTicks) {
        float ticks = age(partialTicks);
        return Math.max(0, Math.min(1, Math.min(ticks, route.ticks() - ticks) / fadeTicks));
    }

    /** x, y and z of the first one. */
    public double[] leader(float partialTicks) {
        return route.leader(age(partialTicks));
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {}

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {}
}
