package com.snellefiets.daylib.glass;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import com.snellefiets.daylib.DayLib;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Knows nothing by itself, see {@link Inspectors}. What happens while holding it is all on the client. */
public final class ItemInspectionGlass extends Item {

    /** Part of the save, never change it. */
    public static final String NAME = "inspection_glass";

    private static final String TEXT = DayLib.MOD_ID + "." + NAME + ".";

    public ItemInspectionGlass() {
        setUnlocalizedName(DayLib.MOD_ID + "." + NAME);
        setTextureName(DayLib.MOD_ID + ":" + NAME);
        setMaxStackSize(1);
        setFull3D();
    }

    public static boolean isHeldBy(EntityPlayer player) {
        ItemStack held = player.getCurrentEquippedItem();
        return held != null && held.getItem() instanceof ItemInspectionGlass;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal(TEXT + "look"));
        lines.add(StatCollector.translateToLocal(TEXT + "report"));
        StringBuilder topics = new StringBuilder();
        for (String topic : Inspectors.registered()
            .topics()) {
            if (topics.length() > 0) topics.append(", ");
            topics.append(StatCollector.translateToLocal(topic));
        }
        if (topics.length() > 0) lines.add(StatCollector.translateToLocalFormatted(TEXT + "topics", topics));
    }
}
