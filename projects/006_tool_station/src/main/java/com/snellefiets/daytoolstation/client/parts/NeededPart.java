package com.snellefiets.daytoolstation.client.parts;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import tconstruct.library.TConstructRegistry;
import tconstruct.library.tools.DynamicToolPart;
import tconstruct.tools.TinkerTools;
import tconstruct.weaponry.TinkerWeaponry;

/** A part a tool consists of, no matter which material it is made of. */
final class NeededPart {

    private final Item item;
    /** What goes into the slot instead, because the part itself does not exist as an item. Mostly empty. */
    private final List<ItemStack> standIns;
    /** Made of iron, because every player knows that. Otherwise of the first material there is. */
    final ItemStack picture;

    NeededPart(Item item) {
        this.item = item;
        standIns = item == TinkerWeaponry.partArrowShaft ? arrowShafts() : Collections.emptyList();
        picture = standIns.isEmpty() ? picture(item) : standIns.get(0);
    }

    /** In the language the player has chosen right now. */
    String name() {
        if (item instanceof DynamicToolPart part) {
            return PartName.withoutMaterial(StatCollector.translateToLocal("toolpart." + part.partName));
        }
        return StatCollector.translateToLocal(item.getUnlocalizedName() + ".name");
    }

    /** The items to choose from if the name of the part does not say it. Mostly empty. */
    List<String> choices() {
        return standIns.stream()
            .map(ItemStack::getDisplayName)
            .distinct()
            .collect(Collectors.toList());
    }

    private static List<ItemStack> arrowShafts() {
        return TConstructRegistry.customMaterials.stream()
            .filter(material -> material.input != null && material.craftingItem != null)
            .filter(material -> material.craftingItem.getItem() == TinkerWeaponry.partArrowShaft)
            .map(material -> material.input)
            .collect(Collectors.toList());
    }

    private static ItemStack picture(Item item) {
        List<ItemStack> materials = new ArrayList<>();
        item.getSubItems(item, null, materials);
        return materials.stream()
            .filter(NeededPart::isIron)
            .findFirst()
            .orElseGet(() -> materials.isEmpty() ? new ItemStack(item) : materials.get(0));
    }

    /** Bowstrings and fletchings are no tool parts of this kind and count their materials differently. */
    private static boolean isIron(ItemStack stack) {
        return stack.getItem() instanceof DynamicToolPart part
            && part.getMaterialID(stack) == TinkerTools.MaterialID.Iron;
    }
}
