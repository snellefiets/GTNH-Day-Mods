package com.snellefiets.daycreatures.seat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.snellefiets.daycreatures.tree.Survey;

/** The seats of one world, known to all birds together. */
public final class SeatAtlas implements Survey.Task {

    private static final int COLUMNS_PER_TICK = 16;
    private static final int COLUMNS_PER_CHUNK = 256;
    /** After this many ticks a chunk is looked at again. */
    private static final int FRESH = 2 * 60 * 20;
    /** So many of each kind are remembered per chunk, however large the factory is. */
    private static final int MOST_PER_KIND = 12;
    /** Higher than this is as good as this. */
    private static final int HIGH = 8;
    /** How much chance counts against height, so a long fence is known along its whole length. */
    private static final double SPREAD = 6;

    private final SeatLook look;
    private final Survey survey;
    private final Map<Long, List<Seat>> seats = new HashMap<>();
    /** From the chunk that is being looked at. */
    private final List<Seat> found = new ArrayList<>();

    public SeatAtlas(SeatLook look) {
        this.look = look;
        survey = new Survey(look, this, COLUMNS_PER_CHUNK, FRESH);
    }

    /** Call once per tick. */
    public void tick(long time) {
        survey.tick(time, COLUMNS_PER_TICK);
    }

    /** Is everything loaded around this point looked at? If not, that starts now, ask again later. */
    public boolean ready(double x, double z, int radius) {
        return survey.ready(x, z, radius);
    }

    @Override
    public void begin(long chunk) {
        found.clear();
    }

    @Override
    public void look(int chunkX, int chunkZ, int column) {
        Seat seat = SeatReader.edge(look, (chunkX << 4) + column % 16, (chunkZ << 4) + column / 16);
        if (seat != null) found.add(seat);
    }

    @Override
    public void end(long chunk) {
        List<Seat> best = new ArrayList<>(best(Seat.Kind.BUILT));
        best.addAll(best(Seat.Kind.NATURAL));
        seats.put(chunk, best);
        found.clear();
    }

    private List<Seat> best(Seat.Kind kind) {
        List<Seat> best = new ArrayList<>();
        for (Seat seat : found) if (seat.kind == kind) best.add(seat);
        Collections.sort(best, Comparator.comparingDouble(seat -> -value(seat)));
        return best.subList(0, Math.min(MOST_PER_KIND, best.size()));
    }

    /** The same column always gets the same chance, so birds find their seats again. */
    private static double value(Seat seat) {
        int mixed = (seat.columnX() * 73428767 ^ seat.columnZ() * 912931) * 1274126177;
        return Math.min(HIGH, seat.drop) + (mixed >>> 8 & 0xFFFF) / 65536.0 * SPREAD;
    }

    @Override
    public void forget(long chunk) {
        seats.remove(chunk);
    }

    /** All known seats around this point, in no order. */
    public List<Seat> near(double x, double z, double radius) {
        List<Seat> near = new ArrayList<>();
        for (int cx = (int) Math.floor(x - radius) >> 4; cx <= (int) Math.floor(x + radius) >> 4; cx++) {
            for (int cz = (int) Math.floor(z - radius) >> 4; cz <= (int) Math.floor(z + radius) >> 4; cz++) {
                near.addAll(seats.getOrDefault(Survey.key(cx, cz), Collections.emptyList()));
            }
        }
        near.removeIf(seat -> seat.distance(x, z) > radius);
        return near;
    }
}
