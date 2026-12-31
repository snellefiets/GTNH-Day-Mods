package com.snellefiets.daycreatures.nut;

import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import com.snellefiets.daycreatures.tree.BlockKinds;
import com.snellefiets.daycreatures.tree.Tree;
import com.snellefiets.daycreatures.tree.WorldLook;

/** What grows out of a nut: the seedling of the tree it came from. */
public final class Seedling {

    /** So far above the lowest log it looks for leaves. */
    private static final int HIGHEST = 32;
    private static final int LOWEST = 2;
    private static final String LEAVES = "_leaves";
    private static final String SAPLING = "_sapling";
    /** One seedling for all three colours. */
    private static final String POPLAR = "minecraft:poplar_sapling";
    private static final Map<String, String> UNLIKE = Map.of(
        "minecraft:mangrove_leaves",
        "minecraft:mangrove_propagule",
        "minecraft:azalea_leaves",
        "minecraft:azalea",
        "minecraft:flowering_azalea_leaves",
        "minecraft:flowering_azalea",
        "minecraft:red_poplar_leaves",
        POPLAR,
        "minecraft:orange_poplar_leaves",
        POPLAR,
        "minecraft:yellow_poplar_leaves",
        POPLAR);

    /** Name in the block registry. */
    final String name;

    public Seedling(String name) {
        this.name = name;
    }

    /** @return {@code null} if nobody can tell from the leaves which seedling belongs to it */
    public static Seedling of(Level world, Tree tree) {
        for (int y = tree.y + LOWEST; y <= tree.y + HIGHEST; y++) {
            for (int side = 0; side < 9; side++) {
                BlockPos at = new BlockPos(tree.x + side % 3 - 1, y, tree.z + side / 3 - 1);
                BlockState block = WorldLook.blockAt(world, at);
                if (BlockKinds.isLeaves(block)) return of(block.getBlock());
            }
        }
        return null;
    }

    /** Leaves and seedling of a tree are called alike, apart from a few. */
    static String nameFor(String leaves) {
        return UNLIKE.getOrDefault(leaves, leaves.replace(LEAVES, SAPLING));
    }

    private static Seedling of(Block leaves) {
        String name = BuiltInRegistries.BLOCK.getKey(leaves)
            .toString();
        Seedling seedling = new Seedling(nameFor(name));
        Block block = seedling.block();
        return block != null && BlockKinds.isSeedling(block.defaultBlockState()) ? seedling : null;
    }

    /** @return {@code null} if there is no such block */
    Block block() {
        Identifier id = Identifier.tryParse(name);
        return id == null ? null
            : BuiltInRegistries.BLOCK.getOptional(id)
                .orElse(null);
    }

    @Override
    public String toString() {
        return name;
    }
}
