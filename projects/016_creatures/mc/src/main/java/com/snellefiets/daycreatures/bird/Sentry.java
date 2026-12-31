package com.snellefiets.daycreatures.bird;

import net.minecraft.world.entity.Entity;

import com.snellefiets.daycreatures.ground.EntityFox;
import com.snellefiets.daycreatures.place.Alarms;
import com.snellefiets.daycreatures.place.Alarms.Alarm;
import com.snellefiets.daycreatures.place.Hunters;
import com.snellefiets.daycreatures.place.Hunters.Hunter;
import com.snellefiets.daycreatures.seat.Seat;

/** Every bird keeps an eye on hunters and scolds them, so that everybody knows. */
final class Sentry {

    // In blocks
    private static final double SEES = 20;
    /** One that creeps through the grass it only sees from here. */
    private static final double SEES_CREEPING = 14;
    private static final double TOO_CLOSE = 9;

    // In ticks
    private static final int SHORTEST_SILENCE = 15 * 20;
    private static final int LONGEST_SILENCE = 40 * 20;
    /** It does not join in at once. */
    private static final int THINKS = 15;

    private final EntityBird bird;
    private final Alarms alarms;
    private long silentUntil;

    Sentry(EntityBird bird, Alarms alarms) {
        this.bird = bird;
        this.alarms = alarms;
    }

    /**
     * @param seat where it stands, {@code null} in the air
     * @return x, y and z of whatever makes it fly up from the ground, {@code null} if there is nothing
     */
    double[] look(Seat seat, long now) {
        Entity hunter = seenHunter();
        if (now >= silentUntil) scold(hunter, now);
        if (seat == null || seat.kind != Seat.Kind.GROUND) return null;
        Alarm bolt = alarms.boltAt(bird.getX(), bird.getZ(), now);
        Entity danger = bolt == null ? null
            : bird.level()
                .getEntity(bolt.danger);
        if (danger == null && scatters(hunter)) danger = hunter;
        return danger == null ? null : new double[] { danger.getX(), danger.getY(), danger.getZ() };
    }

    private boolean scatters(Entity hunter) {
        return hunter instanceof EntityFox && !bird.kind.isCrow() && bird.distanceTo(hunter) < TOO_CLOSE;
    }

    private Entity seenHunter() {
        // A crow lives on what the fox leaves
        Entity hunter = Hunters.closest(bird, one -> one instanceof EntityOwl || !bird.kind.isCrow(), SEES);
        if (hunter != null && ((Hunter) hunter).isHardToSee() && bird.distanceTo(hunter) > SEES_CREEPING) {
            return null;
        }
        return hunter;
    }

    private void scold(Entity hunter, long now) {
        if (hunter != null) {
            alarms.raise(bird.getX(), bird.getZ(), hunter.getId(), now);
        } else {
            Alarm heard = alarms.heardAt(bird.getX(), bird.getZ(), now);
            // Only those who have seen it themselves are repeated, otherwise it would never end
            if (heard == null || !heard.isFirstHand() || now - heard.time < THINKS || bird.kind.isCrow()) return;
            alarms.repeat(bird.getX(), bird.getZ(), heard, now);
        }
        silentUntil = now + SHORTEST_SILENCE
            + bird.dice()
                .nextInt(LONGEST_SILENCE - SHORTEST_SILENCE + 1);
        bird.scold();
    }
}
