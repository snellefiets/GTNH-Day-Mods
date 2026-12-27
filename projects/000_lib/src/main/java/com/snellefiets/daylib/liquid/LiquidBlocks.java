package com.snellefiets.daylib.liquid;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

import com.snellefiets.daylib.DayLib;
import com.snellefiets.daylib.api.WorldLiquid;

/**
 * Which block belongs to which liquid. This comes from the fluid registry of Forge, where the mods enter their blocks
 * themselves. So the library does not have to know any of them.
 */
public final class LiquidBlocks {

    private static final Map<String, Block> BLOCKS = new HashMap<>();
    private static final Map<Block, String> NAMES = new IdentityHashMap<>();

    private LiquidBlocks() {}

    /** Call only once all mods are loaded. */
    public static void find() {
        for (String name : new String[] { WorldLiquid.WATER, WorldLiquid.CREOSOTE }) {
            Fluid fluid = FluidRegistry.getFluid(name);
            Block block = fluid == null ? null : fluid.getBlock();
            if (block == null) {
                DayLib.LOG.info("Liquid {}: no block in the world", name);
            } else {
                add(name, block);
                DayLib.LOG.info("Liquid {}: {}", name, Block.blockRegistry.getNameForObject(block));
            }
        }
        // Water has two blocks in Minecraft, Forge only names the still one
        NAMES.put(Blocks.water, WorldLiquid.WATER);
        NAMES.put(Blocks.flowing_water, WorldLiquid.WATER);
    }

    static void add(String name, Block block) {
        BLOCKS.put(name, block);
        NAMES.put(block, name);
    }

    public static Block block(String name) {
        return BLOCKS.get(name);
    }

    public static String name(Block block) {
        return NAMES.get(block);
    }
}
