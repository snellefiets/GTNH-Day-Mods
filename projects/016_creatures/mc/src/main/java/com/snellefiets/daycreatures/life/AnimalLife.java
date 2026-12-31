package com.snellefiets.daycreatures.life;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.animal.EntitySmallAnimal;

/** What becomes of one animal from round to round, from its birth to the day it is gone. */
public abstract class AnimalLife {

    /** A wild one that was asleep with its chunk for longer than this is gone when somebody comes back. */
    private static final int GONE_TICKS = 200;
    private static final int NEVER_SAVED = -1;
    private static final String LAST_SEEN = "LastSeen";
    private static final float UNEATEN = 1;

    private final EntitySmallAnimal animal;
    private final Species species;
    private Vitals vitals;
    private boolean joined;
    /** World time when it was saved. */
    private long lastSeen = NEVER_SAVED;
    private double loadedX;
    private double loadedZ;

    protected AnimalLife(EntitySmallAnimal animal, Species species) {
        this.animal = animal;
        this.species = species;
        vitals = Vitals.settler(species, animal.level() == null ? 0 : now(), animal.dice());
    }

    // What each species does in its own way ------------------------------------------------------

    /** The middle of its home as x and z. */
    public abstract double[] home();

    protected abstract void setHome(double[] home);

    protected abstract Traits traits();

    protected abstract void setTraits(Traits traits);

    /** Makes it as big as its age says. */
    protected abstract void grow();

    protected abstract boolean isAsleep();

    /** Is it somewhere where it can have young? */
    protected abstract boolean isInNest();

    /** A new animal of its kind right beside it, not in the world yet. */
    protected abstract AnimalLife childBeside();

    /** It goes to a new home or to see somebody. */
    protected abstract void setsOut(Individual decided);

    /** Nothing takes it away. */
    protected abstract void staysHome();

    /** There was no room for it where it came from, and it has not found a new place yet. */
    protected abstract boolean isHomeless();

    protected abstract Surroundings surroundings();

    /** Has a look at its home. Asked before each round, and when it leaves the world. */
    protected void lookAround() {}

    // State ------------------------------------------------------------------------------------

    public final EntitySmallAnimal animal() {
        return animal;
    }

    public final Vitals vitals() {
        return vitals;
    }

    private Level world() {
        return animal.level();
    }

    private long now() {
        return animal.level()
            .getGameTime();
    }

    public final long today() {
        return animal.level()
            .getOverworldClockTime() / 24000;
    }

    // Coming into the world --------------------------------------------------------------------

    public final void tick() {
        if (!joined) {
            joined = true;
            if (LifeTask.goesOn(world())) catchUp();
            grow();
        }
        if (lastSeen == NEVER_SAVED) return;
        // Somebody may have carried it away, only the one that stayed in its wood is gone
        boolean samePlace = Math.abs(animal.getX() - loadedX) + Math.abs(animal.getZ() - loadedZ) < 1;
        boolean gone = samePlace && now() - lastSeen > GONE_TICKS;
        if (gone && animal.isWild() && !LifeTask.goesOn(world())) animal.discard();
        lastSeen = NEVER_SAVED;
    }

    /** It was asleep in a world nobody played, or it was carried around. The rounds in between count. */
    private void catchUp() {
        Ledger ledger = LedgerData.of(world()).ledger;
        // After a crash both the world and the memory may have it
        ledger.take(animal.getUUID());
        if (vitals.round != Vitals.NEVER && ledger.round > vitals.round) {
            vitals.pass(ledger.round - vitals.round, !animal.isWild());
        }
        vitals.round = ledger.round;
    }

    /** Makes this new animal the one the world remembered. */
    public final void recall(Remembered one) {
        animal.setIdentity(one.id);
        setTraits(one.traits);
        setHome(new double[] { one.x, one.z });
        vitals = one.vitals;
        grow();
    }

    private void inherit(AnimalLife parent) {
        setTraits(
            parent.traits()
                .passOn(species, animal.dice()));
        setHome(parent.home());
        vitals = parent.vitals.child(parent.animal.getUUID(), species, now(), animal.dice());
        grow();
    }

    // Rounds -----------------------------------------------------------------------------------

    /** What it decided in this round. Some of it happens later, when nobody is looking. */
    final void decided(Individual decided) {
        grow();
        boolean leaves = decided.decision == Decision.MOVE_ON || decided.decision == Decision.SEEK;
        if (decided.decision == Decision.MOVE_ON) vitals.arrived = now();
        if (leaves) {
            setsOut(decided);
        } else {
            staysHome();
        }
        if (!animal.isWild()) vitals.spare();
        vitals.expect(decided, today());
    }

    /** Young are born and old ones die in their sleep, and only if nobody is looking. */
    public final void carryOut() {
        if (!animal.isWild()) vitals.spare();
        if (vitals.due == Decision.STAY) return;
        // The players may have slept through the night, and the animal with them
        boolean nightIsOver = today() > vitals.dueDay && world().isBrightOutside();
        if (!nightIsOver && !isAsleep()) return;
        if (surroundings().seen(animal, species.habits.unseen)) return;
        if (vitals.due == Decision.DIE) {
            surroundings().leaveRemains(animal, species, UNEATEN);
            animal.discard();
        } else if (isInNest()) {
            vitals.due = Decision.STAY;
            for (int i = 0; i < vitals.litter; i++) bear();
        }
    }

    private void bear() {
        AnimalLife young = childBeside();
        young.inherit(this);
        world().addFreshEntity(young.animal);
    }

    // Leaving the world ------------------------------------------------------------------------

    /** Asked once a second from outside, so it also counts where the animal itself stands still. */
    public final void leaveIfLonely() {
        // How deep the player digs does not matter, just as when it comes back
        boolean isLonely = surroundings().nearestPlayer(animal.getX(), animal.getZ()) > species.habits.lonely;
        if (animal.isWild() && isLonely) leave();
    }

    /** Nobody is near. The world remembers it at home, unless there was no room for it anywhere. */
    public final void leave() {
        goHome();
        animal.discard();
    }

    /**
     * Its chunk goes to sleep. Whoever has a name sleeps there too, all others are only remembered.
     *
     * @return whether it has to be taken out of the world
     */
    public final boolean leaveWithChunk() {
        if (!animal.isWild() || !LifeTask.goesOn(world())) return false;
        goHome();
        animal.isLeaving = true;
        return true;
    }

    private void goHome() {
        if (!animal.isAlive() || !LifeTask.goesOn(world()) || isHomeless()) return;
        // Out there nobody can count its trees any more, and without them there would be no room for a second one
        lookAround();
        remember();
    }

    private void remember() {
        LedgerData data = LedgerData.of(world());
        Decision due = vitals.due;
        // Nobody will see it, so it happens now
        vitals.due = Decision.STAY;
        if (due == Decision.DIE) {
            data.ledger.leaveCarrion(home()[0], home()[1], species.habits.remains);
        } else {
            double[] home = home();
            Remembered one = new Remembered(animal.getUUID(), species, traits(), vitals).at(home[0], home[1], now());
            data.ledger.add(one);
            if (due == Decision.YOUNG) data.ledger.bear(one, vitals.litter, animal.dice());
        }
        data.setDirty();
    }

    // Saving -----------------------------------------------------------------------------------

    public void write(CompoundTag tag) {
        tag.putLong(LAST_SEEN, now());
        vitals.write(tag);
    }

    public void read(CompoundTag tag) {
        if (tag.contains(LAST_SEEN)) {
            lastSeen = tag.getLongOr(LAST_SEEN, 0);
            loadedX = animal.getX();
            loadedZ = animal.getZ();
        }
        vitals = Vitals.read(tag, species, now(), animal.dice());
    }
}
