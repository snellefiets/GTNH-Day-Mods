package com.snellefiets.dayoutfitchest.client;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.ItemArmor;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.MinecraftForge;

import com.snellefiets.dayoutfitchest.DayOutfitChest;
import com.snellefiets.dayoutfitchest.window.OutfitContainer;
import com.snellefiets.dayoutfitchest.window.Section;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** The outlines in empty slots, they say what belongs there. */
public final class GhostIcons {

    /** Type of the big picture with all items. */
    private static final int ITEM_TEXTURES = 1;
    /** In the order of the slots, both backpacks look the same. */
    private static final String[] GEAR = { "goggles", "gloves", "belt", "backpack", "backpack" };

    private static final IIcon[] gear = new IIcon[GEAR.length];
    private static IIcon offHand;

    private GhostIcons() {}

    /** In preInit, Minecraft puts the pictures of all items together after that. */
    public static void register() {
        MinecraftForge.EVENT_BUS.register(new GhostIcons());
    }

    @SubscribeEvent
    public void load(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() != ITEM_TEXTURES) return;
        for (int i = 0; i < GEAR.length; i++) gear[i] = icon(event.map, GEAR[i]);
        offHand = icon(event.map, "off_hand");
    }

    private static IIcon icon(IIconRegister textures, String name) {
        return textures.registerIcon(DayOutfitChest.MOD_ID + ":empty_" + name);
    }

    static void showIn(OutfitContainer container) {
        for (int i = 0; i < Section.ARMOR.size; i++) {
            container.slot(Section.ARMOR, i)
                .setBackgroundIcon(ItemArmor.func_94602_b(i));
        }
        for (int i = 0; i < gear.length; i++) {
            container.slot(Section.GEAR, i)
                .setBackgroundIcon(gear[i]);
        }
        container.slot(Section.OFF_HAND, 0)
            .setBackgroundIcon(offHand);
    }
}
