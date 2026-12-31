package com.snellefiets.daycreatures.squirrel;

import java.util.Random;

import com.snellefiets.daycreatures.life.AnimalLife;
import com.snellefiets.daycreatures.life.Decision;
import com.snellefiets.daycreatures.life.Individual;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.life.Surroundings;
import com.snellefiets.daycreatures.life.Traits;
import com.snellefiets.daycreatures.mind.Weights;
import com.snellefiets.daycreatures.place.Wildlife;
import com.snellefiets.daycreatures.tree.TreeAtlas;

/** The life of a squirrel: its home is around a tree, and its young are born in a crown. */
public final class SquirrelLife extends AnimalLife {

    /** From the parent to its newborn, in blocks. */
    private static final double BESIDE = 0.3;

    private final EntitySquirrel animal;

    SquirrelLife(EntitySquirrel animal) {
        super(animal, Species.SQUIRREL);
        this.animal = animal;
    }

    private Roaming roaming() {
        return animal.mind()
            .roaming();
    }

    @Override
    public double[] home() {
        return roaming().home();
    }

    @Override
    protected void setHome(double[] home) {
        roaming().setHome(home[0], home[1]);
    }

    @Override
    protected Surroundings surroundings() {
        return Wildlife.of(animal.worldObj);
    }

    @Override
    protected Traits traits() {
        return new Traits(
            (byte) animal.getFur()
                .ordinal(),
            animal.mind()
                .temperament());
    }

    @Override
    protected void setTraits(Traits traits) {
        animal.setFur(Fur.of(traits.coat));
        animal.mind()
            .setTemperament(traits.temperament);
    }

    @Override
    protected void grow() {
        animal.grow();
    }

    @Override
    protected boolean isAsleep() {
        return animal.getPose() == Pose.SLEEP;
    }

    @Override
    protected boolean isInNest() {
        return animal.mind()
            .sitsInCrown();
    }

    /** Still on the same leaf. */
    @Override
    protected AnimalLife childBeside() {
        Random random = animal.getRNG();
        EntitySquirrel young = new EntitySquirrel(animal.worldObj);
        young.mind()
            .settle(animal.mind().grip.tree(), animal.mind().grip.lane());
        double angle = random.nextDouble() * Math.PI * 2;
        young.setPosition(animal.posX + Math.cos(angle) * BESIDE, animal.posY, animal.posZ + Math.sin(angle) * BESIDE);
        young.setPose(animal.getPose());
        return young.life();
    }

    @Override
    protected void setsOut(Individual decided) {
        if (decided.decision == Decision.MOVE_ON) {
            roaming().moveTo(decided);
        } else {
            roaming().visit(decided);
        }
    }

    @Override
    protected void staysHome() {
        animal.mind()
            .spreading()
            .settle();
    }

    @Override
    protected boolean isHomeless() {
        return animal.mind()
            .spreading()
            .isHomeless();
    }

    /** Counts the trees at home. */
    @Override
    public void lookAround() {
        TreeAtlas atlas = animal.mind()
            .wildlife().atlas;
        double[] home = home();
        int trees = atlas.near(home[0], home[1], Weights.FOOD)
            .size();
        // Never less than before while the wood is still being looked at
        boolean known = atlas.ready(home[0], home[1], (int) Weights.FOOD);
        if (known || trees > vitals().trees) vitals().trees = trees;
    }
}
