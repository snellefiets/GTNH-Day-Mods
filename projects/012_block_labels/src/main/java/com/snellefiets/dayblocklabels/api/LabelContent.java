package com.snellefiets.dayblocklabels.api;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.snellefiets.dayblocklabels.label.InscriptionFinder;

/**
 * What the labels on one block show: its name and their icons. Works on the client and on the server. It does not
 * change, ask again after a change. Only uses classes of Java and Minecraft, so another mod can also ask by reflection.
 */
public final class LabelContent {

    public static final LabelContent EMPTY = new LabelContent("", Collections.emptyList());

    private final String name;
    private final List<List<ItemStack>> icons;

    /** @param icons one list for each label, they are copied */
    public LabelContent(String name, List<List<ItemStack>> icons) {
        this.name = name;
        this.icons = copy(icons);
    }

    /**
     * Both halves of a double chest give the same answer.
     *
     * @return never {@code null}. Empty for a block without labels, and as long as the parts of the world around it are
     *         not loaded
     */
    public static LabelContent of(World world, int x, int y, int z) {
        return InscriptionFinder.content(world, x, y, z);
    }

    /** Empty if there is none. If several labels give a name, it is the same one as in {@link MarkedBlocks}. */
    public String name() {
        return name;
    }

    /** One list for each label that has icons, always in the same order. New copies with every call. */
    public List<List<ItemStack>> icons() {
        return copy(icons);
    }

    private static List<List<ItemStack>> copy(List<List<ItemStack>> icons) {
        List<List<ItemStack>> copies = new ArrayList<>();
        for (List<ItemStack> label : icons) {
            List<ItemStack> items = new ArrayList<>();
            for (ItemStack item : label) items.add(item.copy());
            copies.add(items);
        }
        return copies;
    }
}
