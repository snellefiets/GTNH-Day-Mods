package com.snellefiets.daytoolstation.client.parts;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import net.minecraft.item.Item;
import net.minecraft.util.StatCollector;

import org.jetbrains.annotations.Nullable;

import tconstruct.library.client.ToolGuiElement;
import tconstruct.library.crafting.ToolBuilder;
import tconstruct.library.crafting.ToolRecipe;
import tconstruct.library.tools.DualMaterialToolPart;
import tconstruct.library.util.IToolPart;
import tconstruct.weaponry.TinkerWeaponry;

/** Reads from Tinkers' recipes which parts a tool consists of. */
final class ToolParts {

    private final Map<ToolGuiElement, List<NeededPart>> known = new IdentityHashMap<>();
    private final List<Item> allParts = new ArrayList<>();

    /** In the order of the slots. Empty if it is not a tool, like the tab for repairing. */
    List<NeededPart> of(ToolGuiElement choice) {
        return known.computeIfAbsent(choice, this::read);
    }

    private List<NeededPart> read(ToolGuiElement choice) {
        ToolRecipe recipe = recipe(choice);
        if (recipe == null) return Collections.emptyList();
        Item head = firstPart(recipe::validHead);
        Item handle = firstPart(recipe::validHandle);
        // A bolt already consists of both halves, Tinkers takes them out of a single slot
        if (head == handle && head instanceof DualMaterialToolPart) handle = null;
        return Stream.of(head, handle, firstPart(recipe::validAccessory), firstPart(recipe::validExtra))
            .filter(Objects::nonNull)
            .map(NeededPart::new)
            .collect(Collectors.toList());
    }

    @Nullable
    private static ToolRecipe recipe(ToolGuiElement choice) {
        for (Map.Entry<String, ToolRecipe> tool : ToolBuilder.instance.recipeList.entrySet()) {
            if (describes(choice.body, tool.getKey())) return tool.getValue();
        }
        return null;
    }

    /** Tinkers' Defense has already translated the description of its shields, Tinkers itself has not. */
    private static boolean describes(String description, String toolName) {
        String key = "gui.toolstation." + toolName.toLowerCase(Locale.ENGLISH) + ".desc";
        return description.equals(key) || description.equals(StatCollector.translateToLocal(key));
    }

    @Nullable
    private Item firstPart(Predicate<Item> fits) {
        return allParts().stream()
            .filter(fits)
            .findFirst()
            .orElse(null);
    }

    /** The arrow shaft is missing in the registry, because nobody ever gets to hold it. */
    private List<Item> allParts() {
        if (allParts.isEmpty()) {
            for (Object item : Item.itemRegistry) {
                if (item instanceof IToolPart) allParts.add((Item) item);
            }
            allParts.add(TinkerWeaponry.partArrowShaft);
        }
        return allParts;
    }
}
