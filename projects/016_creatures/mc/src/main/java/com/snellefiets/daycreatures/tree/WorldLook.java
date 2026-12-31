package com.snellefiets.daycreatures.tree;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * The real world. Never loads or generates a chunk. Server thread only.
 * It ends where creatures no longer move, even if it is loaded further on. Whoever went there would stand still in the
 * middle of a step, or hang in the air.
 */
public final class WorldLook implements SiteLook, WaterLook {

    /** Whoever sinks in deeper has mud over their head, small animals are not taller. Part of a block. */
    private static final double FIRM = 0.8;

    private final Level world;
    private final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
    // One animal reads many blocks of the same chunk in one tick
    private long lastChunk = ChunkPos.INVALID_CHUNK_POS;
    private long lastTick;
    private boolean lastAwake;

    public WorldLook(Level world) {
        this.world = world;
    }

    private LevelChunk chunk(int x, int z) {
        if (!isAwake(x >> 4, z >> 4)) return null;
        return world.getChunkSource()
            .getChunkNow(x >> 4, z >> 4);
    }

    /** Do creatures move in this chunk? */
    private boolean isAwake(int chunkX, int chunkZ) {
        long chunk = ChunkPos.pack(chunkX, chunkZ);
        long now = world.getGameTime();
        if (chunk == lastChunk && now == lastTick) return lastAwake;
        lastChunk = chunk;
        lastTick = now;
        lastAwake = !(world instanceof ServerLevel server)
            || server.isPositionEntityTicking(new BlockPos(chunkX << 4, 0, chunkZ << 4));
        return lastAwake;
    }

    /** What is there, nothing if it is not loaded. */
    public static BlockState blockAt(Level world, BlockPos at) {
        LevelChunk chunk = world.getChunkSource()
            .getChunkNow(at.getX() >> 4, at.getZ() >> 4);
        return chunk == null ? Blocks.VOID_AIR.defaultBlockState() : chunk.getBlockState(at);
    }

    /** {@code null} if it is not loaded or outside the world. */
    private BlockState block(int x, int y, int z) {
        if (y < world.getMinY() || y > world.getMaxY()) return null;
        LevelChunk chunk = chunk(x, z);
        return chunk == null ? null : chunk.getBlockState(at.set(x, y, z));
    }

    @Override
    public Kind kind(int x, int y, int z) {
        if (y > world.getMaxY()) return Kind.FREE;
        BlockState block = block(x, y, z);
        if (block == null) return Kind.UNKNOWN;
        if (block.isAir()) return Kind.FREE;
        if (BlockKinds.isLeaves(block)) return Kind.LEAVES;
        if (BlockKinds.isWood(block)) return Kind.WOOD;
        if (BlockKinds.swallows(block)) return Kind.SOFT;
        if (BlockKinds.isInNobodysWay(block)) return BlockKinds.isLiquid(block) ? Kind.LIQUID : Kind.FREE;
        if (!BlockKinds.isSoil(block)) return Kind.SOLID;
        return isFirm(block) ? Kind.SOIL : Kind.SOFT;
    }

    private boolean isFirm(BlockState block) {
        return block.getCollisionShape(world, at)
            .max(Direction.Axis.Y) >= FIRM;
    }

    @Override
    public double water(int x, int y, int z) {
        BlockState block = block(x, y, z);
        // Water also stands in fences and stairs, but there is no room to swim
        boolean isWater = block != null && BlockKinds.isWater(block)
            && block.getCollisionShape(world, at)
                .isEmpty();
        return isWater ? block.getFluidState()
            .getOwnHeight() : 0;
    }

    @Override
    public boolean isAfloat(int x, int y, int z) {
        BlockState block = block(x, y, z);
        return block != null && block.is(Blocks.LILY_PAD);
    }

    @Override
    public int top(int x, int z) {
        LevelChunk chunk = chunk(x, z);
        if (chunk == null) return NOWHERE;
        return Math.max(NOWHERE, chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, x & 15, z & 15));
    }

    @Override
    public boolean loaded(int x, int z) {
        return chunk(x, z) != null;
    }

    @Override
    public boolean isSeedling(int x, int y, int z) {
        BlockState block = block(x, y, z);
        return block != null && BlockKinds.isSeedling(block);
    }

    @Override
    public boolean isBuilt(int x, int y, int z) {
        BlockState block = block(x, y, z);
        return block != null && BlockKinds.isBuilt(block);
    }

    @Override
    public boolean isGrass(int x, int y, int z) {
        BlockState block = block(x, y, z);
        return block != null && BlockKinds.isGrass(block);
    }
}
