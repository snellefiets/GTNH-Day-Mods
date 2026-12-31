package com.snellefiets.daycreatures.ground;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

import com.snellefiets.daycreatures.ground.Wariness.Pace;
import com.snellefiets.daycreatures.ground.Wariness.Reaction;
import com.snellefiets.daycreatures.place.Alarms.Alarm;
import com.snellefiets.daycreatures.place.Hunters;
import com.snellefiets.daycreatures.place.Hunters.Hunter;
import com.snellefiets.daycreatures.place.Wildlife;

/** What an animal of the ground notices: humans, those that hunt it, warnings, and others of its kind that run. */
final class Senses {

    private static final int TICKS = 5;
    /** So often it looks around while nobody is near. */
    private static final int ALONE_TICKS = 40;
    /** After a fright it stays careful for so long. */
    private static final int CALM_TICKS = 80;
    /** To one side of the straight way out, as an angle. */
    private static final double ASIDE = 0.5;
    /** From a hidden animal, in blocks. Closer than that it runs nevertheless. */
    private static final double STEPPED_ON = 1.5;

    private final EntityGroundAnimal animal;
    private final Wildlife wildlife;
    private int next;
    private int lookedAt;
    private Reaction reaction = Reaction.NONE;
    /** Who causes it, {@code null} if it only heard about it. */
    private Entity danger;
    private double dangerX;
    private double dangerZ;
    private int calmFrom;
    /** A herd runs this way, as an angle. */
    private double wayOut;

    Senses(EntityGroundAnimal animal) {
        this.animal = animal;
        wildlife = Wildlife.of(animal.worldObj);
    }

    /** @return how many ticks have passed since it looked around the last time, 0 if it does not do so now */
    int tick() {
        int now = animal.ticksExisted;
        if (now < next) return 0;
        int elapsed = now - lookedAt;
        lookedAt = now;
        next = now + (lookAround() ? TICKS : ALONE_TICKS);
        if (reaction.compareTo(Reaction.DUCK) >= 0) calmFrom = now + CALM_TICKS;
        return Math.max(1, elapsed);
    }

    /** @return is anybody near? */
    private boolean lookAround() {
        reaction = Reaction.NONE;
        boolean near = lookForHumans();
        if (animal.manners.hunted == null) return near;
        near |= lookForHunters();
        if (reaction == Reaction.NONE) listen();
        return near;
    }

    private boolean lookForHunters() {
        double within = 2 * animal.manners.hunted.range();
        Entity hunter = Hunters.closest(animal, one -> one.isAfter(animal.species()), within);
        if (hunter == null) return false;
        notice(hunter, to(animal.manners.hunted, animal.getDistanceToEntity(hunter), pace(hunter)));
        return true;
    }

    private static Pace pace(Entity hunter) {
        if (((Hunter) hunter).isSilent()) return Pace.SNEAKING;
        double speed = Math.hypot(hunter.posX - hunter.prevPosX, hunter.posZ - hunter.prevPosZ);
        return Pace.of(speed, ((Hunter) hunter).isHardToSee());
    }

    /** Somebody calls a warning or leaps off. It does not matter where the danger is. */
    private void listen() {
        long now = animal.worldObj.getTotalWorldTime();
        if (animal.manners.runsWithDeer) {
            heed(wildlife.alarms.boltAt(animal.posX, animal.posZ, now), Reaction.FLEE);
        }
        heed(wildlife.alarms.heardAt(animal.posX, animal.posZ, now), animal.manners.warned);
    }

    private void heed(Alarm alarm, Reaction caused) {
        if (alarm == null || !Hunters.concerns(animal.worldObj, alarm, animal.species())) return;
        Entity about = animal.worldObj.getEntityByID(alarm.danger);
        if (about != null) notice(about, caused);
    }

    private boolean lookForHumans() {
        boolean near = false;
        for (Object o : animal.worldObj.playerEntities) {
            EntityPlayer player = (EntityPlayer) o;
            double distance = animal.getDistanceToEntity(player);
            if (player.isDead || distance > 2 * animal.manners.wariness.range()) continue;
            near = true;
            Pace pace = Pace.of(wildlife.pace(player), player.isSprinting(), player.isSneaking());
            notice(player, to(animal.manners.wariness, distance, pace));
        }
        return near;
    }

    /** Only the worst one counts. */
    private void notice(Entity somebody, Reaction caused) {
        if (caused.compareTo(reaction) <= 0) return;
        reaction = caused;
        danger = somebody;
    }

    private Reaction to(Wariness wariness, double distance, Pace pace) {
        double courage = Wariness.courage(
            animal.mind()
                .mood().temperament.boldness,
            animal.life()
                .vitals().fed);
        Reaction caused = wariness.to(distance, pace, courage);
        boolean staysHidden = caused == Reaction.FLEE && distance > STEPPED_ON && isHidden();
        return staysHidden ? Reaction.DUCK : caused;
    }

    private boolean isHidden() {
        return animal.manners.needsCover && animal.getPose() == GroundPose.CROUCH && Cover.hides(animal);
    }

    Reaction reaction() {
        return reaction;
    }

    /** Runs from here, no matter how far away it is. */
    void alarm(Entity by, double x, double z) {
        reaction = Reaction.FLEE;
        danger = by;
        dangerX = x;
        dangerZ = z;
        next = animal.ticksExisted + TICKS;
        calmFrom = animal.ticksExisted + CALM_TICKS;
    }

    /** Another one of its herd is looking at this. */
    void look(Entity at) {
        danger = at;
    }

    /** Has it been quiet for a while? */
    boolean isCalm() {
        return animal.ticksExisted >= calmFrom;
    }

    void findWayOut() {
        wayOut = awayFromDanger() + (animal.getRNG()
            .nextDouble() * 2 - 1) * ASIDE;
    }

    void setWayOut(double angle) {
        wayOut = angle;
    }

    double wayOut() {
        return wayOut;
    }

    Entity danger() {
        return danger;
    }

    private void follow() {
        if (danger == null) return;
        dangerX = danger.posX;
        dangerZ = danger.posZ;
    }

    double distanceToDanger() {
        follow();
        return Math.hypot(animal.posX - dangerX, animal.posZ - dangerZ);
    }

    /** As x and z. */
    double[] dangerAt() {
        follow();
        return new double[] { dangerX, dangerZ };
    }

    /** As an angle. */
    double awayFromDanger() {
        follow();
        return Math.atan2(animal.posZ - dangerZ, animal.posX - dangerX);
    }
}
