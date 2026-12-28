package com.snellefiets.daywaterflows.sealing;

import java.util.function.BooleanSupplier;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

import com.snellefiets.daywaterflows.config.SealingConfig;

/** What does not stand out where something is closed. */
enum SealMaterial {

    STONE,
    SANDSTONE,
    DIRT;

    /** This many blocks below sea level the stone begins. */
    private static final int STONE_BELOW = 5;

    /** Stone below, sandstone above by the sea and in the desert, otherwise dirt. */
    static SealMaterial of(int y, int seaLevel, BooleanSupplier isSandy) {
        if (y <= seaLevel - STONE_BELOW) {
            return STONE;
        }
        return isSandy.getAsBoolean() ? SANDSTONE : DIRT;
    }

    static Block at(World world, int x, int y, int z) {
        return switch (of(y, SealingConfig.seaLevel, () -> isSandy(world.getBiomeGenForCoords(x, z)))) {
            case STONE -> Blocks.stone;
            case SANDSTONE -> Blocks.sandstone;
            case DIRT -> Blocks.dirt;
        };
    }

    private static boolean isSandy(BiomeGenBase biome) {
        return BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.SANDY)
            || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.BEACH)
            || BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.OCEAN);
    }
}
