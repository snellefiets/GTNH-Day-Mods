package com.snellefiets.daycreatures.bird;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.DayCreaturesEntities;
import com.snellefiets.daycreatures.life.AnimalLife;
import com.snellefiets.daycreatures.life.Inhabitant;
import com.snellefiets.daycreatures.life.LifeTask;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.mind.Temperament;

/** A crow, see {@link BirdKind#CROW}. It only visits the players, and the world remembers where it nests. */
public class EntityCrow extends EntityBird implements Inhabitant, BirdLife.Settled {

    private final BirdLife life = new BirdLife(this, Species.CROW);

    public EntityCrow(Level world) {
        super(DayCreaturesEntities.CROW, world, BirdKind.CROW);
    }

    @Override
    public Species species() {
        return Species.CROW;
    }

    @Override
    public BirdLife life() {
        return life;
    }

    @Override
    public void aiStep() {
        if (!level().isClientSide()) life.tick();
        super.aiStep();
    }

    /** It flies home. */
    @Override
    void vanish() {
        life.leave();
    }

    @Override
    protected boolean isPartOfTheWorld() {
        return super.isPartOfTheWorld() || LifeTask.goesOn(level());
    }

    // Its life -----------------------------------------------------------------------------------

    @Override
    public Temperament temperament() {
        return mind().nature()
            .temperament();
    }

    @Override
    public void setTemperament(Temperament temperament) {
        mind().nature()
            .setTemperament(temperament);
    }

    @Override
    public boolean isAsleep() {
        return pose() == BirdPose.SLEEP;
    }

    @Override
    public AnimalLife another() {
        return new EntityCrow(level()).life();
    }

    /** It is far away from home anyway. */
    @Override
    public void moves() {}

    @Override
    protected void save(CompoundTag tag) {
        super.save(tag);
        life.write(tag);
    }

    @Override
    protected void load(CompoundTag tag) {
        super.load(tag);
        life.read(tag);
    }
}
