package com.snellefiets.daycraftingstation.client.stock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daycraftingstation.storage.ItemKind;
import com.snellefiets.daycraftingstation.storage.Pile;

/** Everything the player has at hand, sorted by item. */
public final class Stock {

    private final Map<Item, List<Pile>> byItem = new IdentityHashMap<>();

    void add(@Nullable ItemStack stack) {
        if (stack != null) add(new Pile(stack, stack.stackSize));
    }

    void add(Pile pile) {
        if (pile.item.getItem() == null || pile.amount <= 0) return;
        byItem.computeIfAbsent(pile.item.getItem(), added -> new ArrayList<>())
            .add(pile);
    }

    /** How many of exactly this item. */
    public long count(ItemStack item) {
        long sum = 0;
        for (Pile pile : of(item.getItem())) if (ItemKind.isMeant(item, pile.item)) sum += pile.amount;
        return sum;
    }

    /** How many of everything that a recipe accepts in this place. */
    public long countAny(ItemStack[] choices) {
        long sum = 0;
        Set<Item> counted = Collections.newSetFromMap(new IdentityHashMap<>());
        for (ItemStack choice : choices) {
            if (choice == null || !counted.add(choice.getItem())) continue;
            for (Pile pile : of(choice.getItem())) if (fitsAny(choices, pile.item)) sum += pile.amount;
        }
        return sum;
    }

    private List<Pile> of(Item item) {
        return byItem.getOrDefault(item, Collections.emptyList());
    }

    private static boolean fitsAny(ItemStack[] choices, ItemStack stack) {
        for (ItemStack choice : choices) if (choice != null && fits(choice, stack)) return true;
        return false;
    }

    /** NEI looks at it the same way when it fills in a recipe. Extra data does not matter there. */
    private static boolean fits(ItemStack choice, ItemStack stack) {
        if (choice.getItem() != stack.getItem()) return false;
        return choice.getItemDamage() == stack.getItemDamage() || choice.getItemDamage() == OreDictionary.WILDCARD_VALUE
            || stack.getItem()
                .isDamageable();
    }
}
