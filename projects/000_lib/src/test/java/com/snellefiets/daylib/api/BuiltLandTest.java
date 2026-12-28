package com.snellefiets.daylib.api;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;

import org.junit.jupiter.api.Test;

class BuiltLandTest {

    private final Map<ChunkCoordIntPair, Chunk> loaded = new HashMap<>();
    private final IChunkProvider chunks = (IChunkProvider) Proxy.newProxyInstance(
        getClass().getClassLoader(),
        new Class<?>[] { IChunkProvider.class },
        (proxy, method, arguments) -> {
            Chunk chunk = loaded.get(new ChunkCoordIntPair((int) arguments[0], (int) arguments[1]));
            if (method.getReturnType() == boolean.class) return chunk != null;
            if (chunk == null) throw new AssertionError("asks for a chunk that is not loaded");
            return chunk;
        });

    @SuppressWarnings("unchecked")
    private void put(TileEntity tile, int x, int z) {
        tile.xCoord = x;
        tile.zCoord = z;
        ChunkCoordIntPair at = new ChunkCoordIntPair(x >> 4, z >> 4);
        loaded.computeIfAbsent(at, key -> new Chunk((World) null, at.chunkXPos, at.chunkZPos)).chunkTileEntityMap
            .put(new ChunkPosition(x & 15, 64, z & 15), tile);
    }

    private boolean isBuilt(BlockArea area) {
        return BuiltLand.isBuiltWithin(chunks, area, tile -> false);
    }

    @Test
    void aChestCountsUpToTheEdge() {
        put(new TileEntityChest(), -20, 33);
        assertTrue(isBuilt(new BlockArea(-20, 33, 5, 40)));
        assertTrue(isBuilt(new BlockArea(-40, 10, -20, 33)));
        assertFalse(isBuilt(new BlockArea(-19, 33, 5, 40)));
        assertFalse(isBuilt(new BlockArea(-40, 34, 5, 40)));
    }

    @Test
    void onlyWhatHoldsSomethingCounts() {
        put(new TileEntitySign(), 3, 3);
        assertFalse(isBuilt(BlockArea.around(0, 0, 10)));
    }

    @Test
    void ownChestsDoNotCount() {
        TileEntity own = new TileEntityChest();
        put(own, 3, 3);
        assertFalse(BuiltLand.isBuiltWithin(chunks, BlockArea.around(0, 0, 10), tile -> tile == own));
        put(new TileEntityChest(), 4, 4);
        assertTrue(BuiltLand.isBuiltWithin(chunks, BlockArea.around(0, 0, 10), tile -> tile == own));
    }

    @Test
    void neverAsksForLandThatIsNotLoaded() {
        assertFalse(isBuilt(BlockArea.around(1000, -1000, 60)));
    }
}
