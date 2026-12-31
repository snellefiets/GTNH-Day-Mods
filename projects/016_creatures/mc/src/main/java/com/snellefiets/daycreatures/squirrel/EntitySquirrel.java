package com.snellefiets.daycreatures.squirrel;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import com.snellefiets.daycreatures.DayCreaturesEntities;
import com.snellefiets.daycreatures.animal.CarriedLook;
import com.snellefiets.daycreatures.animal.EntitySmallAnimal;
import com.snellefiets.daycreatures.life.Inhabitant;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.life.Vitals;
import com.snellefiets.daycreatures.mind.Member;

/**
 * A squirrel. On the ground it moves like any animal. In a tree Minecraft's physics are off, and {@link SquirrelMind}
 * puts it where it belongs, that is what lets it climb bark and slip through leaves.
 */
public class EntitySquirrel extends EntitySmallAnimal implements Inhabitant {

    /** Saved worlds know it by this name, it must never change. */
    private static final String SAVED_FUR = "Fur";

    /** Of an adult, in blocks. */
    public static final float SIZE = 0.35F;
    public static final double HEALTH = 4;
    /** From the middle of an adult to the bark while it climbs. */
    public static final double BARK_DISTANCE = 0.19;
    /** How big it is as a newborn, one round later, and for the rest of its life. */
    private static final float[] GROWTH = { 0.5F, 0.75F, 1 };

    private static final EntityDataAccessor<Byte> FUR = SynchedEntityData
        .defineId(EntitySquirrel.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> POSE = SynchedEntityData
        .defineId(EntitySquirrel.class, EntityDataSerializers.BYTE);
    /** Bits 0 to 2: side of the trunk, see {@link #SIDES}. Bit 3: in a tree, physics are off. */
    private static final EntityDataAccessor<Byte> HOLD = SynchedEntityData
        .defineId(EntitySquirrel.class, EntityDataSerializers.BYTE);
    private static final int ATTACHED = 8;
    /** Index in {@link #GROWTH}. */
    private static final EntityDataAccessor<Byte> STAGE = SynchedEntityData
        .defineId(EntitySquirrel.class, EntityDataSerializers.BYTE);
    /** Directions from the animal to the trunk. */
    private static final int[][] SIDES = { { 0, 0 }, { 0, 1 }, { -1, 0 }, { 0, -1 }, { 1, 0 } };

    private final SquirrelMind mind = new SquirrelMind(this);
    private final SquirrelLife life = new SquirrelLife(this);
    private final Appearance appearance = new Appearance(this);

    public EntitySquirrel(Level world) {
        super(DayCreaturesEntities.SQUIRREL, world);
        lookControl = new CarriedLook(this, () -> pose() == Pose.LEAP);
        if (!world.isClientSide()) setFur(Fur.roll(dice()));
    }

    // What the clients know -----------------------------------------------------------------------

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder data) {
        super.defineSynchedData(data);
        data.define(FUR, (byte) 0);
        data.define(POSE, (byte) 0);
        data.define(HOLD, (byte) 0);
        data.define(STAGE, (byte) (GROWTH.length - 1));
    }

    // State ------------------------------------------------------------------------------------

    public SquirrelMind mind() {
        return mind;
    }

    public Fur getFur() {
        return Fur.of(entityData.get(FUR));
    }

    public void setFur(Fur fur) {
        entityData.set(FUR, (byte) fur.ordinal());
    }

    public Pose pose() {
        return Pose.of(entityData.get(POSE));
    }

    void setPose(Pose pose) {
        entityData.set(POSE, (byte) pose.ordinal());
    }

    @Override
    public SquirrelLife life() {
        return life;
    }

    @Override
    public Species species() {
        return Species.SQUIRREL;
    }

    public Vitals vitals() {
        return life.vitals();
    }

    public Appearance appearance() {
        return appearance;
    }

    /** How the others see it. */
    @Override
    public Member member() {
        return mind.member();
    }

    @Override
    public float scale() {
        int stage = entityData.get(STAGE);
        return GROWTH[stage >= 0 && stage < GROWTH.length ? stage : GROWTH.length - 1];
    }

    /** From its middle to the bark while it climbs. */
    public double barkDistance() {
        return BARK_DISTANCE * scale();
    }

    /** As big as its age says. */
    void grow() {
        entityData.set(STAGE, (byte) vitals().growth());
        fit();
    }

    /** In a tree, where it does not fall. */
    public boolean isAttached() {
        return (entityData.get(HOLD) & ATTACHED) != 0;
    }

    private int[] side() {
        int side = entityData.get(HOLD) & 7;
        return SIDES[side < SIDES.length ? side : 0];
    }

    boolean isOnBark() {
        return (entityData.get(HOLD) & 7) != 0;
    }

    /** Looking at the trunk it climbs on. */
    public float yawToTrunk() {
        int[] side = side();
        return yaw(side[0], side[1]);
    }

    /** Holds on to a tree. Both values are 0 if there is no trunk beside it, but leaves below. */
    void attach(int toTrunkX, int toTrunkZ) {
        int hold = ATTACHED;
        for (int i = 1; i < SIDES.length; i++) if (SIDES[i][0] == toTrunkX && SIDES[i][1] == toTrunkZ) hold |= i;
        entityData.set(HOLD, (byte) hold);
        if (!getNavigation().isDone()) getNavigation().stop();
        setDeltaMovement(Vec3.ZERO);
        setOnGround(false);
    }

    /** Lets go. From here on it falls or walks. */
    void detach() {
        entityData.set(HOLD, (byte) 0);
    }

    // Every tick -------------------------------------------------------------------------------

    @Override
    public void aiStep() {
        if (level().isClientSide()) {
            fit();
            appearance.tick();
        } else {
            life.tick();
        }
        super.aiStep();
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        mind.tick();
        if (!isAttached() && Rescue.isInLiquid(mind)) getJumpControl().jump();
    }

    @Override
    public void travel(Vec3 input) {
        if (!isAttached()) {
            super.travel(input);
            return;
        }
        stayWithoutPhysics();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt) mind.frighten(source.getEntity());
        return hurt;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!level().isClientSide()) detach();
    }

    /** On its way through a crown it brushes past the edges of logs. It never heals, so four of them would kill it. */
    @Override
    public boolean isInWall() {
        return !isAttached() && super.isInWall();
    }

    // Saving -----------------------------------------------------------------------------------

    @Override
    protected void save(CompoundTag tag) {
        tag.putByte(SAVED_FUR, (byte) getFur().ordinal());
        life.write(tag);
        mind.write(tag);
    }

    @Override
    protected void load(CompoundTag tag) {
        if (tag.contains(SAVED_FUR)) setFur(Fur.of(tag.getByteOr(SAVED_FUR, (byte) 0)));
        life.read(tag);
        grow();
        mind.read(tag);
    }
}
