package com.snellefiets.daycreatures;

import net.minecraft.entity.Entity;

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
import com.snellefiets.daycreatures.place.EntityRemains;
import com.snellefiets.daycreatures.squirrel.EntitySquirrel;

import cpw.mods.fml.common.registry.EntityRegistry;

/** The creatures of the mod. Their names and numbers are stored in every saved world. */
public final class DayCreaturesEntities {

    private static final int SQUIRREL = 0;
    private static final int ROBIN = 1;
    private static final int BLUE_TIT = 2;
    private static final int CROW = 3;
    private static final int HARE = 4;
    private static final int MOUSE = 5;
    private static final int FOX = 6;
    private static final int OWL = 7;
    private static final int REMAINS = 8;
    private static final int HEDGEHOG = 9;
    private static final int DEER = 10;
    private static final int OTTER = 11;

    /** From how far away the client knows about them, in blocks. */
    private static final int GROUND_KNOWN = 64;
    private static final int BIRD_KNOWN = 128;
    private static final int UPDATE_TICKS = 2;

    private DayCreaturesEntities() {}

    static void register() {
        register(EntitySquirrel.class, "squirrel", SQUIRREL, GROUND_KNOWN);
        register(EntityRobin.class, "robin", ROBIN, BIRD_KNOWN);
        register(EntityBlueTit.class, "blue_tit", BLUE_TIT, BIRD_KNOWN);
        register(EntityCrow.class, "crow", CROW, BIRD_KNOWN);
        register(EntityHare.class, "hare", HARE, GROUND_KNOWN);
        register(EntityMouse.class, "mouse", MOUSE, GROUND_KNOWN);
        register(EntityFox.class, "fox", FOX, GROUND_KNOWN);
        register(EntityOwl.class, "owl", OWL, BIRD_KNOWN);
        register(EntityRemains.class, "remains", REMAINS, GROUND_KNOWN);
        register(EntityHedgehog.class, "hedgehog", HEDGEHOG, GROUND_KNOWN);
        // Large enough to be seen from far away, or far out on open water
        register(EntityDeer.class, "deer", DEER, BIRD_KNOWN);
        register(EntityOtter.class, "otter", OTTER, BIRD_KNOWN);
    }

    private static void register(Class<? extends Entity> animal, String name, int number, int known) {
        EntityRegistry.registerModEntity(animal, name, number, DayCreatures.instance, known, UPDATE_TICKS, true);
    }
}
