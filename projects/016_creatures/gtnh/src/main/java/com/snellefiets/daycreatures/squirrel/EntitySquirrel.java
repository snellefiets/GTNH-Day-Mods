package com.snellefiets.daycreatures.squirrel;

import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import com.snellefiets.daycreatures.animal.EntitySmallAnimal;
import com.snellefiets.daycreatures.life.Inhabitant;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.life.Vitals;
import com.snellefiets.daycreatures.mind.Member;
import com.snellefiets.daycreatures.order.Doing;
import com.snellefiets.daycreatures.order.Order;
import com.snellefiets.daycreatures.order.Steerable;
import com.snellefiets.daylib.api.control.Sight;

/**
 * A squirrel. On the ground it moves like any animal. In a tree Minecraft's physics are off, and {@link SquirrelMind}
 * puts it where it belongs, that is what lets it climb bark and slip through leaves.
 */
public class EntitySquirrel extends EntitySmallAnimal implements Inhabitant, Steerable {

    /** Saved worlds know it by this name, it must never change. */
    private static final String SAVED_FUR = "Fur";

    /** Of an adult, in blocks. */
    private static final float SIZE = 0.35F;
    /** From the middle of an adult to the bark while it climbs. */
    public static final double BARK_DISTANCE = 0.19;
    /** How big it is as a newborn, one round later, and for the rest of its life. */
    private static final float[] GROWTH = { 0.5F, 0.75F, 1 };

    private static final int FUR = 16;
    private static final int POSE = 17;
    /** Bits 0 to 2: side of the trunk, see {@link #SIDES}. Bit 3: in a tree, physics are off. */
    private static final int HOLD = 18;
    private static final int ATTACHED = 8;
    /** Index in {@link #GROWTH}. */
    private static final int STAGE = 19;
    /** Directions from the animal to the trunk. */
    private static final int[][] SIDES = { { 0, 0 }, { 0, 1 }, { -1, 0 }, { 0, -1 }, { 1, 0 } };

    private final SquirrelMind mind = new SquirrelMind(this);
    private final SquirrelLife life = new SquirrelLife(this);
    private final Appearance appearance = new Appearance(this);
    /** As it was before Minecraft came and levelled it, in degrees. */
    private float pitch;

    public EntitySquirrel(World world) {
        super(world);
        setSize(SIZE, SIZE);
        stepHeight = 0.6F;
        getNavigator().setAvoidsWater(true);
        getNavigator().setCanSwim(true);
        getNavigator().setEnterDoors(false);
        if (world != null && !world.isRemote) setFur(Fur.roll(rand));
    }

    // For whoever watches and steers it -----------------------------------------------------------

    @Override
    public String kindName() {
        return species().name;
    }

    @Override
    public String doing() {
        return mind.mission.order() == null ? Doing.of(mind.goal()) : mind.mission.order().kind.doing;
    }

    /** It only remembers where that was. */
    @Override
    public Entity threat() {
        return null;
    }

    @Override
    public void describe(Sight sight) {
        Order order = mind.mission.order();
        if (order != null) sight.with("order", order.kind.command());
        if (isAttached()) sight.with("in_a_tree", true);
    }

    @Override
    public void follow(Order order) {
        if (order.kind == Order.Kind.GO_TO) {
            mind.go(order);
        } else {
            mind.frighten(order.enemyOf(this));
        }
    }

    @Override
    public void stop() {
        mind.stop();
    }

    // What the clients know -----------------------------------------------------------------------

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(FUR, (byte) 0);
        dataWatcher.addObject(POSE, (byte) 0);
        dataWatcher.addObject(HOLD, (byte) 0);
        dataWatcher.addObject(STAGE, (byte) (GROWTH.length - 1));
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(4);
        getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3);
        getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(20);
    }

    // State ------------------------------------------------------------------------------------

    public SquirrelMind mind() {
        return mind;
    }

    public Fur getFur() {
        return Fur.of(dataWatcher.getWatchableObjectByte(FUR));
    }

    public void setFur(Fur fur) {
        dataWatcher.updateObject(FUR, (byte) fur.ordinal());
    }

    public Pose getPose() {
        return Pose.of(dataWatcher.getWatchableObjectByte(POSE));
    }

    void setPose(Pose pose) {
        dataWatcher.updateObject(POSE, (byte) pose.ordinal());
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

    /** 1 for an adult, less for the young. */
    public float scale() {
        int stage = dataWatcher.getWatchableObjectByte(STAGE);
        return GROWTH[stage >= 0 && stage < GROWTH.length ? stage : GROWTH.length - 1];
    }

    /** From its middle to the bark while it climbs. */
    public double barkDistance() {
        return BARK_DISTANCE * scale();
    }

    /** As big as its age says. */
    void grow() {
        dataWatcher.updateObject(STAGE, (byte) vitals().growth());
        fit();
    }

    private void fit() {
        float size = SIZE * scale();
        if (width != size) setSize(size, size);
    }

    /** In a tree, where it does not fall. */
    public boolean isAttached() {
        return (dataWatcher.getWatchableObjectByte(HOLD) & ATTACHED) != 0;
    }

    private int[] side() {
        int side = dataWatcher.getWatchableObjectByte(HOLD) & 7;
        return SIDES[side < SIDES.length ? side : 0];
    }

    boolean isOnBark() {
        return (dataWatcher.getWatchableObjectByte(HOLD) & 7) != 0;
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
        dataWatcher.updateObject(HOLD, (byte) hold);
        if (!getNavigator().noPath()) getNavigator().clearPathEntity();
        motionX = motionY = motionZ = 0;
        onGround = false;
    }

    /** Lets go. From here on it falls or walks. */
    void detach() {
        dataWatcher.updateObject(HOLD, (byte) 0);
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
        pitch = rotationPitch;
        if (!isAttached() && Rescue.isInLiquid(mind)) getJumpHelper().setJumping();
    }

    /** At the end Minecraft would level its head, but in a leap the whole body follows the curve. */
    @Override
    protected void updateAITasks() {
        super.updateAITasks();
        if (getPose() == Pose.LEAP) rotationPitch = pitch;
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        if (!isAttached()) {
            super.moveEntityWithHeading(strafe, forward);
            return;
        }
        stayWithoutPhysics();
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        boolean hurt = super.attackEntityFrom(source, amount);
        if (hurt && !worldObj.isRemote) mind.frighten(source.getEntity());
        return hurt;
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (!worldObj.isRemote) detach();
    }

    /** On its way through a crown it brushes past the edges of logs. It never heals, so four of them would kill it. */
    @Override
    public boolean isEntityInsideOpaqueBlock() {
        return !isAttached() && super.isEntityInsideOpaqueBlock();
    }

    // Saving -----------------------------------------------------------------------------------

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setByte(SAVED_FUR, (byte) getFur().ordinal());
        life.write(tag);
        mind.write(tag);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        if (tag.hasKey(SAVED_FUR)) setFur(Fur.of(tag.getByte(SAVED_FUR)));
        life.read(tag);
        grow();
        mind.read(tag);
    }

}
