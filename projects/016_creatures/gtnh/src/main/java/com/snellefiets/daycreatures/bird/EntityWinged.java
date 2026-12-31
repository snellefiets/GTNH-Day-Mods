package com.snellefiets.daycreatures.bird;

import java.util.Locale;

import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.snellefiets.daycreatures.animal.EntitySmallAnimal;
import com.snellefiets.daycreatures.mind.Sociable;
import com.snellefiets.daycreatures.order.Doing;
import com.snellefiets.daycreatures.order.Order;
import com.snellefiets.daycreatures.order.Steerable;
import com.snellefiets.daycreatures.place.Shelter;
import com.snellefiets.daylib.api.control.Sight;

/** The body of every bird. Minecraft's physics are always off, whoever thinks for it puts it where it belongs. */
public abstract class EntityWinged extends EntitySmallAnimal implements Sociable, Steerable {

    private static final int POSE = 16;
    /** Where its feet are while it stands. Minecraft rounds positions, and then it would float above a fence. */
    private static final int HEIGHT = 17;
    private static final double ROUNDED = 0.3;
    /** What the server tells the clients. Minecraft itself uses lower numbers. */
    private static final byte SCOLDS = 60;
    /** Two hearts. */
    private static final int HEALTH = 4;
    /** Minecraft draws an entity up to its size in blocks times this. */
    private static final double DRAWN = 64;

    public final BirdKind kind;
    private final BirdAppearance appearance;
    /** Where it looked before Minecraft came and levelled it, in degrees. */
    private float pitch;
    private float headYaw;
    final FlightOrder told = new FlightOrder(this);

    protected EntityWinged(World world, BirdKind kind) {
        super(world);
        this.kind = kind;
        setSize(kind.width, kind.height);
        renderDistanceWeight = kind.visible / (boundingBox.getAverageEdgeLength() * DRAWN);
        appearance = new BirdAppearance(this);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(POSE, (byte) 0);
        dataWatcher.addObject(HEIGHT, 0F);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(HEALTH);
    }

    // For whoever watches and steers it -----------------------------------------------------------

    @Override
    public String kindName() {
        return kind.name()
            .toLowerCase(Locale.ROOT);
    }

    @Override
    public String doing() {
        if (told.order() != null) return told.order().kind.doing;
        return switch (getPose()) {
            case FLY -> isFleeing() ? Order.Kind.FLEE.doing : Doing.FLIES;
            case GROUND -> Doing.SEEKS_FOOD;
            case EAT -> Order.Kind.EAT.doing;
            case SLEEP -> Doing.SLEEPS;
            case PREEN -> Doing.PREENS;
            case SIT -> Doing.SITS;
        };
    }

    abstract boolean isFleeing();

    /** @param by may be {@code null} */
    abstract void frighten(Entity by);

    /** It only remembers where that was. */
    @Override
    public Entity threat() {
        return null;
    }

    @Override
    public void describe(Sight sight) {
        if (told.order() != null) sight.with("order", told.order().kind.command());
    }

    @Override
    public void follow(Order order) {
        if (isUnderARoof()) throw new IllegalArgumentException("it is under a roof and cannot take off there");
        if (order.kind == Order.Kind.GO_TO) {
            told.take(order);
        } else {
            frighten(order.enemyOf(this));
        }
    }

    /** There it stays where it is. */
    boolean isUnderARoof() {
        int x = MathHelper.floor_double(posX);
        int y = MathHelper.floor_double(posY);
        int z = MathHelper.floor_double(posZ);
        return Shelter.covered(Aviary.of(worldObj).look, x, y, z);
    }

    @Override
    public void stop() {
        told.stop();
    }

    // How it looks --------------------------------------------------------------------------------

    public BirdPose getPose() {
        return BirdPose.of(dataWatcher.getWatchableObjectByte(POSE));
    }

    void setPose(BirdPose pose) {
        dataWatcher.updateObject(POSE, (byte) pose.ordinal());
    }

    void setHeight(double height) {
        dataWatcher.updateObject(HEIGHT, (float) height);
    }

    /** Everybody close by can hear it. */
    void scold() {
        worldObj.setEntityState(this, SCOLDS);
    }

    @Override
    public void handleHealthUpdate(byte state) {
        if (state == SCOLDS) {
            appearance.scold();
        } else {
            super.handleHealthUpdate(state);
        }
    }

    public BirdAppearance appearance() {
        return appearance;
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (!worldObj.isRemote) return;
        float height = dataWatcher.getWatchableObjectFloat(HEIGHT);
        if (getPose() != BirdPose.FLY && Math.abs(posY - height) < ROUNDED) setPosition(posX, height, posZ);
        appearance.tick();
    }

    @Override
    public void moveEntityWithHeading(float strafe, float forward) {
        stayWithoutPhysics();
    }

    /** What it does in this tick. */
    abstract void act();

    @Override
    protected final void updateAITick() {
        told.tick();
        act();
        pitch = rotationPitch;
        headYaw = rotationYawHead;
    }

    /** At the end Minecraft would turn the head straight again. */
    @Override
    protected final void updateAITasks() {
        super.updateAITasks();
        rotationPitch = pitch;
        rotationYawHead = headYaw;
    }

    /** The body looks where the nose points, Minecraft would let it follow later. */
    @Override
    protected float func_110146_f(float yaw, float distance) {
        renderYawOffset = rotationYaw;
        return distance;
    }

    /** It gets out of a block by itself. */
    @Override
    public boolean isEntityInsideOpaqueBlock() {
        return false;
    }
}
