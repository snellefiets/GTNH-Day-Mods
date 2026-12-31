package com.snellefiets.daycreatures.squirrel;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.mind.Threat;
import com.snellefiets.daycreatures.mind.Weights;
import com.snellefiets.daycreatures.place.Alarms;
import com.snellefiets.daycreatures.place.Alarms.Alarm;
import com.snellefiets.daycreatures.place.Hunters;
import com.snellefiets.daycreatures.place.Hunters.Hunter;
import com.snellefiets.daycreatures.place.Wildlife;

/** What frightens a squirrel: humans, and as long as it is on the ground also hunters and the warnings of others. */
final class Dangers {

    // In blocks
    private static final double HUNTER = 11;
    /** From up in its tree it keeps an eye on it longer, and the height of the tree counts too. */
    private static final double HUNTER_BELOW = 16;
    /** One that creeps up is only noticed late. */
    private static final double CREEPING_HUNTER = 5;

    private final SquirrelMind mind;
    private final EntitySquirrel animal;
    private double nearestHuman;
    /** Where it was frightened last, as x and z. */
    private double[] place = new double[2];
    /** When the last warning was called that it has listened to. */
    private long warned = -1;

    Dangers(SquirrelMind mind) {
        this.mind = mind;
        animal = mind.animal;
    }

    /** @return whoever frightens it right now, {@code null} if nobody does */
    Entity look() {
        Entity human = human();
        if (human != null) return human;
        boolean isHiding = isHiding();
        Entity hunter = Hunters.closest(animal, one -> one.isAfter(Species.SQUIRREL), isHiding ? HUNTER_BELOW : HUNTER);
        if (hunter != null && (isHiding || mind.grip.tree() == null && notices(hunter))) return hunter;
        return mind.grip.tree() == null ? warning() : null;
    }

    /** Nobody frightens it further away than this. */
    double nearestHuman() {
        return nearestHuman;
    }

    /** @param by {@code null} if it does not know who it was */
    void remember(Entity by) {
        Entity where = by == null ? animal : by;
        place = new double[] { where.posX, where.posZ };
    }

    double[] place() {
        return place;
    }

    private Entity human() {
        World world = animal.worldObj;
        nearestHuman = Double.MAX_VALUE;
        Entity frightening = null;
        for (Object o : world.playerEntities) {
            EntityPlayer player = (EntityPlayer) o;
            double distance = animal.getDistanceToEntity(player);
            nearestHuman = Math.min(nearestHuman, distance);
            if (distance > Threat.RANGE || player.isDead) continue;
            double pace = Wildlife.of(world)
                .pace(player);
            if (Threat.scares(distance, pace, player.isSprinting(), player.isSneaking())) frightening = player;
        }
        return frightening;
    }

    private boolean notices(Entity hunter) {
        return !((Hunter) hunter).isHardToSee() || animal.getDistanceToEntity(hunter) < CREEPING_HUNTER;
    }

    /** It stays up in its tree until the hunter is gone. */
    private boolean isHiding() {
        return mind.grip.tree() != null && mind.needs.fear > Weights.CALM;
    }

    private Entity warning() {
        World world = animal.worldObj;
        long now = world.getTotalWorldTime();
        Alarms alarms = Wildlife.of(world).alarms;
        Alarm bolt = alarms.boltAt(animal.posX, animal.posZ, now);
        Alarm alarm = bolt != null ? bolt : alarms.heardAt(animal.posX, animal.posZ, now);
        if (alarm == null || alarm.time <= warned || !Hunters.concerns(world, alarm, Species.SQUIRREL)) return null;
        warned = alarm.time;
        return world.getEntityByID(alarm.danger);
    }
}
