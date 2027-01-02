package com.snellefiets.daycraftingstation.client.recipe;

import java.util.ArrayList;
import java.util.List;

/** The ingredients of one recipe, equal ones together. */
final class Needs {

    private final List<NeededItem> items = new ArrayList<>();

    void add(NeededItem item) {
        for (int i = 0; i < items.size(); i++) {
            NeededItem known = items.get(i);
            if (known.isSameIngredient(item)) {
                items.set(i, known.plus(item));
                return;
            }
        }
        items.add(item);
    }

    /** In the order in which they were added. */
    List<NeededItem> items() {
        return items;
    }
}
