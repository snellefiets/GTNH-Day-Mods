package com.snellefiets.daycreatures.ground;

import com.snellefiets.daycreatures.life.AnimalLife;
import com.snellefiets.daycreatures.life.Individual;
import com.snellefiets.daycreatures.life.Surroundings;
import com.snellefiets.daycreatures.life.Traits;
import com.snellefiets.daycreatures.place.Wildlife;

/** The life of an animal of the ground. Its young are born where it rests. */
public final class GroundLife extends AnimalLife {

    /** From the parent to its newborn, in blocks. */
    private static final double BESIDE = 0.2;

    private final EntityGroundAnimal animal;

    GroundLife(EntityGroundAnimal animal) {
        super(animal, animal.manners.species);
        this.animal = animal;
    }

    private Range range() {
        return animal.mind()
            .range();
    }

    @Override
    public double[] home() {
        return range().home();
    }

    @Override
    protected void setHome(double[] home) {
        range().setHome(home);
    }

    @Override
    protected Surroundings surroundings() {
        return Wildlife.of(animal.worldObj);
    }

    @Override
    protected Traits traits() {
        return new Traits(
            (byte) animal.coat(),
            animal.mind()
                .mood().temperament);
    }

    @Override
    protected void setTraits(Traits traits) {
        animal.setCoat(traits.coat);
        animal.mind()
            .mood().temperament = traits.temperament;
    }

    @Override
    protected void grow() {
        animal.grow();
    }

    @Override
    protected boolean isAsleep() {
        return animal.mind()
            .isResting();
    }

    @Override
    protected boolean isInNest() {
        return animal.onGround || animal.swims();
    }

    @Override
    protected AnimalLife childBeside() {
        EntityGroundAnimal young = animal.another();
        double angle = animal.getRNG()
            .nextDouble() * Math.PI
            * 2;
        young.setLocationAndAngles(
            animal.posX + Math.cos(angle) * BESIDE,
            animal.posY,
            animal.posZ + Math.sin(angle) * BESIDE,
            animal.rotationYaw,
            0);
        return young.life();
    }

    @Override
    protected void setsOut(Individual decided) {
        range().moveTo(new double[] { decided.goalX, decided.goalZ });
    }

    @Override
    protected void staysHome() {}

    @Override
    protected boolean isHomeless() {
        return false;
    }
}
