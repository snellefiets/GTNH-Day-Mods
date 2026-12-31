package com.snellefiets.daycreatures.tree;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class BlockKindsTest {

    @BeforeAll
    static void start() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static boolean isPlant(Block block) {
        return BlockKinds.isPlant(block.defaultBlockState());
    }

    @Test
    void plantsHideASmallAnimal() {
        Block[] plants = { Blocks.SHORT_GRASS, Blocks.TALL_GRASS, Blocks.FERN, Blocks.DEAD_BUSH, Blocks.POPPY,
            Blocks.ROSE_BUSH, Blocks.SWEET_BERRY_BUSH, Blocks.VINE, Blocks.CAVE_VINES, Blocks.WHEAT, Blocks.CARROTS,
            Blocks.OAK_SAPLING, Blocks.AZALEA, Blocks.SUGAR_CANE, Blocks.BROWN_MUSHROOM };
        for (Block plant : plants) assertTrue(isPlant(plant), plant.toString());
    }

    @Test
    void whatElseOneWalksThroughDoesNot() {
        Block[] others = { Blocks.AIR, Blocks.LADDER, Blocks.COBWEB, Blocks.FIRE, Blocks.TRIPWIRE, Blocks.LEVER,
            Blocks.TORCH, Blocks.WALL_TORCH, Blocks.RAIL, Blocks.SNOW, Blocks.LEAF_LITTER, Blocks.WATER,
            Blocks.SEAGRASS, Blocks.STONE };
        for (Block other : others) assertFalse(isPlant(other), other.toString());
    }
}
