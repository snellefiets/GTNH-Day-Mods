package com.snellefiets.daytoolstation.repair;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daytoolstation.DayToolStation;

import tconstruct.library.crafting.ModifyBuilder;
import tconstruct.library.modifier.ItemModifier;
import tconstruct.modifiers.armor.TravelModRepair;
import tconstruct.modifiers.tools.ModAmmoRestock;
import tconstruct.modifiers.tools.ModToolRepair;

/** Finds the repair rules in the list of Tinkers and puts a {@link MultiRepair} around each. */
public final class RepairRules {

    /** TGregworks puts this rule in place of the old one. Recognized by name, so that the mod also runs without it. */
    private static final String TGREGWORKS = "vexatos.tgregworks.integration.modifiers.ModTGregRepair";

    private static final List<MultiRepair> WRAPPED = new ArrayList<>();

    private RepairRules() {}

    /** Only after all other mods, because TGregworks and IguanaTweaks rebuild the list themselves during startup. */
    public static void install() {
        List<ItemModifier> rules = ModifyBuilder.instance.itemModifiers;
        rules.replaceAll(RepairRules::wrap);
        WRAPPED.clear();
        for (ItemModifier rule : rules) {
            if (rule instanceof MultiRepair wrapper) WRAPPED.add(wrapper);
        }
        // A javelin can be missing both, then the ammo counts
        WRAPPED.sort(Comparator.comparing(wrapper -> wrapper.supply() != Supply.AMMO));
        if (WRAPPED.isEmpty()) DayToolStation.LOG.warn("No repair rule found, everything stays as without this mod");
    }

    /** Ammo first. */
    static List<MultiRepair> wrapped() {
        return Collections.unmodifiableList(WRAPPED);
    }

    private static ItemModifier wrap(ItemModifier rule) {
        Supply supply = supplyOf(rule);
        if (supply == null) return rule;
        DayToolStation.LOG.info(
            "Buttons apply to {}",
            rule.getClass()
                .getName());
        return new MultiRepair(rule, supply);
    }

    /** null = this rule does not repair. */
    @Nullable
    private static Supply supplyOf(ItemModifier rule) {
        if (rule instanceof ModAmmoRestock) return Supply.AMMO;
        boolean isRepair = rule instanceof ModToolRepair || rule instanceof TravelModRepair
            || isOrExtends(rule.getClass(), TGREGWORKS);
        return isRepair ? Supply.DURABILITY : null;
    }

    /** IguanaTweaks can limit repairs, then a subclass takes the place of the rule. */
    static boolean isOrExtends(Class<?> type, String className) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            if (current.getName()
                .equals(className)) {
                return true;
            }
        }
        return false;
    }
}
