package com.snellefiets.daycreatures.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import com.snellefiets.daycreatures.DayCreaturesEntities;
import com.snellefiets.daycreatures.bird.BirdKind;

/** Says who draws which creature. */
public final class Renderers {

    private final WritableRegistry<EntityRendererProvider<?>> known;

    private Renderers(WritableRegistry<EntityRendererProvider<?>> known) {
        this.known = known;
    }

    public static void addTo(WritableRegistry<EntityRendererProvider<?>> known) {
        Renderers all = new Renderers(known);
        all.add(DayCreaturesEntities.SQUIRREL, SquirrelRenderer::new);
        all.add(DayCreaturesEntities.HARE, GroundAnimalRenderer::hare);
        all.add(DayCreaturesEntities.MOUSE, GroundAnimalRenderer::mouse);
        all.add(DayCreaturesEntities.HEDGEHOG, GroundAnimalRenderer::hedgehog);
        all.add(DayCreaturesEntities.DEER, GroundAnimalRenderer::deer);
        all.add(DayCreaturesEntities.OTTER, GroundAnimalRenderer::otter);
        all.add(DayCreaturesEntities.FOX, GroundAnimalRenderer::fox);
        all.add(DayCreaturesEntities.OWL, context -> new BirdRenderer(context, BirdKind.OWL));
        all.add(DayCreaturesEntities.ROBIN, context -> new BirdRenderer(context, BirdKind.ROBIN));
        all.add(DayCreaturesEntities.BLUE_TIT, context -> new BirdRenderer(context, BirdKind.BLUE_TIT));
        all.add(DayCreaturesEntities.CROW, context -> new BirdRenderer(context, BirdKind.CROW));
        all.add(DayCreaturesEntities.REMAINS, RemainsRenderer::new);
        all.add(DayCreaturesEntities.WILD_GEESE, GeeseRenderer::new);
    }

    private <T extends Entity> void add(EntityType<? extends T> type, EntityRendererProvider<T> renderer) {
        Registry.register(known, BuiltInRegistries.ENTITY_TYPE.getKey(type), renderer);
    }
}
