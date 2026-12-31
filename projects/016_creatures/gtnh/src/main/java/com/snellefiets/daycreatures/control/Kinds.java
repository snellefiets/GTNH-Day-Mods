package com.snellefiets.daycreatures.control;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

import net.minecraft.world.World;

import com.snellefiets.daycreatures.animal.EntitySmallAnimal;
import com.snellefiets.daycreatures.bird.EntityBlueTit;
import com.snellefiets.daycreatures.bird.EntityCrow;
import com.snellefiets.daycreatures.bird.EntityOwl;
import com.snellefiets.daycreatures.bird.EntityRobin;
import com.snellefiets.daycreatures.ground.EntityDeer;
import com.snellefiets.daycreatures.ground.EntityFox;
import com.snellefiets.daycreatures.ground.EntityHare;
import com.snellefiets.daycreatures.ground.EntityHedgehog;
import com.snellefiets.daycreatures.ground.EntityMouse;
import com.snellefiets.daycreatures.ground.EntityOtter;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.life.Species.Realm;
import com.snellefiets.daycreatures.squirrel.EntitySquirrel;

/** All kinds of animals by the name that others know them by. */
final class Kinds {

    private static final Map<String, Function<World, EntitySmallAnimal>> NEW = new LinkedHashMap<>();

    static {
        NEW.put("deer", EntityDeer::new);
        NEW.put("hare", EntityHare::new);
        NEW.put("mouse", EntityMouse::new);
        NEW.put("hedgehog", EntityHedgehog::new);
        NEW.put("otter", EntityOtter::new);
        NEW.put("fox", EntityFox::new);
        NEW.put("squirrel", EntitySquirrel::new);
        NEW.put("owl", EntityOwl::new);
        NEW.put("crow", EntityCrow::new);
        NEW.put("robin", EntityRobin::new);
        NEW.put("blue_tit", EntityBlueTit::new);
    }

    static final List<String> ALL = new ArrayList<>(NEW.keySet());

    /** Those of them the world remembers, they eat and age. */
    static final List<String> FED = names(species -> true);
    /** Those that walk, one of them swims as well. They can do the most. */
    static final List<String> GROUND = names(species -> species.realm == Realm.GROUND);

    private Kinds() {}

    private static List<String> names(Predicate<Species> suits) {
        List<String> names = new ArrayList<>();
        for (Species species : Species.values()) if (suits.test(species)) names.add(species.name);
        return names;
    }

    /** Not in the world yet. */
    static EntitySmallAnimal create(String kind, World world) {
        return NEW.get(kind)
            .apply(world);
    }
}
