package com.snellefiets.daywaterflows.flow;

import java.util.Arrays;
import java.util.Random;

/** A world of numbers: a box with walls all around. Rounds run as in the game. Some of the walls can have gaps. */
public final class TestWorld implements IRuleWorld {

    static final int TICKS_PER_ROUND = 5;
    private static final int ALL_SIDES = 0b111111;

    public final int width;
    public final int height;
    public final int depth;
    final Random random;
    private final int[] steps;
    /** One bit for every side that is open. */
    private final int[] gaps;
    /** {@code null} if nothing seeps here. */
    private SeepRules seepage;
    private final boolean[] active;
    /** Columns that are a wall to the outside: not loaded or not released yet. */
    private final boolean[] locked;
    private int[] waiting = new int[64];
    private int waitingCount;

    public TestWorld(int width, int height, int depth) {
        this(width, height, depth, 42);
    }

    public TestWorld(int width, int height, int depth, long seed) {
        this.width = width;
        this.height = height;
        this.depth = depth;
        random = new Random(seed);
        steps = new int[width * height * depth];
        gaps = new int[steps.length];
        active = new boolean[steps.length];
        locked = new boolean[width * depth];
    }

    private int spot(int x, int y, int z) {
        return (y * depth + z) * width + x;
    }

    @Override
    public int level(int x, int y, int z) {
        return isInside(x, y, z) && !locked[z * width + x] ? steps[spot(x, y, z)] : WALL;
    }

    /** Like {@link #level}, but also where it is locked. */
    public int actual(int x, int y, int z) {
        return isInside(x, y, z) ? steps[spot(x, y, z)] : WALL;
    }

    private boolean isInside(int x, int y, int z) {
        return x >= 0 && y >= 0 && z >= 0 && x < width && y < height && z < depth;
    }

    public void set(int x, int y, int z, int level) {
        steps[spot(x, y, z)] = level;
        gaps[spot(x, y, z)] = 0;
    }

    /** From now on something also seeps in every round. */
    public void seepWith(SeepRules rules) {
        seepage = rules;
    }

    /** A wall that is open on all sides. */
    public void setLeaky(int x, int y, int z) {
        set(x, y, z, WALL);
        gaps[spot(x, y, z)] = ALL_SIDES;
    }

    /** From now on this side is tight again. */
    void cover(int x, int y, int z, int side) {
        gaps[spot(x, y, z)] &= ~(1 << side);
    }

    @Override
    public boolean isOpen(int x, int y, int z, int side) {
        return level(x, y, z) == WALL && hasGap(x, y, z, side) && !locked[z * width + x];
    }

    /** Like {@link #isOpen}, but also where it is locked. */
    public boolean hasGap(int x, int y, int z, int side) {
        return isInside(x, y, z) && (gaps[spot(x, y, z)] & 1 << side) != 0;
    }

    /** The to values are not included anymore. */
    public void lock(int fromX, int toX, int fromZ, int toZ, boolean closed) {
        for (int z = fromZ; z < toZ; z++) {
            Arrays.fill(locked, z * width + fromX, z * width + toX, closed);
        }
    }

    public void fill(int fromY, int toY, int level) {
        for (int y = fromY; y < toY; y++) {
            Arrays.fill(steps, spot(0, y, 0), spot(0, y, 0) + width * depth, level);
        }
    }

    @Override
    public int move(int x, int y, int z, int toX, int toY, int toZ, int amount) {
        int here = level(x, y, z);
        int there = level(toX, toY, toZ);
        int moved = Steps.moving(here, there, amount);
        if (moved == 0) {
            return 0;
        }
        set(x, y, z, here - moved);
        set(toX, toY, toZ, there + moved);
        return moved;
    }

    /** The sum rises by exactly as much as fitted in. */
    @Override
    public int insert(int x, int y, int z, int amount) {
        int here = level(x, y, z);
        int fits = Steps.fitting(here, amount);
        if (fits > 0) {
            set(x, y, z, here + fits);
            FlowRules.wakeAround(this, x, y, z);
        }
        return amount - fits;
    }

    /** Takes everything out of this block, like a device via Lib. The sum drops by exactly as much. */
    public int takeAll(FlowRules rules, int x, int y, int z) {
        int here = level(x, y, z);
        if (here <= 0) {
            return 0;
        }
        set(x, y, z, 0);
        rules.levelDropped(this, x, y, z, here);
        return here;
    }

    @Override
    public int random(int bound) {
        return random.nextInt(bound);
    }

    @Override
    public void wake(int x, int y, int z) {
        if (level(x, y, z) <= 0 || active[spot(x, y, z)]) {
            return;
        }
        active[spot(x, y, z)] = true;
        if (waitingCount == waiting.length) {
            waiting = Arrays.copyOf(waiting, waitingCount * 2);
        }
        waiting[waitingCount++] = spot(x, y, z);
    }

    void wakeAll() {
        for (int spot = 0; spot < steps.length; spot++) {
            int row = spot / width;
            wake(spot % width, row / depth, row % depth);
        }
    }

    public void round(FlowRules rules) {
        int[] round = Arrays.copyOf(waiting, waitingCount);
        waitingCount = 0;
        for (int spot : round) {
            active[spot] = false;
            int row = spot / width;
            rules.calculate(this, spot % width, row / depth, row % depth);
            if (seepage != null) {
                seepage.seep(this, spot % width, row / depth, row % depth);
            }
        }
        for (int tick = 0; tick < TICKS_PER_ROUND && seepage != null; tick++) {
            seepage.tick();
        }
    }

    /** @return rounds until everything stands still. If it never gets there, it is {@code max}. */
    public int untilCalm(FlowRules rules, int max) {
        int rounds = 0;
        while (waitingCount > 0 && rounds < max) {
            round(rules);
            rounds++;
        }
        return rounds;
    }

    /** Number of blocks that would still move. */
    int couldFlow(FlowRules rules) {
        int sum = 0;
        for (int spot = 0; spot < steps.length; spot++) {
            int row = spot / width;
            sum += rules.canFlow(this, spot % width, row / depth, row % depth) ? 1 : 0;
        }
        return sum;
    }

    boolean isCalm() {
        return waitingCount == 0;
    }

    public long sum() {
        long sum = 0;
        for (int level : steps) {
            sum += Math.max(0, level);
        }
        return sum;
    }

    public int[] all() {
        return steps.clone();
    }
}
