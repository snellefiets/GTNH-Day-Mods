package com.snellefiets.daycreatures.nut;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class SeedlingTest {

    @BeforeAll
    static void start() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void everyTreeHasItsSeedling() {
        int trees = 0;
        for (Block block : BuiltInRegistries.BLOCK) {
            if (!(block instanceof LeavesBlock)) continue;
            String leaves = BuiltInRegistries.BLOCK.getKey(block)
                .toString();
            assertNotNull(new Seedling(Seedling.nameFor(leaves)).block(), leaves);
            trees++;
        }
        assertTrue(trees > 9, "only " + trees);
    }

    @Test
    void treesOfOtherModsToo() {
        assertEquals("other:fig_sapling", Seedling.nameFor("other:fig_leaves"));
    }
}
