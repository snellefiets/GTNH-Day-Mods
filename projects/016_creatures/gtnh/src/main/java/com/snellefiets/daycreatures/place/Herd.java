package com.snellefiets.daycreatures.place;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import com.snellefiets.daycreatures.life.Inhabitant;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.mind.Member;
import com.snellefiets.daycreatures.mind.Sociable;

/**
 * Who is where, for all animals of one kind. It is noted twice a second for all of them together, so no animal has to
 * search for the others.
 */
public final class Herd {

    public static final int EVERY_TICKS = 10;

    private final Predicate<Object> belongs;
    private List<Member> members = new ArrayList<>();

    public Herd(Class<? extends Sociable> kind) {
        belongs = kind::isInstance;
    }

    /** Animals of a species always pay attention to each other. */
    Herd(Species species) {
        belongs = animal -> animal instanceof Inhabitant && ((Inhabitant) animal).species() == species;
    }

    public List<Member> members() {
        return members;
    }

    /** @param reach whoever moves further than this from its place is a newcomer again, in blocks */
    public void note(World world, long now, double reach) {
        List<Member> found = new ArrayList<>(members.size() + 4);
        for (Object o : world.loadedEntityList) {
            if (!belongs.test(o) || !((Entity) o).isEntityAlive()) continue;
            Entity animal = (Entity) o;
            Member member = ((Sociable) o).member();
            member.moved(animal.posX, animal.posY, animal.posZ, now, reach);
            member.named = !((Sociable) o).isWild();
            found.add(member);
        }
        members = found;
    }
}
