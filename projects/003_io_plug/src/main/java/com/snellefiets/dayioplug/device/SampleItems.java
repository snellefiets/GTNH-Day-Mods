package com.snellefiets.dayioplug.device;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraftforge.oredict.OreDictionary;

import gregtech.api.items.MetaGeneratedItem;
import gregtech.api.items.MetaGeneratedTool;

/** Items the plug uses to ask a foreign device what its slots accept. */
final class SampleItems {

    /** The plug tries this many subtypes of every item that has any, whether they exist or not. */
    private static final int SUBTYPES_TO_TRY = 16;

    /** After that only those that have a name of their own. After this many without a name it stops. */
    private static final int GAP = 32;

    /** The name does not give potions away: basic ones, then every effect to drink and to throw. */
    private static final int[] POTIONS = IntStream
        .concat(
            IntStream.of(0, 16, 32, 64),
            IntStream.concat(IntStream.rangeClosed(8192, 8206), IntStream.rangeClosed(16384, 16398)))
        .toArray();

    private static final String[] FROM_ORE_DICTIONARY = { "ingotCopper", "ingotTin", "ingotBronze", "ingotSteel",
        "dustIron", "dustRedstone", "dustWood", "plateIron", "stickIron", "crushedIron", "oreIron", "oreCopper",
        "cellEmpty", "circuitBasic", "itemRubber", "treeSapling" };

    private static List<ItemStack> common;

    /** The subtypes per item, ascending. Looking them up takes time, so only once. */
    private static final Map<Item, int[]> SUBTYPES = new IdentityHashMap<>();

    private SampleItems() {}

    /** Raw materials, fuels, food, seeds, bottles, buckets, books. They almost always settle it at once. */
    static List<ItemStack> common() {
        if (common == null) common = collect();
        return common;
    }

    private static List<ItemStack> collect() {
        List<ItemStack> list = new ArrayList<>();
        for (Item item : new Item[] { Items.iron_ingot, Items.gold_ingot, Items.coal, Items.redstone, Items.diamond,
            Items.emerald, Items.quartz, Items.glowstone_dust, Items.gunpowder, Items.clay_ball, Items.flint,
            Items.stick, Items.string, Items.leather, Items.feather, Items.paper, Items.book, Items.enchanted_book,
            Items.sugar, Items.reeds, Items.wheat, Items.wheat_seeds, Items.pumpkin_seeds, Items.carrot, Items.potato,
            Items.apple, Items.bread, Items.beef, Items.fish, Items.egg, Items.slime_ball, Items.ender_pearl,
            Items.blaze_rod, Items.blaze_powder, Items.nether_wart, Items.glass_bottle, Items.potionitem, Items.bucket,
            Items.water_bucket, Items.lava_bucket, Items.dye, Items.arrow, Items.iron_pickaxe,
            Items.iron_chestplate }) {
            list.add(new ItemStack(item));
        }
        list.add(new ItemStack(Items.dye, 1, 15));
        list.add(new ItemStack(Blocks.cobblestone));
        list.add(new ItemStack(Blocks.sand));
        list.add(new ItemStack(Blocks.glass));
        list.add(new ItemStack(Blocks.log));
        list.add(new ItemStack(Blocks.planks));
        for (String name : FROM_ORE_DICTIONARY) {
            ItemStack[] entries = entries(name);
            if (entries.length > 0) list.add(withoutWildcard(entries[0]));
        }
        return list;
    }

    /**
     * All items of the pack, then what only exists in the OreDictionary. Created while reading, so it is never in
     * memory as a whole.
     */
    static Iterator<ItemStack> all() {
        Stream<ItemStack> items = StreamSupport.stream(allItems().spliterator(), false)
            .flatMap(
                item -> Arrays.stream(subtypes(item))
                    .mapToObj(subtype -> new ItemStack(item, 1, subtype)));
        Stream<ItemStack> oreDictionary = Arrays.stream(OreDictionary.getOreNames())
            .flatMap(name -> Arrays.stream(entries(name)))
            .filter(SampleItems::isMissing)
            .map(SampleItems::withoutWildcard);
        return Stream.concat(items, oreDictionary)
            .iterator();
    }

    @SuppressWarnings("unchecked")
    private static Iterable<Item> allItems() {
        return Item.itemRegistry;
    }

    private static int[] subtypes(Item item) {
        return SUBTYPES.computeIfAbsent(item, SampleItems::findSubtypes);
    }

    /** The list of subtypes from creative mode does not exist on a dedicated server. */
    private static int[] findSubtypes(Item item) {
        if (item == Items.potionitem) return POTIONS;
        if (item instanceof MetaGeneratedItem gregTech) {
            // Everything below is made from materials and is in the OreDictionary
            return gregTech.mEnabledItems.stream()
                .map(number -> gregTech.mOffset + number)
                .toArray();
        }
        if (item instanceof MetaGeneratedTool tool) {
            // There is a larger gap before the drills, and after them come the turbines
            return tool.mToolStats.keySet()
                .stream()
                .mapToInt(Short::intValue)
                .sorted()
                .toArray();
        }
        if (item.getHasSubtypes()) return namedSubtypes(item);
        // New, used and empty: a full tank does not fit where an empty one is filled
        if (item.isDamageable()) return new int[] { 0, 1, item.getMaxDamage() };
        return new int[] { 0 };
    }

    private static int[] namedSubtypes(Item item) {
        IntStream.Builder subtypes = IntStream.builder();
        Set<String> names = new HashSet<>();
        int last = SUBTYPES_TO_TRY - 1;
        for (int subtype = 0; subtype <= last + GAP && subtype < OreDictionary.WILDCARD_VALUE; subtype++) {
            boolean named = isNewName(item, subtype, names);
            if (subtype >= SUBTYPES_TO_TRY && !named) continue;
            subtypes.add(subtype);
            last = Math.max(last, subtype);
        }
        return subtypes.build()
            .toArray();
    }

    private static boolean isNewName(Item item, int subtype, Set<String> names) {
        try {
            String name = item.getUnlocalizedName(new ItemStack(item, 1, subtype));
            return names.add(name) && StatCollector.canTranslate(name + ".name");
        } catch (RuntimeException | LinkageError error) {
            return false;
        }
    }

    /** Never use stream() or forEach() on this list: Forge did not think of that, it then looks empty. */
    private static ItemStack[] entries(String name) {
        return OreDictionary.getOres(name, false)
            .toArray(new ItemStack[0]);
    }

    private static boolean isMissing(ItemStack entry) {
        if (entry == null || entry.getItem() == null) return false;
        if (entry.hasTagCompound()) return true;
        int subtype = entry.getItemDamage();
        return subtype != OreDictionary.WILDCARD_VALUE && Arrays.binarySearch(subtypes(entry.getItem()), subtype) < 0;
    }

    /** For "any subtype" the OreDictionary writes a number that does not exist as an item. */
    private static ItemStack withoutWildcard(ItemStack entry) {
        boolean anySubtype = entry.getItemDamage() == OreDictionary.WILDCARD_VALUE;
        ItemStack stack = new ItemStack(entry.getItem(), 1, anySubtype ? 0 : entry.getItemDamage());
        stack.setTagCompound(entry.getTagCompound());
        return stack;
    }
}
