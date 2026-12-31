package com.snellefiets.daycreatures.place;

import java.util.function.Predicate;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

import com.snellefiets.daycreatures.life.Inhabitant;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.mind.Member;
import com.snellefiets.daycreatures.place.Alarms.Alarm;

/** Finds those an animal has to look out for. */
public final class Hunters {

    /** Every hunter of the mod. */
    public interface Hunter extends Inhabitant {

        /** Does it creep, wait or sleep? Then others only notice it when it is close. */
        boolean isHardToSee();

        /** Nobody hears it coming, however fast it is. */
        default boolean isSilent() {
            return false;
        }

        /** Does somebody of this species have to be afraid of it right now? */
        default boolean isAfter(Species prey) {
            return species().frightens(prey);
        }
    }

    private Hunters() {}

    /** Is this warning meant for this species too? */
    public static boolean concerns(Level world, Alarm alarm, Species species) {
        Entity danger = world.getEntity(alarm.danger);
        return !(danger instanceof Hunter) || ((Hunter) danger).species()
            .frightens(species);
    }

    /** Is there a fox this close to a place? Height does not count. */
    public static boolean isFoxNear(Wildlife wildlife, double x, double z, double within) {
        for (Member fox : wildlife.members(Species.FOX)) if (fox.distanceToPlace(x, z) <= within) return true;
        return false;
    }

    /**
     * @param dreaded which hunters matter
     * @param within  in blocks, height counts too
     * @return the closest one, {@code null} if there is none
     */
    public static Entity closest(Entity animal, Predicate<Hunter> dreaded, double within) {
        Wildlife wildlife = Wildlife.of(animal.level());
        Entity closest = null;
        double shortest = within;
        for (Species species : Species.values()) {
            if (!species.isHunter()) continue;
            for (Member member : wildlife.members(species)) {
                if (Math.hypot(member.x - animal.getX(), member.z - animal.getZ()) > within) continue;
                Entity hunter = animal.level()
                    .getEntity(member.number);
                if (hunter == null || !hunter.isAlive() || !dreaded.test((Hunter) hunter)) continue;
                double distance = animal.distanceTo(hunter);
                if (distance > shortest) continue;
                shortest = distance;
                closest = hunter;
            }
        }
        return closest;
    }
}
