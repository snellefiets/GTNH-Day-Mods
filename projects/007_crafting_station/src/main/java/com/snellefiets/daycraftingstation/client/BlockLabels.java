package com.snellefiets.daycraftingstation.client;

import java.lang.reflect.Method;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.jetbrains.annotations.Nullable;

import com.snellefiets.daycraftingstation.storage.ErrorLog;
import com.snellefiets.daycraftingstation.storage.Marks;

import cpw.mods.fml.common.Loader;

/**
 * Asks Day Block Labels what its labels on a block show. This mod works the same without it and does not even need it
 * for building, that is why it asks by reflection.
 */
final class BlockLabels {

    private static final String OTHER_MOD = "dayblocklabels";
    private static final String CONTENT = "com.snellefiets.dayblocklabels.api.LabelContent";
    /** Null if the mod is not there or cannot be asked yet. */
    @Nullable
    private static final BlockLabels INSTALLED = find();

    private final Method of;
    private final Method name;
    private final Method icons;

    private BlockLabels(Class<?> content) throws NoSuchMethodException {
        of = content.getMethod("of", World.class, int.class, int.class, int.class);
        name = content.getMethod("name");
        icons = content.getMethod("icons");
    }

    static Marks at(World world, int x, int y, int z) {
        if (INSTALLED == null) return Marks.NONE;
        try {
            return INSTALLED.ask(world, x, y, z);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError foreign) {
            ErrorLog.once("No names and icons from the Block Labels", OTHER_MOD, foreign);
            return Marks.NONE;
        }
    }

    @SuppressWarnings("unchecked")
    private Marks ask(World world, int x, int y, int z) throws ReflectiveOperationException {
        Object content = of.invoke(null, world, x, y, z);
        return new Marks((String) name.invoke(content), (List<List<ItemStack>>) icons.invoke(content));
    }

    @Nullable
    private static BlockLabels find() {
        if (!Loader.isModLoaded(OTHER_MOD)) return null;
        try {
            return new BlockLabels(Class.forName(CONTENT));
        } catch (ReflectiveOperationException olderVersion) {
            // Versions before 0.6.0 cannot be asked. That is no error, there is just nothing to show
            return null;
        }
    }
}
