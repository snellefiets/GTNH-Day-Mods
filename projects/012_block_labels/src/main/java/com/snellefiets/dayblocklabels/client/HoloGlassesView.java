package com.snellefiets.dayblocklabels.client;

import java.lang.reflect.Field;

import net.dries007.holoInventory.Config;
import net.dries007.holoInventory.client.GroupRenderer;
import net.dries007.holoInventory.client.Renderer;
import net.dries007.holoInventory.items.HoloGlasses;
import net.minecraft.client.Minecraft;

import com.snellefiets.dayblocklabels.DayBlockLabels;

import cpw.mods.fml.relauncher.ReflectionHelper;

/** What HoloInventory shows right now. Only use it if HoloInventory is there. */
final class HoloGlassesView {

    /** The last row of items hangs this far below what HoloInventory calls the height, and so does the item itself. */
    private static final float ROWS_REACH = 1.2F;
    private static final float ITEM_REACH = 0.45F;

    /** HoloInventory tells nobody how large its hologram is. {@code null} if it looks different one day. */
    private final Field[] groups = find(Renderer.class, "itemGroupRenderer", "fluidGroupRenderer");
    private final Field[] measures = find(GroupRenderer.class, "height", "scale", "offset");

    /** Is everything on that a hologram needs: glasses, key and settings? */
    boolean isOn(Minecraft mc) {
        if (!Renderer.INSTANCE.enabled) return false;
        if (mc.gameSettings.thirdPersonView != 0 && !Config.renderThirdPerson) return false;
        return !Config.requireGlasses || HoloGlasses.shouldRender(mc.thePlayer);
    }

    /** @return how far the hologram that was just drawn reaches below its center, in blocks. 0 if there is none */
    float reachBelowCenter() {
        if (groups == null || measures == null) return 0;
        float lowest = 0;
        try {
            for (Field group : groups) {
                Object renderer = group.get(Renderer.INSTANCE);
                float height = measures[0].getFloat(renderer);
                float scale = measures[1].getFloat(renderer);
                float offset = measures[2].getFloat(renderer);
                if (scale > 0) lowest = Math.max(lowest, height * ROWS_REACH + scale * ITEM_REACH - offset);
            }
        } catch (IllegalAccessException error) {
            throw new IllegalStateException(error);
        }
        return lowest * (float) Math.max(0.1, Config.renderScaling);
    }

    private static Field[] find(Class<?> owner, String... names) {
        Field[] fields = new Field[names.length];
        try {
            for (int i = 0; i < names.length; i++) fields[i] = ReflectionHelper.findField(owner, names[i]);
        } catch (ReflectionHelper.UnableToFindFieldException error) {
            DayBlockLabels.LOG.warn("Names of blocks are drawn over the hologram instead of below it", error);
            return null;
        }
        return fields;
    }
}
