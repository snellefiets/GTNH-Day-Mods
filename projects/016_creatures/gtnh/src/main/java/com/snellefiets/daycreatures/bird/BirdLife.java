package com.snellefiets.daycreatures.bird;

import net.minecraft.nbt.NBTTagCompound;

import com.snellefiets.daycreatures.life.AnimalLife;
import com.snellefiets.daycreatures.life.Individual;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.life.Surroundings;
import com.snellefiets.daycreatures.life.Traits;
import com.snellefiets.daycreatures.mind.Temperament;
import com.snellefiets.daycreatures.mind.Weights;
import com.snellefiets.daycreatures.place.Arrival;
import com.snellefiets.daycreatures.place.Wildlife;

/** The life of a bird the world remembers. Its home is around the tree it nests in. */
public final class BirdLife extends AnimalLife {

    /** What each of these birds does in its own way. */
    interface Settled {

        Temperament temperament();

        void setTemperament(Temperament temperament);

        boolean isAsleep();

        /** Another one of its kind, not in the world yet. */
        AnimalLife another();

        /** It lives somewhere else from now on. */
        void moves();
    }

    // Names in the saved world, they must never change
    private static final String NEST_X = "NestX";
    private static final String NEST_Z = "NestZ";

    /** Trees this close to its home count, in blocks. */
    private static final int REACH = (int) Weights.FOOD;

    private final EntityWinged bird;
    private final Settled ways;
    private double[] home;

    <B extends EntityWinged & Settled> BirdLife(B bird, Species species) {
        super(bird, species);
        this.bird = bird;
        ways = bird;
    }

    @Override
    public double[] home() {
        if (home == null) home = new double[] { bird.posX, bird.posZ };
        return home;
    }

    @Override
    protected void setHome(double[] home) {
        this.home = home;
    }

    @Override
    protected Surroundings surroundings() {
        return Wildlife.of(bird.worldObj);
    }

    @Override
    protected Traits traits() {
        return new Traits((byte) 0, ways.temperament());
    }

    @Override
    protected void setTraits(Traits traits) {
        ways.setTemperament(traits.temperament);
    }

    /** The young ones look like the old ones. */
    @Override
    protected void grow() {}

    @Override
    protected boolean isAsleep() {
        return ways.isAsleep();
    }

    @Override
    protected boolean isInNest() {
        return ways.isAsleep();
    }

    @Override
    protected AnimalLife childBeside() {
        AnimalLife young = ways.another();
        young.animal()
            .setLocationAndAngles(bird.posX, bird.posY, bird.posZ, bird.rotationYaw, 0);
        return young;
    }

    @Override
    protected void setsOut(Individual decided) {
        home = new double[] { decided.goalX, decided.goalZ };
        ways.moves();
    }

    @Override
    protected void staysHome() {}

    @Override
    protected boolean isHomeless() {
        return false;
    }

    /** Somebody may have cut down its trees. */
    @Override
    protected void lookAround() {
        Wildlife wildlife = Wildlife.of(bird.worldObj);
        double x = home()[0];
        double z = home()[1];
        // It may be far away from home right now
        if (!Arrival.isLoaded(wildlife, x, z, REACH) || !wildlife.atlas.ready(x, z, REACH)) return;
        vitals().trees = wildlife.atlas.near(x, z, REACH)
            .size();
    }

    @Override
    public void write(NBTTagCompound tag) {
        super.write(tag);
        tag.setDouble(NEST_X, home()[0]);
        tag.setDouble(NEST_Z, home()[1]);
    }

    @Override
    public void read(NBTTagCompound tag) {
        super.read(tag);
        if (tag.hasKey(NEST_X)) home = new double[] { tag.getDouble(NEST_X), tag.getDouble(NEST_Z) };
    }
}
