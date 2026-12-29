package com.snellefiets.daycraftingstation.station;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.profiler.Profiler;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.storage.ISaveHandler;

/** A world made of a few blocks. The constructor of Minecraft does not run, it would need a whole game. */
final class TestWorld extends World {

    private Map<String, Block> blocks;
    private Map<String, TileEntity> tileEntities;

    private TestWorld(ISaveHandler handler, String name, WorldProvider provider, WorldSettings settings,
        Profiler profiler) {
        super(handler, name, provider, settings, profiler);
    }

    static TestWorld create(boolean client) {
        TestWorld world = Without.constructor(TestWorld.class);
        world.blocks = new HashMap<>();
        world.tileEntities = new HashMap<>();
        world.isRemote = client;
        return world;
    }

    private static String key(int x, int y, int z) {
        return x + "," + y + "," + z;
    }

    <T extends TileEntity> T place(int x, int y, int z, Block block, T tileEntity) {
        blocks.put(key(x, y, z), block);
        tileEntities.put(key(x, y, z), tileEntity);
        tileEntity.setWorldObj(this);
        tileEntity.xCoord = x;
        tileEntity.yCoord = y;
        tileEntity.zCoord = z;
        return tileEntity;
    }

    void remove(int x, int y, int z) {
        blocks.remove(key(x, y, z));
        tileEntities.remove(key(x, y, z))
            .invalidate();
    }

    @Override
    public boolean blockExists(int x, int y, int z) {
        return true;
    }

    @Override
    public Block getBlock(int x, int y, int z) {
        return blocks.getOrDefault(key(x, y, z), Blocks.air);
    }

    @Override
    public int getBlockMetadata(int x, int y, int z) {
        return 0;
    }

    @Override
    public TileEntity getTileEntity(int x, int y, int z) {
        return tileEntities.get(key(x, y, z));
    }

    @Override
    public void markTileEntityChunkModified(int x, int y, int z, TileEntity tileEntity) {}

    @Override
    public void func_147453_f(int x, int y, int z, Block block) {}

    @Override
    protected IChunkProvider createChunkProvider() {
        return null;
    }

    @Override
    protected int func_152379_p() {
        return 0;
    }

    @Override
    public Entity getEntityByID(int id) {
        return null;
    }
}
