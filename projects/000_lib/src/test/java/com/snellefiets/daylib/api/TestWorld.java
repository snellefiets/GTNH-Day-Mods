package com.snellefiets.daylib.api;

import java.lang.reflect.Field;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.profiler.Profiler;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.storage.ISaveHandler;

import sun.misc.Unsafe;

/** A world made of a single block. The constructor of Minecraft does not run, it would need a whole game. */
final class TestWorld extends World {

    Block block;
    boolean loaded;

    private TestWorld(ISaveHandler handler, String name, WorldProvider provider, WorldSettings settings,
        Profiler profiler) {
        super(handler, name, provider, settings, profiler);
    }

    static TestWorld of(Block block) {
        try {
            Field field = Unsafe.class.getDeclaredField("theUnsafe");
            field.setAccessible(true);
            TestWorld world = (TestWorld) ((Unsafe) field.get(null)).allocateInstance(TestWorld.class);
            world.block = block;
            world.loaded = true;
            return world;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public boolean blockExists(int x, int y, int z) {
        return loaded;
    }

    @Override
    public Block getBlock(int x, int y, int z) {
        if (!loaded) {
            throw new AssertionError("asks for a block that is not loaded");
        }
        return block;
    }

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
