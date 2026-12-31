package com.snellefiets.daycreatures.ground;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.DayCreaturesEntities;

/** Lives in rivers and lakes: dives for fish, eats on its back and sleeps on it too. On land it only has a look. */
public class EntityOtter extends EntityGroundAnimal {

    /** Both only on the server, {@code null} until it is in a world. */
    private Swimmer swimmer;
    private WaterSpots waterSpots;
    private final OtterMotion motion = new OtterMotion(this);

    public EntityOtter(Level world) {
        super(DayCreaturesEntities.OTTER, world, Manners.OTTER);
    }

    @Override
    EntityGroundAnimal another() {
        return new EntityOtter(level());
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
        return level().isClientSide() ? pose().isInWater() : swimmer().isInWater();
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide()) motion.tick();
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        // The water may be gone while it makes up its mind. Then it falls to the ground
        if (pose().isInWater() && !swims()) setPose(GroundPose.STAND);
        super.customServerAiStep(level);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    /** It decides itself how far it lets itself be carried. */
    @Override
    public boolean isPushedByFluid() {
        return false;
    }
}
