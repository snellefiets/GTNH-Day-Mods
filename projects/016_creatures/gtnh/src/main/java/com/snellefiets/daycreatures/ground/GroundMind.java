package com.snellefiets.daycreatures.ground;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import com.snellefiets.daycreatures.ground.Wariness.Reaction;
import com.snellefiets.daycreatures.mind.Chooser;
import com.snellefiets.daycreatures.mind.Goal;
import com.snellefiets.daycreatures.mind.Member;
import com.snellefiets.daycreatures.mind.Mood;
import com.snellefiets.daycreatures.mind.Needs;
import com.snellefiets.daycreatures.place.Result;
import com.snellefiets.daycreatures.place.Wildlife;
import com.snellefiets.daycreatures.tree.BlockLook;

/** Feels, decides and turns the decision into acts, for animals of the ground. Runs on the server only. */
public final class GroundMind {

    private static final boolean NO_VISITS = false;
    private static final int THOUGHT_TICKS = 10;
    /** After it had a look at somebody it does not bother for a while. */
    private static final int BORED_TICKS = 20 * 20;

    private final EntityGroundAnimal animal;
    private final Range range;
    private final Company company;
    private final PitWatch pitWatch;
    private final Member member;
    private final Steering steering;
    private final Mood mood;
    public final Needs needs;
    private Senses senses;
    private Plans plans;

    private Goal goal;
    private final Deque<Act> plan = new ArrayDeque<>();
    private Act act;
    private int nextThought;
    private int boredUntil;

    GroundMind(EntityGroundAnimal animal) {
        this.animal = animal;
        range = new Range(animal);
        company = new Company(animal);
        pitWatch = new PitWatch(animal);
        member = new Member(animal.getEntityId());
        steering = new Steering(animal);
        mood = new Mood(animal.getRNG());
        needs = mood.needs;
    }

    // Every tick -------------------------------------------------------------------------------

    void tick() {
        if (senses == null) wakeUp();
        int elapsed = senses.tick();
        if (elapsed > 0) feel(elapsed);
        if (steering.leads() && (act == null || act.canStop())) {
            forget();
            steering.tick();
            return;
        }
        if (act == null) {
            act = plan.poll();
            if (act == null) {
                think();
                return;
            }
            act.start();
        }
        Result result = act.tick();
        if (result == Result.RUNNING) return;
        act = null;
        if (result == Result.FAILED) failed();
    }

    /** Only now it is in a world. */
    private void wakeUp() {
        senses = new Senses(animal);
        plans = animal.moves()
            .plans(senses, new Spots(animal, range, company));
    }

    private BlockLook look() {
        return Wildlife.of(animal.worldObj).look;
    }

    private void feel(int elapsed) {
        needs.pass(
            elapsed,
            mood.temperament,
            animal.life()
                .vitals().fed);
        animal.life()
            .carryOut();
        if (!isBusy()) react(senses.reaction());
    }

    /** Is there something that a fright does not interrupt? */
    private boolean isBusy() {
        return steering.leads() || act != null && !act.canStop();
    }

    private void react(Reaction reaction) {
        if (reaction == Reaction.FLEE && !animal.manners.curls && !isRunningAway()) {
            senses.findWayOut();
            begin(Goal.FLEE);
            warnOthers();
        } else if (reaction.compareTo(Reaction.DUCK) >= 0 && goal != Goal.FLEE && goal != Goal.HIDE) {
            begin(Goal.HIDE);
        } else if (reaction == Reaction.WATCH && isCurious()) {
            watch();
            if (!animal.manners.herd) return;
            Entity danger = senses.danger();
            company.tell(other -> other.lookUp(danger));
        }
    }

    private void watch() {
        boredUntil = animal.ticksExisted + BORED_TICKS;
        begin(Goal.WATCH);
    }

    /** Another one of its herd has noticed something. */
    private void lookUp(Entity danger) {
        if (senses == null || !isCurious() || isBusy()) return;
        senses.look(danger);
        watch();
    }

    private boolean isCurious() {
        boolean busy = goal == Goal.FLEE || goal == Goal.HIDE
            || goal == Goal.SLEEP
            || goal == Goal.HUNT
            || goal == Goal.EAT;
        return !busy && animal.ticksExisted >= boredUntil;
    }

    private void warnOthers() {
        Entity danger = senses.danger();
        if (danger == null) return;
        double wayOut = senses.wayOut();
        company.tell(other -> other.hear(danger, wayOut));
        if (!animal.manners.herd) return;
        World world = animal.worldObj;
        Wildlife.of(world).alarms.bolt(animal.posX, animal.posZ, danger.getEntityId(), world.getTotalWorldTime());
    }

    private void hear(Entity danger, double wayOut) {
        boolean notices = senses != null && goal != Goal.FLEE && !isBusy();
        if (!notices || animal.manners.needsCover) return;
        senses.alarm(danger, danger.posX, danger.posZ);
        senses.setWayOut(wayOut);
        begin(Goal.FLEE);
    }

    void frighten(Entity by) {
        if (senses == null) return;
        senses.alarm(by, animal.posX, animal.posZ);
        if (!isBusy()) react(Reaction.FLEE);
    }

    // Decisions --------------------------------------------------------------------------------

    private void think() {
        if (animal.ticksExisted < nextThought) return;
        nextThought = animal.ticksExisted + THOUGHT_TICKS;
        satisfied();
        if (!animal.onGround && !animal.swims() && !Escape.isSinking(animal, look())) return;
        List<Act> escape = pitWatch.wayOut(look());
        if (!escape.isEmpty()) {
            goal = null;
            plan.addAll(escape);
            return;
        }
        begin(next());
    }

    private Goal next() {
        Hunt hunt = animal.hunt();
        if (hunt != null && hunt.isCarrying()) return Goal.EAT;
        if (range.journey() != null) return Goal.SPREAD;
        boolean sleeps = sleeps();
        if (hunt != null && !sleeps && hunt.begins()) return Goal.HUNT;
        return Chooser.choose(needs, mood.temperament, sleeps, NO_VISITS, animal.getRNG());
    }

    private boolean sleeps() {
        return animal.manners.rhythm.sleeps(animal.worldObj.isDaytime(), animal.worldObj.getWorldTime());
    }

    /** It did what it wanted to. */
    private void satisfied() {
        if (goal == Goal.FORAGE) needs.hunger = 0;
        if (goal == Goal.EXPLORE || goal == Goal.WATCH) needs.curiosity = 0;
        if (goal == Goal.REST || goal == Goal.SLEEP) needs.tiredness = 0;
        if (goal == Goal.EAT) {
            animal.hunt()
                .finished();
        }
        goal = null;
    }

    private void forget() {
        goal = null;
        act = null;
        plan.clear();
    }

    private void begin(Goal next) {
        forget();
        goal = next;
        animal.getNavigator()
            .clearPathEntity();
        plan.addAll(plans.make(next, range.journey()));
    }

    private void failed() {
        plan.clear();
        pitWatch.foundNoWay();
        if (goal == Goal.SPREAD) range.gotStuck();
        goal = null;
        plan.add(
            animal.moves()
                .stay(GroundPose.SIT, 1, 3));
    }

    // From outside -----------------------------------------------------------------------------

    public Member member() {
        return member;
    }

    public Range range() {
        return range;
    }

    /** What it is about to do, {@code null} while it makes up its mind. */
    public Goal goal() {
        return goal;
    }

    /** Where it is walking to, as x and z, {@code null} if it stays where it is. */
    double[] target() {
        if (steering.leads()) return steering.target();
        return act == null ? null : act.target();
    }

    /** Does it run right now, and not just hold its breath? */
    boolean isRunningAway() {
        return goal == Goal.FLEE && !(act != null && act.isQuiet());
    }

    /** Whom it noticed last, {@code null} if there was nobody. */
    Entity danger() {
        return senses == null ? null : senses.danger();
    }

    Steering steering() {
        return steering;
    }

    boolean isResting() {
        return goal == Goal.REST || goal == Goal.SLEEP;
    }

    Mood mood() {
        return mood;
    }

    @Override
    public String toString() {
        return goal + " "
            + (act == null ? "-"
                : act.getClass()
                    .getSimpleName())
            + " "
            + animal.getPose()
            + " "
            + range;
    }

    void write(NBTTagCompound tag) {
        mood.write(tag);
        range.write(tag);
    }

    void read(NBTTagCompound tag) {
        mood.read(tag);
        range.read(tag);
    }
}
