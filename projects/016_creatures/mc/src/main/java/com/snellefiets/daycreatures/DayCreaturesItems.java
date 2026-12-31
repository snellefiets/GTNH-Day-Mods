package com.snellefiets.daycreatures;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

/** The items of the mod, one spawn egg for each animal. Their names are stored in every saved world. */
public final class DayCreaturesItems {

    private static final List<Item> EGGS = new ArrayList<>();

    private DayCreaturesItems() {}

    public static void register() {
        egg(DayCreaturesEntities.SQUIRREL);
        egg(DayCreaturesEntities.HARE);
        egg(DayCreaturesEntities.MOUSE);
        egg(DayCreaturesEntities.HEDGEHOG);
        egg(DayCreaturesEntities.DEER);
        egg(DayCreaturesEntities.OTTER);
        egg(DayCreaturesEntities.FOX);
        egg(DayCreaturesEntities.OWL);
        egg(DayCreaturesEntities.ROBIN);
        egg(DayCreaturesEntities.BLUE_TIT);
        egg(DayCreaturesEntities.CROW);
        egg(DayCreaturesEntities.WILD_GEESE);
    }

    private static void egg(EntityType<?> animal) {
        String name = EntityType.getKey(animal)
            .getPath() + "_spawn_egg";
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, DayCreatures.id(name));
        Item egg = new SpawnEggItem(
            new Item.Properties().spawns(animal)
                .setId(key));
        EGGS.add(Registry.register(BuiltInRegistries.ITEM, key, egg));
    }

    /** In the order in which one finds them in the creative inventory. */
    public static List<Item> eggs() {
        return Collections.unmodifiableList(EGGS);
    }
}
