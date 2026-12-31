package com.snellefiets.daycreatures.bird;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import com.snellefiets.daycreatures.life.AnimalLife;
import com.snellefiets.daycreatures.life.Inhabitant;
import com.snellefiets.daycreatures.life.LifeTask;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.mind.Temperament;

/** A crow, see {@link BirdKind#CROW}. It only visits the players, and the world remembers where it nests. */
public class EntityCrow extends EntityBird implements Inhabitant, BirdLife.Settled {

    private final BirdLife life = new BirdLife(this, Species.CROW);

    public EntityCrow(World world) {
        super(world, BirdKind.CROW);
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
    public void onLivingUpdate() {
        if (!worldObj.isRemote) life.tick();
        super.onLivingUpdate();
    }

    /** It flies home. */
    @Override
    void vanish() {
        life.leave();
    }

    @Override
    protected boolean isPartOfTheWorld() {
        return super.isPartOfTheWorld() || LifeTask.goesOn(worldObj);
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
        return getPose() == BirdPose.SLEEP;
    }

    @Override
    public AnimalLife another() {
        return new EntityCrow(worldObj).life();
    }

    /** It is far away from home anyway. */
    @Override
    public void moves() {}

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        life.write(tag);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        life.read(tag);
    }
}
