package com.snellefiets.daywaterflows.flow;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.chunk.Chunk;

import com.snellefiets.daywaterflows.DayWaterFlows;

/** Remembers for every chunk what the mod knows about it, and puts it into the chunk's file when saving. */
final class ChunkStorage {

    /** Stands next to Minecraft's "Level". Without the mod Minecraft simply ignores the entry. */
    private static final String ENTRY = DayWaterFlows.MOD_ID;

    /**
     * Hangs on the object, not on the position. If Minecraft forgets the chunk, the data goes with it. For that
     * {@link ChunkData} must not hold on to an unloaded chunk.
     */
    private final Map<Chunk, ChunkData> entries = new WeakHashMap<>();

    /**
     * If the data is unreadable, the mod has been here anyway. The chunk then counts as sealed. A second sealing would
     * remove everything that has been flowing here in the meantime.
     */
    void read(Chunk chunk, NBTTagCompound file) {
        if (!file.hasKey(ENTRY)) {
            return;
        }
        try {
            ChunkDataReader reader = new ChunkDataReader(file.getCompoundTag(ENTRY));
            entries.put(chunk, reader.data);
            report(chunk, reader);
            if (reader.hasUnknownLiquid()) {
                // Minecraft only writes what has changed
                chunk.setChunkModified();
            }
        } catch (RuntimeException e) {
            warn(chunk, "its water data is not readable (" + e.getMessage() + "), it counts as sealed");
            ChunkData data = new ChunkData();
            data.markReady();
            entries.put(chunk, data);
        }
    }

    private static void report(Chunk chunk, ChunkDataReader reader) {
        if (reader.isNewer()) {
            warn(chunk, "its water data is from a later version of the mod, only what is known is kept");
        }
        if (reader.invalidEntries() > 0) {
            warn(
                chunk,
                "skipped " + reader.invalidEntries()
                    + " invalid entries of its water data, with "
                    + reader.lostSteps()
                    + " eighths of a block of waiting liquid");
        }
    }

    private static void warn(Chunk chunk, String text) {
        DayWaterFlows.LOG.warn("Chunk {}, {}: {}", chunk.xPosition, chunk.zPosition, text);
    }

    /** What goes into the file is a copy. It is written later in another thread. */
    void write(Chunk chunk, NBTTagCompound file) {
        ChunkData data = entries.get(chunk);
        if (data != null) {
            file.setTag(ENTRY, ChunkDataFile.write(data));
        }
    }

    ChunkData of(Chunk chunk) {
        return entries.computeIfAbsent(chunk, added -> new ChunkData());
    }
}
