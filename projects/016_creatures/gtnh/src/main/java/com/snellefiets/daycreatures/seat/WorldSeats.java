package com.snellefiets.daycreatures.seat;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import com.snellefiets.daycreatures.DayCreatures;
import com.snellefiets.daycreatures.tree.WorldLook;

/** The blocks of the real world, as seats. Server thread only. */
public final class WorldSeats implements SeatLook {

    /** So close to the edge of a narrow block it does not stand. */
    private static final double INSET = 0.1;

    private final World world;
    private final WorldLook look;
    /** Blocks of other mods that threw an error. Each is reported once. */
    private final Set<Block> broken = new HashSet<>();

    public WorldSeats(World world, WorldLook look) {
        this.world = world;
        this.look = look;
    }

    @Override
    public Kind kind(int x, int y, int z) {
        return look.kind(x, y, z);
    }

    @Override
    public int top(int x, int z) {
        return look.top(x, z);
    }

    @Override
    public boolean loaded(int x, int z) {
        return look.loaded(x, z);
    }

    @Override
    public boolean isGrass(int x, int y, int z) {
        return look.isGrass(x, y, z);
    }

    @Override
    public double[] surface(int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        if (!block.isNormalCube() && isAtTheEdge(x, z)) return null;
        try {
            return surface(block, x, y, z);
        } catch (RuntimeException | LinkageError error) {
            report(block, error);
            return null;
        }
    }

    /** A fence or a pane asks its neighbours for its shape, and Minecraft would load their chunk for that. */
    private boolean isAtTheEdge(int x, int z) {
        return !look.loaded(x - 1, z) || !look.loaded(x + 1, z) || !look.loaded(x, z - 1) || !look.loaded(x, z + 1);
    }

    private double[] surface(Block block, int x, int y, int z) {
        List<AxisAlignedBB> boxes = new ArrayList<>();
        AxisAlignedBB cell = AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 2, z + 1);
        block.addCollisionBoxesToList(world, x, y, z, cell, boxes, null);
        AxisAlignedBB highest = null;
        for (AxisAlignedBB box : boxes) if (highest == null || box.maxY > highest.maxY) highest = box;
        if (highest == null) return null;
        double height = highest.maxY;
        if (height > y + 1) {
            // A fence stops everybody one and a half blocks high, but one sees only a single one
            block.setBlockBoundsBasedOnState(world, x, y, z);
            height = y + Math.min(1, block.getBlockBoundsMaxY());
        }
        double snow = snow(x, y + 1, z);
        return new double[] { middle(x, highest.minX, highest.maxX), snow > 0 ? y + 1 + snow : height,
            middle(z, highest.minZ, highest.maxZ) };
    }

    private double snow(int x, int y, int z) {
        Block above = world.getBlock(x, y, z);
        if (above.getMaterial() != Material.snow) return 0;
        above.setBlockBoundsBasedOnState(world, x, y, z);
        return above.getBlockBoundsMaxY();
    }

    /** As close to the middle of the cell as the block allows. */
    private static double middle(int cell, double from, double to) {
        double inset = Math.min(INSET, (to - from) / 2);
        return Math.max(from + inset, Math.min(to - inset, cell + 0.5));
    }

    @Override
    public boolean hurts(int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        try {
            return Hurts.touching(world, x, y, z);
        } catch (RuntimeException | LinkageError error) {
            report(block, error);
            return true;
        }
    }

    @Override
    public boolean isBuilt(int x, int y, int z) {
        if (look.kind(x, y, z) != Kind.SOLID) return false;
        Block block = world.getBlock(x, y, z);
        Material material = block.getMaterial();
        boolean frozen = material == Material.ice || material == Material.packedIce || material == Material.craftedSnow;
        boolean desert = block == Blocks.sandstone || block == Blocks.hardened_clay
            || block == Blocks.stained_hardened_clay;
        return !frozen && !desert && !block.isReplaceableOreGen(world, x, y, z, Blocks.stone);
    }

    @Override
    public boolean isClear(int x, int y, int z) {
        Material material = world.getBlock(x, y, z)
            .getMaterial();
        return material == Material.air || material == Material.snow;
    }

    private void report(Block block, Throwable error) {
        if (!broken.add(block)) return;
        DayCreatures.LOG
            .warn("Birds stay away from {}, it threw an error", Block.blockRegistry.getNameForObject(block), error);
    }
}
