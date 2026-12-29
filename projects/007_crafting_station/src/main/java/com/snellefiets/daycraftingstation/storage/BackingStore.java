package com.snellefiets.daycraftingstation.storage;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

/**
 * The object in which a chest keeps its contents. Two Ender Chests of the same color point to the same one. While
 * something is in it, the stacks reveal that, for empty chests only this look inside does.
 */
final class BackingStore {

    private static final ClassValue<List<Field>> FIELDS = new ClassValue<List<Field>>() {

        @Override
        protected List<Field> computeValue(Class<?> chest) {
            List<Field> found = new ArrayList<>();
            for (Class<?> type = chest; type != TileEntity.class; type = type.getSuperclass()) {
                for (Field field : DoubleChest.fieldsOf(type)) {
                    if (Modifier.isStatic(field.getModifiers()) || !holdsContents(field.getType())) continue;
                    field.setAccessible(true);
                    found.add(field);
                }
            }
            return found;
        }
    };

    private BackingStore() {}

    /** Another chest does not count, that is just how a chest remembers its second half. */
    private static boolean holdsContents(Class<?> type) {
        return type == ItemStack[].class
            || IInventory.class.isAssignableFrom(type) && !TileEntity.class.isAssignableFrom(type);
    }

    static List<Object> of(TileEntity chest) {
        List<Object> backingStores = new ArrayList<>();
        try {
            for (Field field : FIELDS.get(chest.getClass())) {
                Object contents = field.get(chest);
                if (contents != null && !(contents instanceof TileEntity)) backingStores.add(contents);
            }
        } catch (IllegalAccessException impossible) {
            throw new IllegalStateException(impossible);
        }
        return backingStores;
    }
}
