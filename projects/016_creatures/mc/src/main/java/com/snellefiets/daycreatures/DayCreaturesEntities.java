package com.snellefiets.daycreatures;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;

import com.google.common.base.Suppliers;
import com.snellefiets.daycreatures.animal.EntitySmallAnimal;
import com.snellefiets.daycreatures.bird.BirdKind;
import com.snellefiets.daycreatures.bird.EntityBlueTit;
import com.snellefiets.daycreatures.bird.EntityCrow;
import com.snellefiets.daycreatures.bird.EntityOwl;
import com.snellefiets.daycreatures.bird.EntityRobin;
import com.snellefiets.daycreatures.bird.EntityWinged;
import com.snellefiets.daycreatures.goose.EntityWildGeese;
import com.snellefiets.daycreatures.ground.EntityDeer;
import com.snellefiets.daycreatures.ground.EntityFox;
import com.snellefiets.daycreatures.ground.EntityHare;
import com.snellefiets.daycreatures.ground.EntityHedgehog;
import com.snellefiets.daycreatures.ground.EntityMouse;
import com.snellefiets.daycreatures.ground.EntityOtter;
import com.snellefiets.daycreatures.ground.Manners;
import com.snellefiets.daycreatures.place.EntityRemains;
import com.snellefiets.daycreatures.squirrel.EntitySquirrel;

/** The creatures of the mod. Their names are stored in every saved world. */
public final class DayCreaturesEntities {

    /** From how far away the client knows about them, in chunks. */
    private static final int GROUND_KNOWN = 4;
    private static final int BIRD_KNOWN = 8;
    private static final int GEESE_KNOWN = 32;
    private static final int UPDATE_TICKS = 2;

    /** Worked out when somebody asks, Minecraft does not know what health is before its lists are closed. */
    private static final Map<EntityType<?>, Supplier<AttributeSupplier>> ATTRIBUTES = new LinkedHashMap<>();

    public static final EntityType<EntitySquirrel> SQUIRREL = animal(
        "squirrel",
        EntitySquirrel::new,
        Body.of(EntitySquirrel.SIZE, EntitySquirrel.SIZE, GROUND_KNOWN),
        EntitySquirrel.HEALTH);
    public static final EntityType<EntityHare> HARE = ground("hare", EntityHare::new, Manners.HARE, GROUND_KNOWN);
    public static final EntityType<EntityMouse> MOUSE = ground("mouse", EntityMouse::new, Manners.MOUSE, GROUND_KNOWN);
    public static final EntityType<EntityHedgehog> HEDGEHOG = ground(
        "hedgehog",
        EntityHedgehog::new,
        Manners.HEDGEHOG,
        GROUND_KNOWN);
    // Large enough to be seen from far away, or far out on open water
    public static final EntityType<EntityDeer> DEER = ground("deer", EntityDeer::new, Manners.DEER, BIRD_KNOWN);
    public static final EntityType<EntityOtter> OTTER = ground("otter", EntityOtter::new, Manners.OTTER, BIRD_KNOWN);
    public static final EntityType<EntityFox> FOX = ground("fox", EntityFox::new, Manners.FOX, GROUND_KNOWN);
    public static final EntityType<EntityOwl> OWL = bird("owl", EntityOwl::new, BirdKind.OWL);
    public static final EntityType<EntityRobin> ROBIN = bird("robin", EntityRobin::new, BirdKind.ROBIN);
    public static final EntityType<EntityBlueTit> BLUE_TIT = bird("blue_tit", EntityBlueTit::new, BirdKind.BLUE_TIT);
    public static final EntityType<EntityCrow> CROW = bird("crow", EntityCrow::new, BirdKind.CROW);
    public static final EntityType<EntityRemains> REMAINS = register(
        "remains",
        EntityRemains::new,
        Body.of(EntityRemains.WIDTH, EntityRemains.HEIGHT, GROUND_KNOWN));
    /** A whole flock. It only passes over, so it is never saved. */
    public static final EntityType<EntityWildGeese> WILD_GEESE = register(
        "wild_geese",
        EntityWildGeese::new,
        Body.of(EntityWildGeese.WIDTH, EntityWildGeese.HEIGHT, GEESE_KNOWN)
            .passing());

    /** How big somebody is, in blocks, and from how far away a client knows about it, in chunks. */
    private record Body(float width, float height, int known, boolean isSaved) {

        static Body of(float width, float height, int known) {
            return new Body(width, height, known, true);
        }

        Body passing() {
            return new Body(width, height, known, false);
        }
    }

    private DayCreaturesEntities() {}

    /** From now on Minecraft knows all of them. */
    public static void register() {
        DayCreatures.LOG.debug("{} kinds of animals", ATTRIBUTES.size());
    }

    /** {@code null} for everybody who is not one of our animals. */
    public static AttributeSupplier attributes(EntityType<?> type) {
        Supplier<AttributeSupplier> ours = ATTRIBUTES.get(type);
        return ours == null ? null : ours.get();
    }

    private static <T extends EntitySmallAnimal> EntityType<T> ground(String name, Function<Level, T> create,
        Manners manners, int known) {
        return animal(name, create, Body.of(manners.width, manners.height, known), manners.health);
    }

    private static <T extends EntitySmallAnimal> EntityType<T> bird(String name, Function<Level, T> create,
        BirdKind kind) {
        return animal(name, create, Body.of(kind.width, kind.height, BIRD_KNOWN), EntityWinged.HEALTH);
    }

    private static <T extends EntitySmallAnimal> EntityType<T> animal(String name, Function<Level, T> create, Body body,
        double health) {
        EntityType<T> type = register(name, create, body);
        ATTRIBUTES.put(type, Suppliers.memoize(() -> EntitySmallAnimal.attributes(health)));
        return type;
    }

    private static <T extends Entity> EntityType<T> register(String name, Function<Level, T> create, Body body) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, DayCreatures.id(name));
        // Not one of Minecraft's creatures, so they take no room away from others
        EntityType.Builder<T> builder = EntityType.Builder.<T>of((type, level) -> create.apply(level), MobCategory.MISC)
            .sized(body.width, body.height)
            .clientTrackingRange(body.known)
            .updateInterval(UPDATE_TICKS)
            .noLootTable();
        if (!body.isSaved) builder.noSave();
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }
}
