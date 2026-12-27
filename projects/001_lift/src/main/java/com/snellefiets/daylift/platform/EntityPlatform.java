package com.snellefiets.daylift.platform;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.ForgeDirection;

import com.snellefiets.daylift.DayLiftItems;
import com.snellefiets.daylift.network.IRidePlatform;
import com.snellefiets.daylift.ride.Journey;
import com.snellefiets.daylift.ride.Pose;
import com.snellefiets.daylift.ride.RideStatus;
import com.snellefiets.daylift.ride.RiderInput;
import com.snellefiets.daylift.ride.Route;
import com.snellefiets.daylift.ride.Stop;
import com.snellefiets.daylift.track.BlockPos;
import com.snellefiets.daylift.track.ITrackPlatform;
import com.snellefiets.daylift.track.StopPoint;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * The platform with its cart, hangs in front of a rail or stands on one in the floor. The whole cart can be clicked and
 * hit, only the plate is solid. Its position is the center of the underside, so when standing still it is always the
 * bottom edge of a block. On the server it is moved by {@link Ride}, on the client by {@link ShownRide}.
 */
public class EntityPlatform extends Entity implements ITrackPlatform, IRidePlatform {

    private static final float HEIGHT = 10.0F / 16.0F;
    /** While riding, the feet of a player are half a block lower than this point. */
    private static final double FEET = 0.5;

    private final Plate plate = new Plate(this);
    /** Only on the server. */
    private final Ride ride = new Ride(this);
    /** Only on the client. */
    private final ShownRide shownRide = new ShownRide(this);
    private final Damage damage = new Damage();

    /** Minecraft needs this constructor when loading and on the client. */
    public EntityPlatform(World world) {
        super(world);
        setSize(1.0F, HEIGHT);
        preventEntitySpawning = true;
        // Visible up to 112 instead of 56 blocks, otherwise it is missing when seen from the top of a high column
        renderDistanceWeight = 2.0;
    }

    /** @param cartFacing where the cart faces on the floor, on the wall always away from it */
    public EntityPlatform(World world, StopPoint stopPoint, ForgeDirection cartFacing) {
        this(world);
        Journey journey = ride.journey();
        journey.attach(new Stop(stopPoint, cartFacing));
        setPose(journey.pose());
    }

    @Override
    protected void entityInit() {}

    /** The block it is in right now. */
    public BlockPos pos() {
        return new BlockPos(
            MathHelper.floor_double(posX),
            MathHelper.floor_double(posY + Plate.SAME_HEIGHT),
            MathHelper.floor_double(posZ));
    }

    public void setPose(Pose pose) {
        rotationYaw += MathHelper.wrapAngleTo180_float(pose.yaw - rotationYaw);
        setPosition(pose.x, pose.y, pose.z);
    }

    /** Only on the server. */
    public Ride ride() {
        return ride;
    }

    /** Only on the client. */
    public ShownRide shownRide() {
        return shownRide;
    }

    public Plate plate() {
        return plate;
    }

    // region Boxes

    /** Only the plate is solid, the walls of the cart are only for the looks. */
    @Override
    public AxisAlignedBB getBoundingBox() {
        return plate.box();
    }

    @Override
    public boolean canBeCollidedWith() {
        return !isDead;
    }

    /** Without any extra, so that the rail behind it is easy to hit. */
    @Override
    public float getCollisionBorderSize() {
        return 0.0F;
    }

    @Override
    protected boolean canTriggerWalking() {
        return false;
    }

    /** It needs this much room upwards right now. */
    double heightWithRider() {
        return riddenByEntity == null ? HEIGHT : Plate.THICKNESS + riddenByEntity.height;
    }

    /** Called by Minecraft every tick for every player that touches the platform. */
    @Override
    public void onCollideWithPlayer(EntityPlayer player) {
        if (!(player instanceof EntityPlayerMP mp)) return;
        if (plate.carries(mp)) SolidGround.isUnder(mp);
        ride.touched(mp);
    }

    // endregion
    // region Asked by the track and by the packets

    @Override
    public StopPoint lastStop() {
        return ride.lastStop();
    }

    @Override
    public boolean isCalled() {
        return ride.isCalled();
    }

    @Override
    public boolean isCalledTo(StopPoint stopPoint) {
        return ride.isCalledTo(stopPoint);
    }

    @Override
    public boolean isOccupied() {
        return plate.isOccupied();
    }

    @Override
    public void checkRail() {
        ride.checkRail();
    }

    @Override
    public void steer(EntityPlayerMP player, RiderInput input) {
        ride.control()
            .steer(player, input);
    }

    @Override
    public void showTo(EntityPlayerMP player) {
        ride.sync()
            .showTo(player);
    }

    @Override
    public void receive(Route route, RideStatus status) {
        shownRide.prediction()
            .receive(route, status);
    }

    // endregion
    // region Riding

    @Override
    public boolean interactFirst(EntityPlayer player) {
        // Machines that click like a player cannot ride
        if (player.isSneaking() || player instanceof FakePlayer) return false;
        // The ride notices everything else in the next tick
        if (!worldObj.isRemote && riddenByEntity == null) player.mountEntity(this);
        return true;
    }

    /** The rider stands in the cart. */
    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    public double getMountedYOffset() {
        return Plate.THICKNESS + FEET;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (worldObj.isRemote) {
            shownRide.tick();
            return;
        }
        damage.recover();
        ride.tick();
    }

    /**
     * Comes after {@link #onUpdate()} in every tick, in between Minecraft has remembered where the rider was looking
     * before.
     */
    @Override
    public void updateRiderPosition() {
        super.updateRiderPosition();
        if (worldObj.isRemote) shownRide.turnRider();
    }

    /**
     * Position from the server. As soon as the route is known, the client knows it more precisely by itself. Minecraft
     * would put it there at once, push it out of blocks and show it 1/64 too high after long jumps.
     */
    @Override
    @SideOnly(Side.CLIENT)
    public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int steps) {
        if (!shownRide.isKnown()) setPosition(x, y, z);
    }

    // endregion
    // region Breaking

    /** Explosions arrive here too. */
    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (worldObj.isRemote || isDead) return true;
        if (isEntityInvulnerable()) return false;
        damage.add(amount);
        if (source.getEntity() instanceof EntityPlayer player && player.capabilities.isCreativeMode) {
            setDead();
        } else if (damage.isBroken()) {
            dropOut();
        }
        return true;
    }

    /** It becomes an item. */
    void dropOut() {
        if (isDead) return;
        setDead();
        entityDropItem(new ItemStack(DayLiftItems.platform), 0.0F);
    }

    @Override
    public void setDead() {
        if (!worldObj.isRemote) ride.end();
        super.setDead();
    }

    @Override
    public ItemStack getPickedResult(MovingObjectPosition target) {
        return new ItemStack(DayLiftItems.platform);
    }

    // endregion
    // region Saving

    /** Even with a rider it stays in the chunk. Saved with the player, there would be two of it after logging in. */
    @Override
    public boolean writeToNBTOptional(NBTTagCompound nbt) {
        if (isDead) return false;
        nbt.setString("id", getEntityString());
        writeToNBT(nbt);
        return true;
    }

    @Override
    public boolean writeMountToNBT(NBTTagCompound nbt) {
        return false;
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound nbt) {
        ride.read(nbt);
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound nbt) {
        // WAILA also writes on the client when looking at it, and there is no ride there
        if (!worldObj.isRemote) ride.write(nbt);
    }

    // endregion
}
