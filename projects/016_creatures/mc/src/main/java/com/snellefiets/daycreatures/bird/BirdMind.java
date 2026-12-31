package com.snellefiets.daycreatures.bird;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.mind.Member;
import com.snellefiets.daycreatures.mind.Neighbours;
import com.snellefiets.daycreatures.place.Rain;
import com.snellefiets.daycreatures.place.Shelter;
import com.snellefiets.daycreatures.seat.Seat;
import com.snellefiets.daycreatures.seat.SeatReader;

/** Decides what a bird does next. */
public final class BirdMind {

    // In ticks
    private static final int LOOK_EVERY = 10;
    private static final int RETRY = 60;

    private final EntityBird bird;
    private final Member member;
    private final Nature nature;
    private final Wishes wishes;
    private final Following following = new Following();

    // Only there once it lives in a world
    private Aviary aviary;
    private Humans humans;
    private Sentry sentry;
    private PlaceSearch search;
    private Flight flight;
    private Perching perching;
    private Feast feast;

    /** Where it stands, {@code null} in the air. */
    private Seat seat;
    private Errand errand;
    private int wait;
    private boolean isNight;
    /** Asleep, or it has found no better place for the night. */
    private boolean isInBed;
    /** Under a roof. There it cannot take off. */
    private boolean isSheltered;
    private boolean isCrowded;

    BirdMind(EntityBird bird) {
        this.bird = bird;
        member = new Member(bird.number());
        nature = new Nature(bird.dice());
        wishes = new Wishes(nature, bird.dice());
    }

    Member member() {
        return member;
    }

    Nature nature() {
        return nature;
    }

    void join(Troop troop) {
        following.join(troop);
    }

    public Troop troop() {
        return following.troop();
    }

    /** Where it stands, {@code null} in the air. */
    public Seat seat() {
        return seat;
    }

    boolean isFleeing() {
        return flight != null && flight.isHurried();
    }

    void tick() {
        Level world = bird.level();
        long now = world.getGameTime();
        if (aviary == null) wakeUp(Aviary.of(world));
        isNight = !world.isBrightOutside();
        troop().tick(now, !isNight, Rain.isFallingOn(bird));
        wishes.pass(1);
        if ((now + bird.getId()) % LOOK_EVERY == 0) lookAround(now);
        if (bird.isRemoved()) return;
        if (flight.isUnderWay()) {
            fly();
        } else {
            stand();
        }
    }

    private void wakeUp(Aviary aviary) {
        this.aviary = aviary;
        humans = new Humans(bird, aviary);
        sentry = new Sentry(bird, aviary.wildlife.alarms);
        search = new PlaceSearch(bird, aviary, humans);
        flight = new Flight(bird, aviary);
        perching = new Perching(bird, new Forager(bird, aviary, humans));
        feast = new Feast(bird, aviary, humans);
        if (troop() == null) findTroop();
        search.stayAround(nature.home());
        checkRoof();
        if (isSheltered) return;
        int x = Mth.floor(bird.getX());
        int z = Mth.floor(bird.getZ());
        Seat below = SeatReader.anything(aviary.look, x, z);
        if (below != null && Math.abs(below.y - bird.getY()) <= 1) {
            land(below);
        } else {
            bird.setPose(BirdPose.FLY);
        }
    }

    private void findTroop() {
        Troop found = bird.isWild() ? aviary.company(bird) : Troop.resident(bird.dice());
        join(found == null ? Troop.resting(bird.dice()) : found);
    }

    private void checkRoof() {
        int x = Mth.floor(bird.getX());
        int y = Mth.floor(bird.getY());
        int z = Mth.floor(bird.getZ());
        boolean wasSheltered = isSheltered;
        isSheltered = Shelter.covered(aviary.look, x, y, z);
        if (!isSheltered || wasSheltered) return;
        land(new Seat(new double[] { bird.getX(), bird.getY(), bird.getZ() }, Seat.Kind.NATURAL, 0));
    }

    private void lookAround(long now) {
        keepHome();
        double[] heading = troop().heading();
        if (bird.isWild() && (humans.haveLost(heading) || humans.isAtTheEdge(heading))) {
            bird.vanish();
            return;
        }
        if (flight.isUnderWay()) {
            // Somebody went to where it wants to land
            if (flight.goal() != null && !humans.isCalm(flight.goal())) flight.stop();
            return;
        }
        checkRoof();
        double[] danger = humans.danger();
        if (danger == null && !isInBed) danger = sentry.look(seat, now);
        if (danger != null && !following.isAlarmed()) troop().alarm(danger);
        feast.look();
        if (seat != null && !isSheltered && !SeatReader.holds(aviary.look, seat)) seat = null;
        isCrowded = Neighbours.tooMany(
            member,
            aviary.herd(bird.kind)
                .members(),
            bird.kind.distance(),
            bird.kind.maxTogether());
    }

    /** Where it gets a name it stays, away from its troop. */
    private void keepHome() {
        if (nature.home() != null || bird.isWild()) return;
        nature.settle(bird.getX(), bird.getZ());
        search.stayAround(nature.home());
        join(Troop.resident(bird.dice()));
    }

    private void fly() {
        if (flight.isBlocked()) {
            flight.stop();
            return;
        }
        if (!flight.move()) return;
        Seat there = flight.goal();
        flight.stop();
        member.stay();
        if (there != null && SeatReader.holds(aviary.look, there)) land(there);
    }

    private void land(Seat there) {
        seat = there;
        bird.setPos(there.x, there.y, there.z);
        perching.begin();
        wishes.fulfil(there);
    }

    private void stand() {
        Errand next = errand();
        if (next != errand) {
            errand = next;
            wait = next == null || seat == null ? 0 : next.delay(bird.dice());
        }
        if (errand != null && wait-- <= 0) setOut();
        if (seat == null) return;
        if (isInBed) {
            perching.sleep();
        } else {
            seat = feast.isAtTheTable(seat) ? feast.tick(seat) : perching.tick(seat);
        }
    }

    private Errand errand() {
        if (isSheltered) return null;
        if (following.isAlarmed()) return Errand.FLEE;
        if (troop().heading() != null) return Errand.LEAVE;
        if (isNight) {
            isInBed = seat != null && (isInBed || seat.kind == Seat.Kind.CROWN);
            return isInBed ? null : Errand.SLEEP;
        }
        isInBed = false;
        if (feast.calls(seat)) return Errand.FEAST;
        if (feast.isAtTheTable(seat)) return null;
        if (troop().wantsToLeave() && !feast.isGoingOn()) {
            troop().leave(humans.away());
            return Errand.LEAVE;
        }
        if (following.isBehind()) return Errand.FOLLOW;
        return seat == null || isCrowded || troop().wantsToMove() ? Errand.MOVE : null;
    }

    private void setOut() {
        if (!aviary.takePath()) return;
        if (errand == Errand.LEAVE) {
            leave();
            return;
        }
        Seat there = find();
        if (there == null || !flight.start(there)) {
            giveUp();
        } else {
            depart(there);
        }
    }

    private Seat find() {
        return switch (errand) {
            case FLEE -> search.refuge(troop().danger(), troop().hasRefuge() ? troop().place() : null);
            case FEAST -> feast.place();
            case SLEEP -> seat == null ? search.crownOrElsewhere() : search.crown();
            case FOLLOW -> search.beside(troop().place());
            default -> somewhere();
        };
    }

    private Seat somewhere() {
        Seat dry = Rain.isFallingOn(bird) ? search.crown() : null;
        if (dry != null) return dry;
        long now = bird.level()
            .getGameTime();
        return search.next(wishes.choose(now, isNight, search.host() != null));
    }

    private void depart(Seat there) {
        if (errand == Errand.MOVE) troop().moveTo(there);
        if (errand == Errand.FLEE) {
            flight.hurry();
            if (!troop().hasRefuge()) troop().fleeTo(there);
        }
        if (errand != Errand.SLEEP) following.catchUp();
        following.calmDown();
        member.setOut(
            there.x,
            there.z,
            bird.level()
                .getGameTime());
        takeOff();
    }

    private void takeOff() {
        seat = null;
        isInBed = false;
        errand = null;
        bird.setPose(BirdPose.FLY);
    }

    /** There is no such place. In the air it cannot wait for one, so the troop moves on. */
    private void giveUp() {
        wait = RETRY;
        if (errand == Errand.FLEE) following.calmDown();
        if (errand == Errand.FOLLOW) following.catchUp();
        if (errand == Errand.SLEEP) isInBed = seat != null;
        if (seat == null || errand == Errand.FLEE) troop().leave(humans.away());
    }

    private void leave() {
        member.stay();
        if (flight.startAway(troop().heading())) {
            takeOff();
        } else if (seat != null || humans.areWatching()) {
            wait = RETRY;
        } else {
            // It has got to the end of the loaded world, or something is in its way
            bird.vanish();
        }
    }

    /** Somebody or something has hurt it. */
    void frighten(Entity attacker) {
        if (aviary == null) return;
        Entity danger = attacker == null ? bird : attacker;
        troop().alarm(new double[] { danger.getX(), danger.getY(), danger.getZ() });
        flight.stop();
    }
}
