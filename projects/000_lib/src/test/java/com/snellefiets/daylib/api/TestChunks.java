package com.snellefiets.daylib.api;

import java.io.File;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.server.management.PlayerManager;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderSurface;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.chunk.storage.AnvilChunkLoader;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraftforge.common.ForgeChunkManager;

import com.google.common.collect.ImmutableSetMultimap;

import sun.misc.Unsafe;

/**
 * A server world that only knows which chunks there are. No constructor of Minecraft runs, it would need a whole game.
 */
final class TestChunks {

    final List<ChunkCoordIntPair> loadedNow = new ArrayList<>();
    final List<ChunkCoordIntPair> unloaded = new ArrayList<>();
    boolean seenByAPlayer;
    boolean heldByATicket;
    ChunkCoordinates spawn = new ChunkCoordinates(10_000, 64, 10_000);
    WorldServer world;

    private final Set<ChunkCoordIntPair> loaded = new HashSet<>();
    private final Set<ChunkCoordIntPair> saved = new HashSet<>();

    static TestChunks of(ChunkCoordIntPair loaded, ChunkCoordIntPair saved) {
        TestChunks chunks = new TestChunks();
        chunks.loaded.add(loaded);
        chunks.saved.add(loaded);
        chunks.saved.add(saved);
        Provider provider = allocate(Provider.class);
        provider.chunks = chunks;
        Files files = new Files();
        files.chunks = chunks;
        provider.currentChunkLoader = files;
        ServerWorld world = allocate(ServerWorld.class);
        world.chunks = chunks;
        world.players = allocate(Players.class);
        world.players.chunks = chunks;
        world.theChunkProviderServer = provider;
        set(World.class, "provider", world, new WorldProviderSurface());
        chunks.world = world;
        return chunks;
    }

    private static <T> T allocate(Class<T> type) {
        try {
            Field field = Unsafe.class.getDeclaredField("theUnsafe");
            field.setAccessible(true);
            return type.cast(((Unsafe) field.get(null)).allocateInstance(type));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** For fields that only a constructor may set. */
    private static void set(Class<?> owner, String name, Object target, Object value) {
        try {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static final class ServerWorld extends WorldServer {

        TestChunks chunks;
        Players players;

        private ServerWorld() {
            super(null, null, null, 0, null, null);
        }

        @Override
        public IChunkProvider getChunkProvider() {
            return theChunkProviderServer;
        }

        @Override
        public ChunkCoordinates getSpawnPoint() {
            return chunks.spawn;
        }

        @Override
        public PlayerManager getPlayerManager() {
            return players;
        }

        @Override
        public ImmutableSetMultimap<ChunkCoordIntPair, ForgeChunkManager.Ticket> getPersistentChunks() {
            ImmutableSetMultimap.Builder<ChunkCoordIntPair, ForgeChunkManager.Ticket> held = ImmutableSetMultimap
                .builder();
            if (chunks.heldByATicket) {
                ForgeChunkManager.Ticket ticket = allocate(ForgeChunkManager.Ticket.class);
                for (ChunkCoordIntPair chunk : chunks.loaded) held.put(chunk, ticket);
            }
            return held.build();
        }
    }

    private static final class Players extends PlayerManager {

        TestChunks chunks;

        private Players() {
            super(null);
        }

        @Override
        public boolean func_152621_a(int x, int z) {
            return chunks.seenByAPlayer;
        }
    }

    private static final class Provider extends ChunkProviderServer {

        TestChunks chunks;

        private Provider() {
            super(null, null, null);
        }

        @Override
        public boolean chunkExists(int x, int z) {
            return chunks.loaded.contains(new ChunkCoordIntPair(x, z));
        }

        @Override
        public Chunk loadChunk(int x, int z) {
            ChunkCoordIntPair chunk = new ChunkCoordIntPair(x, z);
            chunks.loaded.add(chunk);
            chunks.loadedNow.add(chunk);
            return null;
        }

        @Override
        public void unloadChunksIfNotNearSpawn(int x, int z) {
            chunks.unloaded.add(new ChunkCoordIntPair(x, z));
        }
    }

    private static final class Files extends AnvilChunkLoader {

        TestChunks chunks;

        private Files() {
            super(new File("no-world"));
        }

        @Override
        public boolean chunkExists(World world, int x, int z) {
            return chunks.saved.contains(new ChunkCoordIntPair(x, z));
        }
    }
}
