package com.snellefiets.daycreatures.ground;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import com.snellefiets.daycreatures.animal.EntitySmallAnimal;
import com.snellefiets.daycreatures.ground.Edge.Support;
import com.snellefiets.daycreatures.life.Inhabitant;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.mind.Member;
import com.snellefiets.daycreatures.place.Footing;
import com.snellefiets.daycreatures.place.Room;
import com.snellefiets.daycreatures.place.Wildlife;

/** A small animal that lives on the ground. {@link GroundMind} decides what it does. */
public abstract class EntityGroundAnimal extends EntitySmallAnimal implements Inhabitant {

    // Names in the saved world, they must never change
    private static final String SAVED_COAT = "Fur";

    /** How big it is as a newborn, one round later, and for the rest of its life. */
    private static final float[] GROWTH = { 0.5F, 0.75F, 1 };

    private static final EntityDataAccessor<Byte> COAT = SynchedEntityData
        .defineId(EntityGroundAnimal.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> POSE = SynchedEntityData
        .defineId(EntityGroundAnimal.class, EntityDataSerializers.BYTE);
    /** Index in {@link #GROWTH}. */
    private static final EntityDataAccessor<Byte> STAGE = SynchedEntityData
        .defineId(EntityGroundAnimal.class, EntityDataSerializers.BYTE);

    final Manners manners;
    private final GroundMind mind;
    private final GroundLife life;
    private final GroundAppearance appearance = new GroundAppearance(this);
    private final Floor floor = new Floor(this);
    private final Edge edge;
    /** {@code null} until somebody asks. */
    private Moves moves;

    EntityGroundAnimal(EntityType<? extends EntityGroundAnimal> type, Level world, Manners manners) {
        super(type, world);
        this.manners = manners;
        mind = new GroundMind(this);
        life = new GroundLife(this);
        edge = new Edge(floor, manners.deepestStep);
        if (!world.isClientSide()) setCoat(manners.species.rollCoat(dice()));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder data) {
        super.defineSynchedData(data);
        data.define(COAT, (byte) 0);
        data.define(POSE, (byte) 0);
        data.define(STAGE, (byte) (GROWTH.length - 1));
    }

    /** Another one of its kind, not in the world yet. */
    abstract EntityGroundAnimal another();

    /** {@code null} for those that hunt nobody. */
    Hunt hunt() {
        return null;
    }

    Moves createMoves() {
        return new Moves(this);
    }

    Moves moves() {
        if (moves == null) moves = createMoves();
        return moves;
    }

    // State ------------------------------------------------------------------------------------

    /** Is it in water, and is that where it wants to be? */
    boolean swims() {
        return false;
    }

    /** Can nobody see it from above, in high grass or under a bush? */
    public boolean isInCover() {
        return Cover.hides(this);
    }

    @Override
    public Species species() {
        return manners.species;
    }

    public GroundMind mind() {
        return mind;
    }

    @Override
    public GroundLife life() {
        return life;
    }

    /** How the others see it. */
    @Override
    public Member member() {
        return mind.member();
    }

    public GroundAppearance appearance() {
        return appearance;
    }

    /** Number of its coat. */
    public int coat() {
        return Math.max(0, entityData.get(COAT));
    }

    /** Number of its texture. */
    public int picture() {
        return coat();
    }

    void setCoat(byte coat) {
        entityData.set(COAT, coat);
    }

    public GroundPose pose() {
        return GroundPose.of(entityData.get(POSE));
    }

    void setPose(GroundPose pose) {
        entityData.set(POSE, (byte) pose.ordinal());
    }

    @Override
    public float scale() {
        int stage = entityData.get(STAGE);
        return GROWTH[stage >= 0 && stage < GROWTH.length ? stage : GROWTH.length - 1];
    }

    /** As big as its age says. */
    void grow() {
        entityData.set(
            STAGE,
            (byte) life.vitals()
                .growth());
        fit();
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
        if (!swims() && Footing.isInLiquid(this, Wildlife.of(level()).look)) getJumpControl().jump();
    }

    @Override
    public void travel(Vec3 input) {
        if (pose().isOffTheGround()) {
            stayWithoutPhysics();
        } else {
            super.travel(input);
        }
    }

    @Override
    public int getMaxFallDistance() {
        return manners.deepestStep;
    }

    /** At full speed it would slide over the edge of a hole its path only leads past. */
    @Override
    protected Vec3 maybeBackOffFromEdge(Vec3 way, MoverType cause) {
        if (level().isClientSide() || manners.climbs) return way;
        if (hurtTime > 0) edge.letGo();
        double[] step = edge.hold(way.x, way.z, getY(), support());
        return new Vec3(step[0], way.y, step[1]);
    }

    private Support support() {
        if (Footing.isInLiquid(this, Wildlife.of(level()).look)) return Support.LIQUID;
        return onGround() ? Support.GROUND : Support.NOTHING;
    }

    /** Where it gets on foot in a straight line. */
    Room room() {
        return floor.room();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt) mind.frighten(source.getEntity());
        return hurt;
    }

    /** Up a wall it brushes past the edges of blocks. And a mouse in the mud is not higher than the mud. */
    @Override
    public boolean isInWall() {
        boolean isOnlyTouching = pose().isOffTheGround() || Footing.isInTheMud(this, Wildlife.of(level()).look);
        return !isOnlyTouching && super.isInWall();
    }

    // Saving -----------------------------------------------------------------------------------

    @Override
    protected void save(CompoundTag tag) {
        tag.putByte(SAVED_COAT, (byte) coat());
        life.write(tag);
        mind.write(tag);
    }

    @Override
    protected void load(CompoundTag tag) {
        if (tag.contains(SAVED_COAT)) setCoat(tag.getByteOr(SAVED_COAT, (byte) 0));
        life.read(tag);
        grow();
        mind.read(tag);
    }
}
