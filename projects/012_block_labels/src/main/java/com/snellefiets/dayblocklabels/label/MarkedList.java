package com.snellefiets.dayblocklabels.label;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.WorldSavedData;
import net.minecraftforge.common.util.Constants;

import com.snellefiets.dayblocklabels.api.Marked;

/** The marked blocks of one dimension, as they were last seen. The names of the NBT entries are stored in the save. */
public final class MarkedList extends WorldSavedData {

    private static final String BLOCKS = "Blocks";
    private static final String PLACES = "Places";
    private static final String NAME = "Name";
    private static final String LABELS = "Labels";
    private static final String TAGS = "Tags";
    private static final int COORDINATES = 3;

    /** Blocks to read again as soon as their surroundings are loaded. Not saved. */
    final Set<ChunkPosition> waiting = new LinkedHashSet<>();

    /** A double chest is here twice, with each of its places. */
    private final Map<ChunkPosition, Marked> byPlace = new LinkedHashMap<>();
    private final Map<Long, Set<ChunkPosition>> byChunk = new HashMap<>();
    private long version;
    /** {@code null} after a change. */
    private List<Marked> all;

    /** Minecraft needs it to be public. */
    public MarkedList(String name) {
        super(name);
    }

    /** Rises with every change. */
    public long version() {
        return version;
    }

    /** Every block once, cannot be changed. */
    public List<Marked> all() {
        if (all == null) all = Collections.unmodifiableList(new ArrayList<>(new LinkedHashSet<>(byPlace.values())));
        return all;
    }

    /** @return {@code null} if the block there is not marked */
    Marked at(ChunkPosition place) {
        return byPlace.get(place);
    }

    Set<ChunkPosition> placesIn(int chunkX, int chunkZ) {
        return byChunk.getOrDefault(ChunkCoordIntPair.chunkXZ2Int(chunkX, chunkZ), Collections.emptySet());
    }

    /**
     * Reads every waiting block that can be read by now.
     *
     * @param isReadable can the block be looked at without loading anything?
     * @param read       what is there now, {@code null} if nothing is marked
     */
    void catchUp(Predicate<ChunkPosition> isReadable, Function<ChunkPosition, Marked> read) {
        if (waiting.isEmpty()) return;
        Deque<ChunkPosition> queue = new ArrayDeque<>(waiting);
        // Every block only once, so that this ends whatever chests are put together
        Set<ChunkPosition> done = new HashSet<>();
        while (!queue.isEmpty()) {
            ChunkPosition block = queue.poll();
            if (!isReadable.test(block) || !done.add(block)) continue;
            waiting.remove(block);
            Marked now = read.apply(block);
            Set<ChunkPosition> pushedOut = knownWith(block, now);
            replace(block, now);
            // Such as the other half of what was a double chest: it may have to be on the list by itself now
            for (ChunkPosition other : pushedOut) {
                if (!done.contains(other) && waiting.add(other)) queue.add(other);
            }
        }
    }

    /** Every place of the entries that the new answer for this block replaces. */
    private Set<ChunkPosition> knownWith(ChunkPosition block, Marked now) {
        Set<ChunkPosition> touched = new LinkedHashSet<>();
        touched.add(block);
        if (now != null) touched.addAll(now.places());
        Set<ChunkPosition> known = new LinkedHashSet<>();
        for (ChunkPosition place : touched) {
            Marked before = at(place);
            if (before != null) known.addAll(before.places());
        }
        return known;
    }

    private void replace(ChunkPosition block, Marked now) {
        if (now == null) {
            remove(block);
        } else {
            put(now);
        }
    }

    /** Replaces whatever was known of its places. */
    void put(Marked marked) {
        boolean known = true;
        for (ChunkPosition place : marked.places()) known &= marked.equals(byPlace.get(place));
        if (known) return;
        for (ChunkPosition place : marked.places()) forget(place);
        add(marked);
        changed();
    }

    /** Also forgets the other half of a double chest. */
    void remove(ChunkPosition place) {
        if (forget(place)) changed();
    }

    private void add(Marked marked) {
        for (ChunkPosition place : marked.places()) {
            byPlace.put(place, marked);
            byChunk.computeIfAbsent(chunkOf(place), chunk -> new LinkedHashSet<>())
                .add(place);
        }
    }

    private boolean forget(ChunkPosition place) {
        Marked marked = byPlace.get(place);
        if (marked == null) return false;
        for (ChunkPosition each : marked.places()) {
            byPlace.remove(each);
            Set<ChunkPosition> inChunk = byChunk.get(chunkOf(each));
            inChunk.remove(each);
            if (inChunk.isEmpty()) byChunk.remove(chunkOf(each));
        }
        return true;
    }

    private static long chunkOf(ChunkPosition place) {
        return ChunkCoordIntPair.chunkXZ2Int(place.chunkPosX >> 4, place.chunkPosZ >> 4);
    }

    private void changed() {
        version++;
        all = null;
        markDirty();
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        NBTTagList blocks = new NBTTagList();
        for (Marked marked : all()) blocks.appendTag(write(marked));
        nbt.setTag(BLOCKS, blocks);
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        byPlace.clear();
        byChunk.clear();
        all = null;
        NBTTagList blocks = nbt.getTagList(BLOCKS, Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < blocks.tagCount(); i++) add(read(blocks.getCompoundTagAt(i)));
    }

    private static NBTTagCompound write(Marked marked) {
        NBTTagCompound nbt = new NBTTagCompound();
        int[] places = new int[marked.places()
            .size() * COORDINATES];
        int next = 0;
        for (ChunkPosition place : marked.places()) {
            places[next++] = place.chunkPosX;
            places[next++] = place.chunkPosY;
            places[next++] = place.chunkPosZ;
        }
        nbt.setIntArray(PLACES, places);
        nbt.setString(NAME, marked.name());
        TextListStorage.write(nbt, LABELS, marked.labels());
        TextListStorage.write(nbt, TAGS, marked.tags());
        return nbt;
    }

    private static Marked read(NBTTagCompound nbt) {
        int[] numbers = nbt.getIntArray(PLACES);
        List<ChunkPosition> places = new ArrayList<>(2);
        for (int i = 0; i + COORDINATES <= numbers.length; i += COORDINATES) {
            places.add(new ChunkPosition(numbers[i], numbers[i + 1], numbers[i + 2]));
        }
        return new Marked(
            places,
            nbt.getString(NAME),
            TextListStorage.read(nbt, LABELS),
            TextListStorage.read(nbt, TAGS));
    }
}
