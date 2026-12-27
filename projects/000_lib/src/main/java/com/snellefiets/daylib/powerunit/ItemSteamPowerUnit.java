package com.snellefiets.daylib.powerunit;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import com.gtnewhorizon.structurelib.structure.ISpecialItemBlock;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The item of the Steam Power Unit. Only the placed block has a direction, the item always has damage 0. */
public class ItemSteamPowerUnit extends ItemBlock implements ISpecialItemBlock {

    public ItemSteamPowerUnit(Block block) {
        super(block);
    }

    /** Otherwise the hologram projector looks in the inventory for an item with the direction as its damage. */
    @Override
    public int getItemMetaFromBlockMeta(Block block, int blockMeta) {
        return 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal("tile.daylib.dampfaggregat.touch"));
        lines.add(StatCollector.translateToLocal("tile.daylib.dampfaggregat.hint"));
    }
}
