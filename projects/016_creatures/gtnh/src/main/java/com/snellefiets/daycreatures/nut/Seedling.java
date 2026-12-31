package com.snellefiets.daycreatures.nut;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.IGrowable;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraftforge.common.IPlantable;

import com.snellefiets.daycreatures.tree.Tree;

import cpw.mods.fml.common.registry.GameData;

/** What grows out of a nut: the seedling of the tree it came from. */
public final class Seedling {

    /** So far above the lowest log it looks for leaves. */
    private static final int HIGHEST = 32;
    private static final int LOWEST = 2;

    /** Name in the block registry. */
    final String name;
    final int metadata;

    public Seedling(String name, int metadata) {
        this.name = name;
        this.metadata = metadata;
    }

    /** @return {@code null} if nobody can tell from the leaves which seedling belongs to it */
    public static Seedling of(World world, Tree tree) {
        for (int y = tree.y + LOWEST; y <= tree.y + HIGHEST; y++) {
            for (int side = 0; side < 9; side++) {
                int x = tree.x + side % 3 - 1;
                int z = tree.z + side / 3 - 1;
                Block block = world.getBlock(x, y, z);
                if (block.isLeaves(world, x, y, z)) return of(block, world.getBlockMetadata(x, y, z), world.rand);
            }
        }
        return null;
    }

    private static Seedling of(Block leaves, int metadata, Random random) {
        Item drop = leaves.getItemDropped(metadata, random, 0);
        Block block = drop == null ? null : Block.getBlockFromItem(drop);
        boolean isSeedling = block instanceof IGrowable && block instanceof IPlantable;
        // Leaves of some mods have the seedlings of Minecraft as drops and never use them
        if (!isSeedling || !modOf(leaves).equals(modOf(block))) return null;
        return new Seedling(nameOf(block), leaves.damageDropped(metadata));
    }

    private static String nameOf(Block block) {
        return GameData.getBlockRegistry()
            .getNameForObject(block);
    }

    private static String modOf(Block block) {
        String name = nameOf(block);
        return name.substring(0, Math.max(0, name.indexOf(':')));
    }

    /** @return {@code null} if its mod is gone */
    Block block() {
        return GameData.getBlockRegistry()
            .containsKey(name) ? Block.getBlockFromName(name) : null;
    }

    @Override
    public String toString() {
        return name + " " + metadata;
    }
}
