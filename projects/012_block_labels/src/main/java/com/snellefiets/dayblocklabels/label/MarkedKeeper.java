package com.snellefiets.dayblocklabels.label;

import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.world.ChunkEvent;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Keeps the list of marked blocks in step with the labels in the world. Only on the server, and only when something
 * happens: nothing ticks and no chunk is ever loaded for it.
 */
public final class MarkedKeeper {

    private static final String DATA = "dayblocklabels_marked";
    /** A double chest reaches one block further, and the labels on its other half one more. */
    private static final int REACH = 2;

    /** @return the list of this dimension, as up to date as the loaded parts allow */
    public static MarkedList upToDate(World world) {
        MarkedList list = listOf(world);
        settle(world, list);
        return list;
    }

    /** Something about the labels on this block changed. */
    static void changed(World world, ChunkPosition block) {
        if (!hasList(world)) return;
        MarkedList list = listOf(world);
        list.waiting.add(block);
        settle(world, list);
    }

    /** A label on this block was loaded. While its chunk is loading, nothing around it may be looked at yet. */
    static void loaded(World world, ChunkPosition block) {
        if (hasList(world)) listOf(world).waiting.add(block);
    }

    private static boolean hasList(World world) {
        return world != null && !world.isRemote && world.perWorldStorage != null;
    }

    private static MarkedList listOf(World world) {
        MarkedList list = (MarkedList) world.perWorldStorage.loadData(MarkedList.class, DATA);
        if (list == null) {
            list = new MarkedList(DATA);
            world.perWorldStorage.setData(DATA, list);
        }
        return list;
    }

    private static void settle(World world, MarkedList list) {
        list.catchUp(
            block -> isSurroundingLoaded(world, block),
            block -> InscriptionFinder.marked(world, block.chunkPosX, block.chunkPosY, block.chunkPosZ));
    }

    static boolean isSurroundingLoaded(World world, ChunkPosition block) {
        return world.checkChunksExist(
            block.chunkPosX - REACH,
            block.chunkPosY,
            block.chunkPosZ - REACH,
            block.chunkPosX + REACH,
            block.chunkPosY,
            block.chunkPosZ + REACH);
    }

    /** Old worlds fill the list here, and entries whose label is gone leave it. */
    @SubscribeEvent
    public void onChunkLoad(ChunkEvent.Load event) {
        if (!hasList(event.world)) return;
        MarkedList list = listOf(event.world);
        Chunk chunk = event.getChunk();
        list.waiting.addAll(list.placesIn(chunk.xPosition, chunk.zPosition));
        settle(event.world, list);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onBreak(BlockEvent.BreakEvent event) {
        chestAppearsOrGoes(event.world, event.x, event.y, event.z);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onPlace(BlockEvent.PlaceEvent event) {
        chestAppearsOrGoes(event.world, event.x, event.y, event.z);
    }

    /**
     * A chest next to a marked one changes how many places that one has. It is read with the next question, when the
     * block is really there or gone.
     */
    private static void chestAppearsOrGoes(World world, int x, int y, int z) {
        if (!hasList(world) || !(world.getTileEntity(x, y, z) instanceof TileEntityChest)) return;
        MarkedList list = listOf(world);
        ChunkPosition chest = new ChunkPosition(x, y, z);
        ChunkPosition[] beside = { new ChunkPosition(x - 1, y, z), new ChunkPosition(x + 1, y, z),
            new ChunkPosition(x, y, z - 1), new ChunkPosition(x, y, z + 1) };
        for (ChunkPosition other : beside) {
            if (list.at(other) == null && list.at(chest) == null) continue;
            list.waiting.add(chest);
            list.waiting.add(other);
        }
    }
}
