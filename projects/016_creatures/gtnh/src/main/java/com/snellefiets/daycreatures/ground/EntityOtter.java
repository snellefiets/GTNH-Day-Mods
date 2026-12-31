package com.snellefiets.daycreatures.ground;

import net.minecraft.world.World;

import com.snellefiets.daycreatures.order.Doing;

/** Lives in rivers and lakes: dives for fish, eats on its back and sleeps on it too. On land it only has a look. */
public class EntityOtter extends EntityGroundAnimal {

    /** Both only on the server, {@code null} until it is in a world. */
    private Swimmer swimmer;
    private WaterSpots waterSpots;
    private final OtterMotion motion = new OtterMotion(this);

    public EntityOtter(World world) {
        super(world, Manners.OTTER);
    }

    @Override
    EntityGroundAnimal another() {
        return new EntityOtter(worldObj);
    }

    @Override
    Moves createMoves() {
        return new OtterMoves(this);
    }

    Swimmer swimmer() {
        if (swimmer == null) swimmer = new Swimmer(this);
        return swimmer;
    }

    WaterSpots waterSpots() {
        if (waterSpots == null) waterSpots = new WaterSpots(this);
        return waterSpots;
    }

    /** How it lies in the water. Only for whoever draws it. */
    public OtterMotion motion() {
        return motion;
    }

    @Override
    boolean swims() {
        return worldObj.isRemote ? getPose().isInWater() : swimmer().isInWater();
    }

    @Override
    public void onLivingUpdate() {
        super.onLivingUpdate();
        if (worldObj.isRemote) motion.tick();
    }

    @Override
    protected void updateAITick() {
        // The water may be gone while it makes up its mind. Then it falls to the ground
        if (getPose().isInWater() && !swims()) setPose(GroundPose.STAND);
        super.updateAITick();
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    /** It decides itself how far it lets itself be carried. */
    @Override
    public boolean isPushedByWater() {
        return false;
    }

    @Override
    public String doing() {
        String doing = super.doing();
        if (!doing.equals(Doing.LOOKS_AROUND)) return doing;
        switch (getPose()) {
            case SWIM:
                return Doing.SWIMS;
            case DIVE:
                return Doing.DIVES;
            case FLOAT:
                return Doing.FLOATS;
            default:
                return doing;
        }
    }
}
