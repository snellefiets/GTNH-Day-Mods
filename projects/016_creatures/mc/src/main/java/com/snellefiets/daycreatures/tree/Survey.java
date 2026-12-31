package com.snellefiets.daycreatures.tree;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/** Looks at the chunks around the animals again and again, a few columns per tick, and only where somebody asked. */
public final class Survey {

    /** What is done with every chunk. */
    public interface Task {

        /** Before the first column. */
        void begin(long chunk);

        /** @param column from 0 on, the task knows where in the chunk that is */
        void look(int chunkX, int chunkZ, int column);

        void end(long chunk);

        /** Nobody has asked for this chunk in a long time. */
        void forget(long chunk);
    }

    private static final int WAITING = -1;

    private final BlockLook look;
    private final Task task;
    private final int columnsPerChunk;
    /** After this many ticks a chunk is looked at again. */
    private final int freshTicks;
    /** When a chunk was finished, or {@link #WAITING}. */
    private final Map<Long, Long> seen = new HashMap<>();
    private final Deque<int[]> queue = new ArrayDeque<>();
    private int column;
    private long now;

    public Survey(BlockLook look, Task task, int columnsPerChunk, int freshTicks) {
        this.look = look;
        this.task = task;
        this.columnsPerChunk = columnsPerChunk;
        this.freshTicks = freshTicks;
    }

    public static long key(int chunkX, int chunkZ) {
        return (long) chunkX << 32 | chunkZ & 0xFFFFFFFFL;
    }

    /** Call once per tick. */
    public void tick(long time, int columns) {
        now = time;
        for (int i = 0; i < columns && !queue.isEmpty(); i++) {
            int[] chunk = queue.peek();
            if (look.loaded(chunk[0] << 4, chunk[1] << 4)) {
                next(chunk);
            } else {
                putOff(chunk);
            }
        }
        if (time % freshTicks == 0) forgetOld();
    }

    private void next(int[] chunk) {
        long key = key(chunk[0], chunk[1]);
        if (column == 0) task.begin(key);
        task.look(chunk[0], chunk[1], column);
        if (++column < columnsPerChunk) return;
        task.end(key);
        column = 0;
        queue.remove();
        seen.put(key, now);
    }

    /** The players have moved on. What is known stays, and next time somebody looks again. */
    private void putOff(int[] chunk) {
        column = 0;
        queue.remove();
        long old = now - freshTicks - 1;
        seen.put(key(chunk[0], chunk[1]), old == WAITING ? old - 1 : old);
    }

    private void forgetOld() {
        for (Iterator<Map.Entry<Long, Long>> it = seen.entrySet()
            .iterator(); it.hasNext();) {
            Map.Entry<Long, Long> chunk = it.next();
            if (chunk.getValue() == WAITING || now - chunk.getValue() < 2 * freshTicks) continue;
            task.forget(chunk.getKey());
            it.remove();
        }
    }

    /** Is everything loaded around this point looked at? If not, that starts now, ask again later. */
    public boolean ready(double x, double z, int radius) {
        boolean ready = true;
        for (int cx = (int) Math.floor(x - radius) >> 4; cx <= (int) Math.floor(x + radius) >> 4; cx++) {
            for (int cz = (int) Math.floor(z - radius) >> 4; cz <= (int) Math.floor(z + radius) >> 4; cz++) {
                ready &= isFresh(cx, cz);
            }
        }
        return ready;
    }

    private boolean isFresh(int chunkX, int chunkZ) {
        Long time = seen.get(key(chunkX, chunkZ));
        if (time != null && time == WAITING) return false;
        boolean old = time == null || now - time > freshTicks;
        if (!old || !look.loaded(chunkX << 4, chunkZ << 4)) return true;
        seen.put(key(chunkX, chunkZ), (long) WAITING);
        queue.add(new int[] { chunkX, chunkZ });
        return false;
    }
}
