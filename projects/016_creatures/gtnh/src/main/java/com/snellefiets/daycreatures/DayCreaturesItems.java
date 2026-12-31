package com.snellefiets.daycreatures;

import net.minecraft.item.Item;

import com.snellefiets.daycreatures.animal.ItemCreatureEgg;
import com.snellefiets.daycreatures.bird.EntityBlueTit;
import com.snellefiets.daycreatures.bird.EntityCrow;
import com.snellefiets.daycreatures.bird.EntityOwl;
import com.snellefiets.daycreatures.bird.EntityRobin;
import com.snellefiets.daycreatures.goose.WildGeese;
import com.snellefiets.daycreatures.ground.EntityDeer;
import com.snellefiets.daycreatures.ground.EntityFox;
import com.snellefiets.daycreatures.ground.EntityHare;
import com.snellefiets.daycreatures.ground.EntityHedgehog;
import com.snellefiets.daycreatures.ground.EntityMouse;
import com.snellefiets.daycreatures.ground.EntityOtter;
import com.snellefiets.daycreatures.squirrel.EntitySquirrel;

import cpw.mods.fml.common.registry.GameRegistry;

/** The items of the mod. Their names are stored in every saved world. */
public final class DayCreaturesItems {

    public static Item squirrelEgg;
    public static Item hareEgg;
    public static Item mouseEgg;
    public static Item hedgehogEgg;
    public static Item deerEgg;
    public static Item otterEgg;
    public static Item foxEgg;
    public static Item owlEgg;
    public static Item robinEgg;
    public static Item blueTitEgg;
    public static Item crowEgg;
    public static Item wildGeeseEgg;

    private DayCreaturesItems() {}

    private static Item egg(String animal, int shell, int spots, ItemCreatureEgg.Content content) {
        String name = animal + "_spawn_egg";
        Item egg = new ItemCreatureEgg(DayCreatures.MOD_ID + "." + name, shell, spots, content);
        GameRegistry.registerItem(egg, name);
        return egg;
    }

    static void register() {
        squirrelEgg = egg("squirrel", 0xBA5826, 0xF4E2C8, ItemCreatureEgg.animal(EntitySquirrel::new));
        hareEgg = egg("hare", 0x9A7448, 0xF0E6D2, ItemCreatureEgg.animal(EntityHare::new));
        mouseEgg = egg("mouse", 0x7C5C40, 0xE8B8A8, ItemCreatureEgg.animal(EntityMouse::new));
        hedgehogEgg = egg("hedgehog", 0x5E4A38, 0xD8C4A4, ItemCreatureEgg.animal(EntityHedgehog::new));
        deerEgg = egg("deer", 0xA8703E, 0xF4EEE4, ItemCreatureEgg.animal(EntityDeer::new));
        otterEgg = egg("otter", 0x6B4A30, 0xE6D3B8, ItemCreatureEgg.animal(EntityOtter::new));
        foxEgg = egg("fox", 0xC05E22, 0xF2ECE2, ItemCreatureEgg.animal(EntityFox::new));
        owlEgg = egg("owl", 0x6E5438, 0xE8D8B8, ItemCreatureEgg.animal(EntityOwl::new));
        robinEgg = egg("robin", 0x7A6246, 0xE06E28, ItemCreatureEgg.animal(EntityRobin::new));
        blueTitEgg = egg("blue_tit", 0x3A70BC, 0xEECE42, ItemCreatureEgg.animal(EntityBlueTit::new));
        crowEgg = egg("crow", 0x22222A, 0x4A506E, ItemCreatureEgg.animal(EntityCrow::new));
        wildGeeseEgg = egg("wild_geese", 0x867868, 0xF0EDE6, (world, feet, name) -> WildGeese.passOver(world, feet));
    }
}
