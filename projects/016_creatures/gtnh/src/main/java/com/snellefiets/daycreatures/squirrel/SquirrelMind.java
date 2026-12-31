package com.snellefiets.daycreatures.squirrel;

import java.util.List;
import java.util.Random;

import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;

import com.snellefiets.daycreatures.mind.Chooser;
import com.snellefiets.daycreatures.mind.Goal;
import com.snellefiets.daycreatures.mind.Member;
import com.snellefiets.daycreatures.mind.Mood;
import com.snellefiets.daycreatures.mind.Needs;
import com.snellefiets.daycreatures.mind.Temperament;
import com.snellefiets.daycreatures.mind.Weights;
import com.snellefiets.daycreatures.order.Mission;
import com.snellefiets.daycreatures.order.Order;
import com.snellefiets.daycreatures.place.Result;
import com.snellefiets.daycreatures.place.Wildlife;
import com.snellefiets.daycreatures.tree.Lane;
import com.snellefiets.daycreatures.tree.Tree;

/** Feels, decides and carries out what it has decided, step by step. Runs on the server only. */
public final class SquirrelMind {

    /** The next tree is at most this far away. */
    static final int TREE_RANGE = 24;

    private static final int THOUGHT_TICKS = 10;
    private static final int FAR_THOUGHT_TICKS = 40;
    private static final double FAR = 48;

    final EntitySquirrel animal;
    final Grip grip;
    final Mission mission;
    private final Mood mood;
    public final Needs needs;
    final Dangers dangers;
    private final Company company;
    private final Spreading spreading;
    private final Roaming roaming;
    private final Visits visits;
    private final Encounters encounters;
    private final Setbacks setbacks = new Setbacks();
    final Agenda agenda = new Agenda(setbacks);
    private final TreeWays ways;
    private final SquirrelPlans plans;

    private Goal goal;
    /** The last plan failed on the ground. */
    private boolean foundNoWay;

    private boolean started;
    private final Beat senses = new Beat(THOUGHT_TICKS);
    private int nextThought;

    SquirrelMind(EntitySquirrel animal) {
        this.animal = animal;
        Random random = animal.getRNG();
        mission = new Mission(animal);
        grip = new Grip(this);
        dangers = new Dangers(this);
        company = new Company(this);
        spreading = new Spreading(this, company, random);
        roaming = new Roaming(this, company, spreading);
        visits = new Visits(this, company);
        encounters = new Encounters(this, company);
        mood = new Mood(random);
        needs = mood.needs;
        ways = new TreeWays(this, company, setbacks);
        plans = new SquirrelPlans(this, company, visits, ways);
    }

    // What the steps use -----------------------------------------------------------------------

    Random random() {
        return animal.getRNG();
    }

    Wildlife wildlife() {
        return Wildlife.of(animal.worldObj);
    }

    boolean sitsInCrown() {
        return grip.inCrown() && agenda.isSitting();
    }

    List<Tree> treesInReach() {
        return wildlife().atlas.near(animal.posX, animal.posZ, TREE_RANGE);
    }

    boolean failedLately(Tree tree) {
        return setbacks.avoids(tree, animal.ticksExisted);
    }

    Member member() {
        return company.member;
    }

    Spreading spreading() {
        return spreading;
    }

    void holdBark(Tree tree, Lane lane) {
        grip.holdBark(tree, lane);
        ways.arrived(tree);
    }

    void holdCrown(Tree tree, Lane lane) {
        grip.holdCrown(tree, lane);
        ways.arrived(tree);
    }

    void letGo() {
        grip.letGo();
        setbacks.gotOn();
    }

    // Every tick -------------------------------------------------------------------------------

    void tick() {
        if (!started) {
            started = true;
            Step goesOn = grip.resume();
            if (goesOn != null) agenda.add(goesOn);
        }
        sense();
        interruptIfNeeded();
        Result result = agenda.tick();
        if (result == Result.DONE) think();
        if (result == Result.FAILED) failed();
    }

    private void interruptIfNeeded() {
        if (!agenda.canStop()) return;
        if (isAfraid() && goal != Goal.FLEE) {
            begin(Goal.FLEE);
        } else if (mission.isLate()) {
            mission.fail("it took too long");
            forget();
        } else if (spreading.leavesNow()) {
            begin(Goal.SPREAD);
        }
    }

    /** Lets time pass and looks for danger, twice a second, less often if nobody is close. */
    private void sense() {
        if (!senses.isDue(animal.ticksExisted)) return;
        int elapsed = senses.next(animal.ticksExisted);
        needs.pass(elapsed, mood.temperament, animal.vitals().fed);
        Entity danger = dangers.look();
        if (danger != null) frighten(danger);
        senses.pause = dangers.nearestHuman() > FAR ? FAR_THOUGHT_TICKS : THOUGHT_TICKS;
        encounters.look(elapsed);
        animal.life()
            .carryOut();
    }

    void frighten(Entity by) {
        needs.fear = 1;
        dangers.remember(by);
    }

    // What next --------------------------------------------------------------------------------

    private void think() {
        if (animal.ticksExisted < nextThought) return;
        nextThought = animal.ticksExisted + THOUGHT_TICKS;
        boolean isFalling = !animal.isAttached() && !animal.onGround && !Rescue.isSinking(this);
        if (isFalling) return;
        Step first = plans.first(foundNoWay);
        foundNoWay = false;
        if (first != null) {
            goal = null;
            agenda.add(first);
            return;
        }
        roaming.reconsider();
        spreading.reconsider(grip.tree() != null && !company.isTooMuch());
        boolean isDay = animal.worldObj.isDaytime();
        boolean travels = isDay && !isAfraid() && spreading.goesOn();
        begin(travels ? Goal.SPREAD : choose(isDay));
    }

    boolean isAfraid() {
        return needs.fear > Weights.AFRAID;
    }

    private Goal choose(boolean isDay) {
        return Chooser.choose(needs, mood.temperament, !isDay, isDay && visits.isPossible(), random());
    }

    void begin(Goal next) {
        mission.fail("something else was more important to it");
        forget();
        goal = next;
        agenda.addAll(plans.make(next));
    }

    private void forget() {
        goal = null;
        setbacks.forget();
        ways.giveUp();
        spreading.stay();
        agenda.clear();
        if (!animal.isAttached()) {
            animal.getNavigator()
                .clearPathEntity();
        }
    }

    private void failed() {
        mission.fail("it found no way to get there");
        agenda.clear();
        ways.giveUp();
        if (goal == Goal.SPREAD) spreading.failed();
        setbacks.failed(animal.ticksExisted);
        if (animal.isAttached()) {
            if (setbacks.areTooMany() || grip.isLost()) dropDown();
            return;
        }
        foundNoWay = true;
        if (goal != Goal.FLEE) agenda.add(SitStep.seconds(this, Pose.SIT, 1, 3));
    }

    private void dropDown() {
        Step drop = grip.stillHolds() ? DropStep.find(this) : null;
        letGo();
        if (drop != null) agenda.add(drop);
    }

    // From outside -----------------------------------------------------------------------------

    /**
     * Somebody has told it to go there.
     *
     * @throws IllegalArgumentException if it cannot do that now
     */
    void go(Order order) {
        if (!stop()) throw new IllegalArgumentException("it is in the middle of a leap, try again");
        mission.begin(order);
        agenda.addAll(plans.follow(order, mission::done));
    }

    /** Forgets its order. @return did it have time for that? */
    boolean stop() {
        if (!agenda.canStop()) return false;
        mission.drop();
        forget();
        return true;
    }

    /** Puts a new animal into the crown of this tree. */
    public void settle(Tree tree, Lane lane) {
        animal.setLocationAndAngles(lane.seatX + 0.5, lane.seatY, lane.seatZ + 0.5, random().nextFloat() * 360, 0);
        started = true;
        holdCrown(tree, lane);
        animal.setPose(Pose.SIT);
    }

    /** What it is about to do, {@code null} right after waking up. */
    public Goal goal() {
        return goal;
    }

    public Temperament temperament() {
        return mood.temperament;
    }

    void setTemperament(Temperament temperament) {
        mood.temperament = temperament;
    }

    /** Where it lives, and whom it visits. */
    public Roaming roaming() {
        return roaming;
    }

    @Override
    public String toString() {
        return goal + " " + agenda + " " + animal.getPose() + grip + roaming + spreading + mood;
    }

    void write(NBTTagCompound tag) {
        mood.write(tag);
        roaming.write(tag);
        visits.write(tag);
        grip.write(tag);
    }

    void read(NBTTagCompound tag) {
        mood.read(tag);
        roaming.read(tag);
        visits.read(tag);
        grip.read(tag);
    }
}
