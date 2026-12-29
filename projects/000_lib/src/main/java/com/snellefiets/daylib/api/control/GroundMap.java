package com.snellefiets.daylib.api.control;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockWall;
import net.minecraft.block.IGrowable;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import com.snellefiets.daylib.api.service.ServiceMessages;

/** The ground from above, as letters: what is there, and how high. Only looks at loaded chunks. */
public final class GroundMap {

    private static final char UNKNOWN = '?';
    private static final int NOWHERE = -1;
    private static final List<Material> FROZEN = Arrays
        .asList(Material.snow, Material.craftedSnow, Material.ice, Material.packedIce);

    private static final Map<String, String> LEGEND = new LinkedHashMap<>();

    static {
        LEGEND.put(".", "grass");
        LEGEND.put("d", "dirt");
        LEGEND.put("s", "sand");
        LEGEND.put("r", "rock");
        LEGEND.put("i", "snow or ice");
        LEGEND.put("~", "water");
        LEGEND.put("!", "lava");
        LEGEND.put("T", "tree");
        LEGEND.put("c", "crops");
        LEGEND.put("#", "fence or wall");
        LEGEND.put("M", "machine or chest");
        LEGEND.put("B", "built by somebody");
        LEGEND.put(String.valueOf(UNKNOWN), "unknown");
    }

    private final World world;
    private final int left;
    private final int top;
    private final int size;

    /** @param size in blocks, from one side to the other */
    public GroundMap(World world, int middleX, int middleZ, int size) {
        this.world = world;
        this.size = size;
        left = middleX - size / 2;
        top = middleZ - size / 2;
    }

    /** @param height what counts as level, as y */
    public Map<String, Object> draw(int height) {
        List<String> rows = new ArrayList<>();
        List<String> heights = new ArrayList<>();
        for (int z = top; z < top + size; z++) {
            StringBuilder row = new StringBuilder();
            StringBuilder up = new StringBuilder();
            for (int x = left; x < left + size; x++) {
                int above = firstFree(x, z);
                row.append(above == NOWHERE ? UNKNOWN : ground(x, above, z));
                up.append(above == NOWHERE ? UNKNOWN : height(above - height));
            }
            rows.add(row.toString());
            heights.add(up.toString());
        }
        return ServiceMessages.of(
            "left",
            left,
            "top",
            top,
            "rows",
            rows,
            "legend",
            LEGEND,
            "heights",
            heights,
            "heights_legend",
            "0 as high as you, 1 to 9 blocks higher, a to i one to nine blocks lower");
    }

    /** The first block that is not solid, seen from above, {@link #NOWHERE} if it is not loaded. */
    private int firstFree(int x, int z) {
        if (!world.blockExists(x, 64, z)) return NOWHERE;
        Chunk chunk = world.getChunkFromBlockCoords(x, z);
        // The first block above everything that takes light
        int above = chunk.getHeightValue(x & 15, z & 15);
        // Chests, fences and glass let the light through and stand on top of it
        while (above < 255 && isSolid(chunk.getBlock(x & 15, above, z & 15))) above++;
        return above;
    }

    private static boolean isSolid(Block block) {
        return block.getMaterial()
            .blocksMovement();
    }

    private static char height(int up) {
        return (char) (up >= 0 ? '0' + Math.min(9, up) : 'a' - 1 + Math.min(9, -up));
    }

    private char ground(int x, int above, int z) {
        Chunk chunk = world.getChunkFromBlockCoords(x, z);
        Block plant = chunk.getBlock(x & 15, above, z & 15);
        if (plant instanceof IGrowable && plant != Blocks.tallgrass && plant != Blocks.double_plant) return 'c';
        if (plant.getMaterial() == Material.snow) return 'i';
        if (above == 0) return UNKNOWN;
        Block block = chunk.getBlock(x & 15, above - 1, z & 15);
        Material material = block.getMaterial();
        if (material == Material.water) return '~';
        if (material == Material.lava) return '!';
        if (material == Material.leaves || block.isWood(world, x, above - 1, z)) return 'T';
        if (block instanceof BlockFence || block instanceof BlockWall) return '#';
        if (block.hasTileEntity(chunk.getBlockMetadata(x & 15, above - 1, z & 15))) return 'M';
        if (block == Blocks.farmland) return 'c';
        if (material == Material.grass) return '.';
        if (material == Material.ground || material == Material.clay) return 'd';
        if (material == Material.sand) return 's';
        if (FROZEN.contains(material)) return 'i';
        if (block == Blocks.stone || material == Material.rock && isNatural(block, x, above - 1, z)) return 'r';
        return 'B';
    }

    private boolean isNatural(Block block, int x, int y, int z) {
        return block == Blocks.bedrock || block == Blocks.obsidian
            || block == Blocks.netherrack
            || block == Blocks.end_stone
            || block.getUnlocalizedName()
                .toLowerCase()
                .contains("ore")
            || block.isReplaceableOreGen(world, x, y, z, Blocks.stone);
    }
}
