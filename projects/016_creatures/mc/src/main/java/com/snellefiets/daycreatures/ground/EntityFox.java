package com.snellefiets.daycreatures.ground;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.DayCreaturesEntities;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.place.Hunters.Hunter;

/** Lives where woods and meadows meet. Hunts mice, hares and careless squirrels, and stays away from humans. */
public class EntityFox extends EntityGroundAnimal implements Hunter {

    /** What it carries in its mouth: 0 for nothing, otherwise the number of the species plus one. */
    private static final EntityDataAccessor<Byte> CATCH = SynchedEntityData
        .defineId(EntityFox.class, EntityDataSerializers.BYTE);

    private final Hunt hunt = new Hunt(this);

    public EntityFox(Level world) {
        super(DayCreaturesEntities.FOX, world, Manners.FOX);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder data) {
        super.defineSynchedData(data);
        data.define(CATCH, (byte) 0);
    }

    @Override
    EntityGroundAnimal another() {
        return new EntityFox(level());
    }

    @Override
    Hunt hunt() {
        return hunt;
    }

    @Override
    public boolean isHardToSee() {
        GroundPose pose = pose();
        return pose == GroundPose.STALK || pose == GroundPose.LISTEN || pose == GroundPose.SLEEP;
    }

    /** A mouse does not hear it while it comes down from above. */
    @Override
    public boolean isSilent() {
        return pose() == GroundPose.POUNCE;
    }

    /** {@code null} for nothing. */
    public Species carried() {
        int number = entityData.get(CATCH);
        return number <= 0 || number > Species.values().length ? null : Species.values()[number - 1];
    }

    /** @param prey {@code null} for nothing */
    void carry(Species prey) {
        entityData.set(CATCH, (byte) (prey == null ? 0 : prey.ordinal() + 1));
    }

    @Override
    protected void dropFewItems(ServerLevel level, boolean byPlayer) {
        if (byPlayer && scale() == 1 && dice().nextBoolean()) spawnAtLocation(level, Items.LEATHER);
    }
}
