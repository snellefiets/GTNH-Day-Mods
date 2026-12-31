package com.snellefiets.daycreatures.tree;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.block.BlockLilyPad;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockSapling;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

/** The real world. Never loads or generates a chunk. Server thread only. */
public final class WorldLook implements SiteLook, WaterLook {

    /** Whoever sinks in deeper has mud over their head, small animals are not taller. Part of a block. */
    private static final double FIRM = 0.8;

    private static final Set<Material> BUILT_OF = new HashSet<>(
        Arrays.asList(
            Material.wood,
            Material.iron,
            Material.anvil,
            Material.glass,
            Material.redstoneLight,
            Material.circuits,
            Material.cloth,
            Material.carpet,
            Material.piston,
            Material.cake));
    private static final Set<Block> BUILT = new HashSet<>(
        Arrays.asList(
            Blocks.farmland,
            Blocks.cobblestone,
            Blocks.cobblestone_wall,
            Blocks.stonebrick,
            Blocks.brick_block,
            Blocks.stone_slab,
            Blocks.double_stone_slab));

    private final World world;
    /** Most looks go to the same chunk as the one before. */
    private Chunk last;

    public WorldLook(World world) {
        this.world = world;
    }

    private Chunk chunk(int x, int z) {
        int cx = x >> 4;
        int cz = z >> 4;
        if (last != null && last.xPosition == cx && last.zPosition == cz && last.isChunkLoaded) return last;
        if (!world.getChunkProvider()
            .chunkExists(cx, cz)) {
            return null;
        }
        last = world.getChunkFromChunkCoords(cx, cz);
        return last;
    }

    @Override
    public Kind kind(int x, int y, int z) {
        if (y < 0) return Kind.UNKNOWN;
        if (y > 255) return Kind.FREE;
        Chunk chunk = chunk(x, z);
        if (chunk == null) return Kind.UNKNOWN;
        Block block = chunk.getBlock(x & 15, y, z & 15);
        Material material = block.getMaterial();
        if (material == Material.air) return Kind.FREE;
        if (material.isLiquid()) return Kind.LIQUID;
        if (block.isLeaves(world, x, y, z)) return Kind.LEAVES;
        if (block.isWood(world, x, y, z)) return Kind.WOOD;
        if (!material.blocksMovement()) return Kind.FREE;
        boolean natural = material == Material.grass || material == Material.ground
            || material == Material.sand
            || material == Material.clay;
        if (!natural) return Kind.SOLID;
        return isFirm(block, x, y, z) ? Kind.SOIL : Kind.SOFT;
    }

    private boolean isFirm(Block block, int x, int y, int z) {
        AxisAlignedBB box = block.getCollisionBoundingBoxFromPool(world, x, y, z);
        return box != null && box.maxY - y >= FIRM;
    }

    @Override
    public double water(int x, int y, int z) {
        Chunk chunk = y < 0 || y > 255 ? null : chunk(x, z);
        Block block = chunk == null ? Blocks.air : chunk.getBlock(x & 15, y, z & 15);
        // Creosote and other liquids of mods say they are water too, but they are other blocks
        boolean isWater = block instanceof BlockLiquid && block.getMaterial() == Material.water;
        return isWater ? 1 - BlockLiquid.getLiquidHeightPercent(chunk.getBlockMetadata(x & 15, y, z & 15)) : 0;
    }

    @Override
    public boolean isAfloat(int x, int y, int z) {
        Chunk chunk = y < 0 || y > 255 ? null : chunk(x, z);
        return chunk != null && chunk.getBlock(x & 15, y, z & 15) instanceof BlockLilyPad;
    }

    @Override
    public int top(int x, int z) {
        Chunk chunk = chunk(x, z);
        return chunk == null ? -1 : chunk.getPrecipitationHeight(x & 15, z & 15) - 1;
    }

    @Override
    public boolean loaded(int x, int z) {
        return chunk(x, z) != null;
    }

    @Override
    public boolean isSeedling(int x, int y, int z) {
        Chunk chunk = y < 0 || y > 255 ? null : chunk(x, z);
        return chunk != null && chunk.getBlock(x & 15, y, z & 15) instanceof BlockSapling;
    }

    @Override
    public boolean isBuilt(int x, int y, int z) {
        Chunk chunk = y < 0 || y > 255 ? null : chunk(x, z);
        if (chunk == null) return false;
        Block block = chunk.getBlock(x & 15, y, z & 15);
        if (block.getMaterial() == Material.air) return false;
        boolean isTree = block.isWood(world, x, y, z) || block.isLeaves(world, x, y, z);
        if (isTree) return false;
        return BUILT_OF.contains(block.getMaterial()) || BUILT.contains(block)
            || block.hasTileEntity(chunk.getBlockMetadata(x & 15, y, z & 15));
    }

    @Override
    public boolean isGrass(int x, int y, int z) {
        Chunk chunk = y < 0 || y > 255 ? null : chunk(x, z);
        return chunk != null && chunk.getBlock(x & 15, y, z & 15)
            .getMaterial() == Material.grass;
    }
}
