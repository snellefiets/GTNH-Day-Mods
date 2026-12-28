package com.snellefiets.daywaterflows.pipe;

import static com.snellefiets.daywaterflows.pipe.PipeReplica.CREOSOTE;
import static com.snellefiets.daywaterflows.pipe.PipeReplica.EU;
import static com.snellefiets.daywaterflows.pipe.PipeReplica.WATER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.api.IPowerUnit;
import com.snellefiets.daylib.api.IdleReason;
import com.snellefiets.daywaterflows.pipe.PipeReplica.Basin;
import com.snellefiets.daywaterflows.pipe.PipeReplica.Pipe;
import com.snellefiets.daywaterflows.pipe.PipeReplica.SteamSupply;
import com.snellefiets.daywaterflows.pipe.PipeReplica.Values;

/** Intake, pipes and outlet together, tick by tick as in the game. */
class PipeBalanceTest {

    private static final int EAST = 5;
    private static final int WEST = 4;
    /** L per tick, the numbers of GregTech. */
    private static final int WOOD_SMALL = 10;
    private static final int COPPER_TINY = 3;
    private static final int BRONZE = 120;

    private final Values values = new Values();
    private IntakeLogic intake;
    private TakingTurns turns;
    private OutletLogic outlet;
    private Basin source;
    private Basin target;
    private List<IPowerUnit> units;
    private List<Pipe> pipes;
    private Random random;
    private int tick;
    private int start;

    private void build(int length, int perTick, int unitCount, long seed) {
        random = new Random(seed);
        tick = 0;
        intake = new IntakeLogic(values);
        turns = new TakingTurns(6);
        outlet = new OutletLogic(values);
        start = 20_000;
        source = new Basin(WATER, start, start);
        target = new Basin(null, 0, start);
        units = new ArrayList<>();
        for (int i = 0; i < unitCount; i++) {
            units.add(new SteamSupply(1_000_000));
        }
        pipes = new ArrayList<>();
        for (int i = 0; i < length; i++) {
            Pipe pipe = new Pipe(perTick, random.nextInt(5));
            if (i > 0) {
                connect(pipes.get(i - 1), pipe);
            }
            pipes.add(pipe);
        }
        pipes.get(length - 1).beside[EAST] = (side, liquid, amount, doFill) -> outlet.fill(liquid, amount, doFill);
    }

    private static void connect(Pipe left, Pipe right) {
        left.beside[EAST] = right;
        right.beside[WEST] = left;
    }

    /** The same order as in TileWaterIntake and TileWaterOutlet. */
    private void runSeconds(int seconds) {
        for (int i = 0; i < seconds * 20; i++) {
            tick++;
            if (tick % 20 == 0) {
                intake.work(source, units, true);
            }
            if (tick % 5 == 0 && intake.buffer.liters() > 0) {
                String liquid = intake.buffer.liquid();
                if (values.isRunning(liquid)) {
                    intake.buffer.remove(
                        turns.handOut(
                            intake.buffer.liters(),
                            (side, liters) -> side == EAST ? pipes.get(0)
                                .fill(WEST, liquid, liters, true) : 0));
                }
            }
            for (Pipe pipe : pipes) {
                pipe.tick(tick, random);
            }
            if (tick % 20 == 7) {
                outlet.work(target);
            }
        }
    }

    private int inPipes() {
        int sum = 0;
        for (Pipe pipe : pipes) {
            sum += pipe.liters;
        }
        return sum;
    }

    private int sum() {
        return (source.steps + target.steps) * 125 + intake.buffer.liters() + inPipes() + outlet.buffer.liters();
    }

    private int perSecond(int seconds) {
        int before = target.steps;
        runSeconds(seconds);
        return (target.steps - before) * 125 / seconds;
    }

    @Test
    void hundredSmallWoodenPipes() {
        for (int seed = 0; seed < 5; seed++) {
            build(100, WOOD_SMALL, 1, seed);
            int waited = 0;
            while (target.steps == 0) {
                runSeconds(1);
                waited++;
                assertTrue(waited < 90, "After 90 seconds nothing has arrived yet");
            }
            runSeconds(120);
            assertEquals(125, perSecond(240), 3);
            assertEquals(start * 125, sum());
        }
    }

    @Test
    void thinPipesOnlySlowItDown() {
        build(20, COPPER_TINY, 1, 1);
        runSeconds(300);
        assertEquals(60, perSecond(300), 6);
        assertEquals(start * 125, sum());
        int takenIn = start - source.steps;
        assertEquals(takenIn * EU, 1_000_000 - ((SteamSupply) units.get(0)).eu, "Only what comes is paid for");
    }

    @Test
    void fourUnitsThroughBronze() {
        build(50, BRONZE, 4, 1);
        runSeconds(300);
        assertEquals(500, perSecond(200), 15);
    }

    @Test
    void everythingRunsOutOfAFullLine() {
        build(128, WOOD_SMALL, 1, 1);
        target.room = 0;
        runSeconds(600);
        assertTrue(intake.buffer.liters() > 875, "There is no room for another eighth");
        long steam = ((SteamSupply) units.get(0)).eu;
        runSeconds(60);
        assertEquals(steam, ((SteamSupply) units.get(0)).eu, "Full means stop");
        assertEquals(start * 125, sum());
        units.clear();
        target.room = start;
        runSeconds(400);
        assertEquals(0, inPipes());
        assertEquals(0, intake.buffer.liters());
        assertTrue(outlet.buffer.liters() < 125);
        assertEquals(start * 125, sum());
    }

    /** Everything a player can do, in random order. Only what was in broken pipes is missing. */
    @Test
    void randomGames() {
        for (int game = 0; game < 150; game++) {
            build(1 + new Random(game).nextInt(20), new int[] { 3, 10, 30, 120 }[game % 4], game % 5, game);
            int lost = 0;
            for (int step = 0; step < 100; step++) {
                int index = random.nextInt(pipes.size());
                switch (random.nextInt(10)) {
                    case 0 -> {
                        lost += pipes.get(index).liters;
                        pipes.get(index).liters = 0;
                        pipes.get(index).liquid = null;
                    }
                    case 1 -> {
                        if (index > 0) {
                            pipes.get(index - 1).beside[EAST] = null;
                            pipes.get(index).beside[WEST] = null;
                        }
                    }
                    case 2 -> {
                        for (int i = 1; i < pipes.size(); i++) {
                            connect(pipes.get(i - 1), pipes.get(i));
                        }
                    }
                    case 3 -> target.room = random.nextInt(start);
                    case 4 -> values.stopped = random.nextBoolean() ? WATER : null;
                    case 5 -> {
                        for (IPowerUnit unit : units) {
                            ((SteamSupply) unit).idleReason = random.nextBoolean() ? IdleReason.REDSTONE
                                : IdleReason.NONE;
                        }
                    }
                    case 6 -> source.locked = !source.locked;
                    default -> runSeconds(1 + random.nextInt(10));
                }
                assertEquals(start * 125, sum() + lost, "game " + game + ", step " + step);
                assertTrue(intake.buffer.liters() >= 0 && intake.buffer.liters() <= SmallTank.CAPACITY);
                assertTrue(outlet.buffer.liters() >= 0 && outlet.buffer.liters() <= SmallTank.CAPACITY);
            }
            values.stopped = null;
        }
    }

    @Test
    void creosoteWorksTheSame() {
        build(5, WOOD_SMALL, 1, 1);
        source.liquid = CREOSOTE;
        runSeconds(60);
        assertEquals(CREOSOTE, target.liquid);
        assertEquals(start * 125, sum());
    }
}
