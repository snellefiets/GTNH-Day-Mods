package com.snellefiets.daycreatures.ground;

import net.minecraft.init.Items;
import net.minecraft.world.World;

import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.place.Hunters.Hunter;

/** Lives where woods and meadows meet. Hunts mice, hares and careless squirrels, and stays away from humans. */
public class EntityFox extends EntityGroundAnimal implements Hunter {

    /** What it carries in its mouth: 0 for nothing, otherwise the number of the species plus one. */
    private static final int CATCH = 19;

    private final Hunt hunt = new Hunt(this);

    public EntityFox(World world) {
        super(world, Manners.FOX);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataWatcher.addObject(CATCH, (byte) 0);
    }

    @Override
    EntityGroundAnimal another() {
        return new EntityFox(worldObj);
    }

    @Override
    Hunt hunt() {
        return hunt;
    }

    @Override
    public boolean isHardToSee() {
        GroundPose pose = getPose();
        return pose == GroundPose.STALK || pose == GroundPose.LISTEN || pose == GroundPose.SLEEP;
    }

    /** A mouse does not hear it while it comes down from above. */
    @Override
    public boolean isSilent() {
        return getPose() == GroundPose.POUNCE;
    }

    /** {@code null} for nothing. */
    public Species carried() {
        int number = dataWatcher.getWatchableObjectByte(CATCH);
        return number <= 0 || number > Species.values().length ? null : Species.values()[number - 1];
    }

    /** @param prey {@code null} for nothing */
    void carry(Species prey) {
        dataWatcher.updateObject(CATCH, (byte) (prey == null ? 0 : prey.ordinal() + 1));
    }

    @Override
    protected void dropFewItems(boolean byPlayer, int looting) {
        if (byPlayer && scale() == 1 && rand.nextBoolean()) dropItem(Items.leather, 1);
    }
}
