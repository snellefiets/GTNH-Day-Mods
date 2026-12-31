package com.snellefiets.daycreatures.bird;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import com.snellefiets.daycreatures.animal.CarriedLook;
import com.snellefiets.daycreatures.animal.EntitySmallAnimal;
import com.snellefiets.daycreatures.mind.Sociable;

/** The body of every bird. Minecraft's physics are always off, whoever thinks for it puts it where it belongs. */
public abstract class EntityWinged extends EntitySmallAnimal implements Sociable {

    private static final EntityDataAccessor<Byte> POSE = SynchedEntityData
        .defineId(EntityWinged.class, EntityDataSerializers.BYTE);
    /** Where its feet are while it stands. Minecraft rounds positions, and then it would float above a fence. */
    private static final EntityDataAccessor<Float> HEIGHT = SynchedEntityData
        .defineId(EntityWinged.class, EntityDataSerializers.FLOAT);
    private static final double ROUNDED = 0.3;
    /** What the server tells the clients. Minecraft itself uses lower numbers. */
    private static final byte SCOLDS = 60;
    /** Two hearts. */
    public static final int HEALTH = 4;

    public final BirdKind kind;
    private final BirdAppearance appearance;

    protected EntityWinged(EntityType<? extends EntityWinged> type, Level world, BirdKind kind) {
        super(type, world);
        this.kind = kind;
        appearance = new BirdAppearance(this);
        lookControl = new CarriedLook(this, () -> true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder data) {
        super.defineSynchedData(data);
        data.define(POSE, (byte) 0);
        data.define(HEIGHT, 0F);
    }

    abstract boolean isFleeing();

    /** @param by may be {@code null} */
    abstract void frighten(Entity by);

    // How it looks --------------------------------------------------------------------------------

    public BirdPose pose() {
        return BirdPose.of(entityData.get(POSE));
    }

    void setPose(BirdPose pose) {
        entityData.set(POSE, (byte) pose.ordinal());
    }

    void setHeight(double height) {
        entityData.set(HEIGHT, (float) height);
    }

    /** Everybody close by can hear it. */
    void scold() {
        level().broadcastEntityEvent(this, SCOLDS);
    }

    @Override
    public void handleEntityEvent(byte state) {
        if (state == SCOLDS) {
            appearance.scold();
        } else {
            super.handleEntityEvent(state);
        }
    }

    /** Minecraft would only show so small a creature from close up. */
    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < kind.visible * kind.visible;
    }

    public BirdAppearance appearance() {
        return appearance;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide()) return;
        float height = entityData.get(HEIGHT);
        if (pose() != BirdPose.FLY && Math.abs(getY() - height) < ROUNDED) setPos(getX(), height, getZ());
        appearance.tick();
    }

    @Override
    public void travel(Vec3 input) {
        stayWithoutPhysics();
    }

    /** The body looks where the nose points, Minecraft would let it follow later. */
    @Override
    protected void tickHeadTurn(float yaw) {
        yBodyRot = getYRot();
    }

    /** It gets out of a block by itself. */
    @Override
    public boolean isInWall() {
        return false;
    }
}
