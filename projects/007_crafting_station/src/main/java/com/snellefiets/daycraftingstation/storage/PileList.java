package com.snellefiets.daycraftingstation.storage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

import org.jetbrains.annotations.Nullable;

/** Everything that is in the drawers and barrels around a station, each source only once. */
final class PileList {

    private final List<Pile> piles = new ArrayList<>();
    /** The same drawer can be next to the station and also behind a controller. Linked barrels share one content. */
    private final Set<Object> sources = Collections.newSetFromMap(new IdentityHashMap<>());

    /** @param source the object that holds the amount */
    void add(Object source, Pile pile) {
        if (pile.amount > 0 && sources.add(source)) piles.add(pile);
    }

    List<Pile> piles() {
        return piles;
    }

    static boolean isSame(@Nullable List<Pile> before, List<Pile> now) {
        if (before == null || before.size() != now.size()) return false;
        for (int i = 0; i < now.size(); i++) {
            Pile old = before.get(i);
            if (!old.isSame(now.get(i))) return false;
        }
        return true;
    }
}
