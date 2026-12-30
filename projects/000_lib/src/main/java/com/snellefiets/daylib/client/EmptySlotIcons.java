package com.snellefiets.daylib.client;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

import net.minecraft.util.IIcon;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.MinecraftForge;

import com.snellefiets.daylib.DayLib;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** The outlines in empty slots, they say what belongs there. */
public final class EmptySlotIcons {

    public enum Outline {
        GOGGLES,
        GLOVES,
        BELT,
        BACKPACK,
        OFF_HAND
    }

    /** Type of the big picture with all items. */
    private static final int ITEM_TEXTURES = 1;
    private static final EmptySlotIcons LOADED = new EmptySlotIcons();

    private final Map<Outline, IIcon> icons = new EnumMap<>(Outline.class);

    private EmptySlotIcons() {}

    /** In preInit, Minecraft puts the pictures of all items together after that. */
    public static void register() {
        MinecraftForge.EVENT_BUS.register(LOADED);
    }

    public static IIcon of(Outline outline) {
        return LOADED.icons.get(outline);
    }

    @SubscribeEvent
    public void load(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() != ITEM_TEXTURES) return;
        for (Outline outline : Outline.values()) {
            String name = outline.name()
                .toLowerCase(Locale.ROOT);
            icons.put(outline, event.map.registerIcon(DayLib.MOD_ID + ":empty_" + name));
        }
    }
}
