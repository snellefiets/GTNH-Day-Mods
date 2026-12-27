package com.snellefiets.dayoutfitchest.outfit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;

import net.minecraft.entity.player.EntityPlayerMP;

import com.snellefiets.dayoutfitchest.DayOutfitChest;

import cpw.mods.fml.common.Loader;

/** All groups of slots a player has in this game. */
public final class Places {

    private static List<Place> all = Collections.emptyList();

    private Places() {}

    /**
     * The knapsack comes before its contents, and what is worn before anything that may depend on it. Every mod has its
     * own class, which is only loaded if the mod is there.
     */
    public static void register() {
        List<Place> found = new ArrayList<>();
        found.add(new MainPlace());
        found.add(new ArmorPlace());
        add(found, "TConstruct", () -> new TinkersPlace());
        add(found, "TConstruct", () -> new KnapsackPlace());
        add(found, "Baubles", () -> new BaublesPlace());
        add(found, "adventurebackpack", () -> new AdventureBackpackPlace());
        add(found, "Backpack", () -> new BackpackPlace());
        add(found, "GalacticraftCore", () -> new GalacticraftPlace());
        add(found, "cosmeticarmorreworked", () -> new CosmeticArmorPlace());
        add(found, "aether_legacy", () -> new AetherPlace());
        all = Collections.unmodifiableList(found);
    }

    /**
     * Some mods that have changed already fail here. The others only do so when a player uses the chest, that is what
     * GuardedPlace is for.
     */
    private static void add(List<Place> found, String modId, Callable<Place> place) {
        if (!Loader.isModLoaded(modId)) return;
        try {
            found.add(place.call());
        } catch (Exception | LinkageError e) {
            DayOutfitChest.LOG.error("The slots of {} are not available", modId, e);
        }
    }

    public static List<Place> all() {
        return all;
    }

    /** For one click. */
    public static List<GuardedPlace> of(EntityPlayerMP player) {
        List<GuardedPlace> guarded = new ArrayList<>();
        for (Place place : all) guarded.add(new GuardedPlace(place, player));
        return guarded;
    }
}
