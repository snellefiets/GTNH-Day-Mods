package com.snellefiets.daylib.api;

import java.util.List;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

/**
 * A plain item whose tooltip says what to do with it. The lines are in the language file of the mod, for example
 * {@code item.dayfuels.creosote_ball.tooltip.1}.
 */
public final class ItemWithTooltip extends Item {

    private final int tooltipLines;

    /** The picture has the same name as the item. */
    public ItemWithTooltip(String modId, String name, int tooltipLines) {
        this.tooltipLines = tooltipLines;
        setUnlocalizedName(modId + "." + name);
        setTextureName(modId + ":" + name);
        setCreativeTab(CreativeTabs.tabMaterials);
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> lines, boolean advanced) {
        for (int i = 1; i <= tooltipLines; i++) {
            lines.add(StatCollector.translateToLocal(getUnlocalizedName() + ".tooltip." + i));
        }
    }
}
