package com.snellefiets.daylib.api;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.IBlockAccess;

import gregtech.common.blocks.MaterialMachines;

/**
 * Base for every block that is broken like a GregTech machine: only the wrench gives it back, with other tools nothing
 * drops. Monsters do not spawn on it.
 */
public abstract class MachineBlock extends Block {

    /**
     * @param modId the mod the block belongs to
     * @param name  the same name as in the registry, language key and texture are made from it
     */
    protected MachineBlock(String modId, String name) {
        super(new MaterialMachines());
        setBlockName(modId + "." + name);
        setBlockTextureName(modId + ":" + name);
        setCreativeTab(CreativeTabs.tabRedstone);
        setHardness(1.0F);
        setResistance(10.0F);
        setStepSound(soundTypeMetal);
        setHarvestLevel("wrench", 1);
    }

    @Override
    public boolean canCreatureSpawn(EnumCreatureType type, IBlockAccess world, int x, int y, int z) {
        return false;
    }
}
