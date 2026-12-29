package com.snellefiets.daywaterflows.gaps;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

import net.minecraft.block.Block;

import com.snellefiets.daywaterflows.DayWaterFlows;

/** Blocks that are listed by their names in the config. */
final class ListedBlocks {

    private final Set<Block> blocks = Collections.newSetFromMap(new IdentityHashMap<>());

    ListedBlocks(String[] names) {
        for (String name : names) {
            // Whoever asks for an unknown name gets air
            if (Block.blockRegistry.containsKey(name)) {
                blocks.add((Block) Block.blockRegistry.getObject(name));
            } else {
                DayWaterFlows.LOG.info("Block {} from the config is not in this game", name);
            }
        }
    }

    boolean contains(Block block) {
        return blocks.contains(block);
    }
}
