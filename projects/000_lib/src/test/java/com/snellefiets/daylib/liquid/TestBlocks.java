package com.snellefiets.daylib.liquid;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

/** Adds blocks without Forge and its fluid registry having to run. */
public final class TestBlocks {

    private TestBlocks() {}

    public static Block add(String name) {
        Block block = create();
        LiquidBlocks.add(name, block);
        return block;
    }

    public static Block create() {
        return new Block(Material.rock) {};
    }
}
