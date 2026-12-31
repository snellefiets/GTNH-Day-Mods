package com.snellefiets.daycreatures.seat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import com.snellefiets.daycreatures.tree.BlockKinds;
import com.snellefiets.daycreatures.tree.WorldLook;

/** The blocks of the real world, as seats. Server thread only. */
public final class WorldSeats implements SeatLook {

    /** So close to the edge of a narrow block it does not stand. */
    private static final double INSET = 0.1;

    private final Level world;
    private final WorldLook look;

    public WorldSeats(Level world, WorldLook look) {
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

    private BlockState block(int x, int y, int z) {
        return WorldLook.blockAt(world, new BlockPos(x, y, z));
    }

    @Override
    public double[] surface(int x, int y, int z) {
        BlockPos at = new BlockPos(x, y, z);
        BlockState block = block(x, y, z);
        AABB highest = null;
        for (AABB box : block.getCollisionShape(world, at)
            .toAabbs()) {
            if (highest == null || box.maxY > highest.maxY) {
                highest = box;
            }
        }
        if (highest == null) return null;
        double height = highest.maxY;
        if (height > 1) {
            // A fence stops everybody one and a half blocks high, but one sees only a single one
            height = Math.min(
                1,
                block.getShape(world, at)
                    .max(Direction.Axis.Y));
        }
        double snow = snow(x, y + 1, z);
        return new double[] { middle(x, highest.minX, highest.maxX), y + (snow > 0 ? 1 + snow : height),
            middle(z, highest.minZ, highest.maxZ) };
    }

    private double snow(int x, int y, int z) {
        BlockState above = block(x, y, z);
        if (!BlockKinds.isSnowLayer(above)) return 0;
        return above.getShape(world, new BlockPos(x, y, z))
            .max(Direction.Axis.Y);
    }

    /** As close to the middle of the cell as the block allows. From and to are parts of it. */
    private static double middle(int cell, double from, double to) {
        double inset = Math.min(INSET, (to - from) / 2);
        return cell + Math.max(from + inset, Math.min(to - inset, 0.5));
    }

    @Override
    public boolean hurts(int x, int y, int z) {
        return BlockKinds.hurts(block(x, y, z));
    }

    @Override
    public boolean isBuilt(int x, int y, int z) {
        return look.kind(x, y, z) == Kind.SOLID && !BlockKinds.isNaturalGround(block(x, y, z));
    }

    @Override
    public boolean isClear(int x, int y, int z) {
        BlockState block = block(x, y, z);
        return block.isAir() || BlockKinds.isSnowLayer(block);
    }
}
