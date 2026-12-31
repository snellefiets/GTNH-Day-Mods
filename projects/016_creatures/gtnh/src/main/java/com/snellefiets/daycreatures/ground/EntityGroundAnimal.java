package com.snellefiets.daycreatures.ground;

import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import com.snellefiets.daycreatures.animal.EntitySmallAnimal;
import com.snellefiets.daycreatures.ground.Edge.Support;
import com.snellefiets.daycreatures.life.Inhabitant;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.mind.Member;
import com.snellefiets.daycreatures.order.Order;
import com.snellefiets.daycreatures.order.Steerable;
import com.snellefiets.daycreatures.place.Footing;
import com.snellefiets.daycreatures.place.Room;
import com.snellefiets.daycreatures.place.Wildlife;
import com.snellefiets.daylib.api.control.Sight;

/** A small animal that lives on the ground. {@link GroundMind} decides what it does. */
public abstract class EntityGroundAnimal extends EntitySmallAnimal implements Inhabitant, Steerable {

    // Names in the saved world, they must never change
    private static final String SAVED_COAT = "Fur";

    /** How big it is as a newborn, one round later, and for the rest of its life. */
    private static final float[] GROWTH = { 0.5F, 0.75F, 1 };
    private static final double SPEED = 0.3;

    private static final int COAT = 16;
    private static final int POSE = 17;
    /** Index in {@link #GROWTH}. */
    private static final int STAGE = 18;

    final Manners manners;
    private final GroundMind mind;
    private final GroundLife life;
    private final GroundAppearance appearance = new GroundAppearance(this);
    private final Floor floor = new Floor(this);
    private final Edge edge;
    /** {@code null} until somebody asks. */
    private Moves moves;

    EntityGroundAnimal(World world, Manners manners) {
        super(world);
        this.manners = manners;
        mind = new GroundMind(this);
        life = new GroundLife(this);
        edge = new Edge(floor, manners.deepestStep);
        fit();
        stepHeight = 0.6F;
        getNavigator().setAvoidsWater(true);
        getNavigator().setCanSwim(true);
        getNavigator().setEnterDoors(false);
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(manners.health);
        setHealth(getMaxHealth());
        if (world != null && !world.isRemote) setCoat(manners.species.rollCoat(rand));
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(COAT, (byte) 0);
        dataWatcher.addObject(POSE, (byte) 0);
        dataWatcher.addObject(STAGE, (byte) (GROWTH.length - 1));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(SPEED);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(20);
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
        return Math.max(0, dataWatcher.getWatchableObjectByte(COAT));
    }

    /** Number of its texture. */
    public int picture() {
        return coat();
    }

    void setCoat(byte coat) {
        dataWatcher.updateObject(COAT, coat);
    }

    public GroundPose getPose() {
        return GroundPose.of(dataWatcher.getWatchableObjectByte(POSE));
    }

    void setPose(GroundPose pose) {
        dataWatcher.updateObject(POSE, (byte) pose.ordinal());
    }

    /** 1 for an adult, less for the young. */
    public float scale() {
        int stage = dataWatcher.getWatchableObjectByte(STAGE);
        return GROWTH[stage >= 0 && stage < GROWTH.length ? stage : GROWTH.length - 1];
    }

    /** As big as its age says. */
    void grow() {
        dataWatcher.updateObject(
            STAGE,
            (byte) life.vitals()
                .growth());
        fit();
    }

    private void fit() {
        float size = manners.width * scale();
        if (width != size) setSize(size, manners.height * scale());
    }

    // For whoever watches and steers it -----------------------------------------------------------

    @Override
    public String kindName() {
        return manners.species.name;
    }

    @Override
    public String doing() {
        return GroundReport.doing(mind);
    }

    @Override
    public Entity threat() {
        return mind.isRunningAway() ? mind.danger() : null;
    }

    @Override
    public void describe(Sight sight) {
        GroundReport.describe(mind, sight);
        if (isInCover()) sight.with("in_cover", true);
    }

    @Override
    public void follow(Order order) {
        mind.steering()
            .take(order);
    }

    @Override
    public void stop() {
        mind.steering()
            .stop();
    }

    // Every tick -------------------------------------------------------------------------------

    @Override
    public void onLivingUpdate() {
        if (worldObj.isRemote) {
            fit();
            appearance.tick();
        } else {
            life.tick();
        }
        super.onLivingUpdate();
    }

    @Override
    protected void updateAITick() {
        mind.tick();
        if (!swims() && Footing.isInLiquid(this, Wildlife.of(worldObj).look)) getJumpHelper().setJumping();
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        if (getPose().isOffTheGround()) {
            stayWithoutPhysics();
        } else {
            super.moveEntityWithHeading(strafe, forward);
        }
    }

    @Override
    public int getMaxSafePointTries() {
        return manners.deepestStep;
    }

    /** At full speed it would slide over the edge of a hole its path only leads past. */
    @Override
    public void moveEntity(double x, double y, double z) {
        if (worldObj.isRemote || manners.climbs) {
            super.moveEntity(x, y, z);
            return;
        }
        if (hurtTime > 0) edge.letGo();
        double[] step = edge.hold(x, z, boundingBox.minY, support());
        super.moveEntity(step[0], y, step[1]);
    }

    private Support support() {
        if (Footing.isInLiquid(this, Wildlife.of(worldObj).look)) return Support.LIQUID;
        return onGround ? Support.GROUND : Support.NOTHING;
    }

    /** Where it gets on foot in a straight line. */
    Room room() {
        return floor.room();
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        boolean hurt = super.attackEntityFrom(source, amount);
        if (hurt && !worldObj.isRemote) mind.frighten(source.getEntity());
        return hurt;
    }

    /**
     * Up a wall it brushes past the edges of blocks. And a mouse in the mud is not higher than the mud. Only the server
     * deals the damage, and only there anybody may ask what the animals share.
     */
    @Override
    public boolean isEntityInsideOpaqueBlock() {
        if (worldObj.isRemote) return false;
        boolean isOnlyTouching = getPose().isOffTheGround() || Footing.isInTheMud(this, Wildlife.of(worldObj).look);
        return !isOnlyTouching && super.isEntityInsideOpaqueBlock();
    }

    // Saving -----------------------------------------------------------------------------------

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setByte(SAVED_COAT, (byte) coat());
        life.write(tag);
        mind.write(tag);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        if (tag.hasKey(SAVED_COAT)) setCoat(tag.getByte(SAVED_COAT));
        life.read(tag);
        grow();
        mind.read(tag);
    }
}
