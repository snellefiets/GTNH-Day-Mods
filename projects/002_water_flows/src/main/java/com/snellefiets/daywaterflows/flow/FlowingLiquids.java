package com.snellefiets.daywaterflows.flow;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Function;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

import com.snellefiets.daylib.api.WorldLiquid;
import com.snellefiets.daywaterflows.DayWaterFlows;
import com.snellefiets.daywaterflows.config.FlowConfig;
import com.snellefiets.daywaterflows.config.LiquidsConfig;

/** What flows in the overworld. Everything else stays the way Minecraft does it. */
public final class FlowingLiquids {

    /** The mod is only tested with these. Other names count as wrong, even if the liquid exists. */
    private static final List<String> POSSIBLE = Arrays.asList(WorldLiquid.WATER, WorldLiquid.CREOSOTE);
    private static final List<String> YES = Arrays.asList("yes", "true");
    private static final List<String> NO = Arrays.asList("no", "false");
    private static final FlowingLiquid[] NONE = {};
    /** What stands where in a line. */
    private static final int NAME = 0;
    private static final int FLOWS = 1;
    private static final int NEEDS_SEAL = 2;

    /**
     * {@code null} as long as the game is still loading. The client asks from several threads while drawing, so
     * everything always changes at once.
     */
    private static volatile LiquidList list;

    private FlowingLiquids() {}

    /** Only in loadComplete, before that Lib does not know the blocks. */
    public static synchronized void setUp() {
        LiquidList old = list;
        String[] lines = LiquidsConfig.liquids;
        if (old != null && Arrays.equals(old.lines, lines)) {
            list = new LiquidList(lines, old.all);
            return;
        }
        FlowingLiquid[] all = read(lines, WorldLiquid::block);
        list = new LiquidList(lines, all);
        for (FlowingLiquid liquid : all) {
            DayWaterFlows.LOG.info("Flows: {}", liquid.name);
        }
    }

    /** A wrong line does not count, and the log says why. The game starts in any case. */
    static FlowingLiquid[] read(String[] lines, Function<String, Block> blocks) {
        List<FlowingLiquid> all = new ArrayList<>();
        Set<String> names = new HashSet<>();
        for (String line : lines) {
            String[] parts = line.replaceAll("\\s", "")
                .toLowerCase(Locale.ROOT)
                .split(";", -1);
            if (isEmpty(parts)) {
                continue;
            }
            String mistake = mistake(parts, names);
            if (mistake != null) {
                warn(line, mistake);
                continue;
            }
            names.add(parts[NAME]);
            if (NO.contains(parts[FLOWS])) {
                continue;
            }
            Block block = blocks.apply(parts[NAME]);
            if (block == null) {
                warn(line, "there is no block in the world for it");
            } else {
                all.add(create(all.size(), parts[NAME], block, YES.contains(parts[NEEDS_SEAL])));
            }
        }
        return all.toArray(NONE);
    }

    /** This is how an empty list arrives from the server. */
    private static boolean isEmpty(String[] parts) {
        return parts.length == 1 && parts[NAME].isEmpty();
    }

    /** @return {@code null} if the line is correct */
    private static String mistake(String[] parts, Set<String> names) {
        if (parts.length != 3 || !isAnswer(parts[FLOWS]) || !isAnswer(parts[NEEDS_SEAL])) {
            return "a correct line is for example water;yes;yes";
        }
        if (!POSSIBLE.contains(parts[NAME])) {
            return "only water and creosote are possible";
        }
        return names.contains(parts[NAME]) ? "the name already appears further up" : null;
    }

    private static boolean isAnswer(String text) {
        return YES.contains(text) || NO.contains(text);
    }

    private static void warn(String line, String reason) {
        DayWaterFlows.LOG.warn("Liquid list: \"{}\" is not valid, {}", line, reason);
    }

    private static FlowingLiquid create(int number, String name, Block block, boolean needsSeal) {
        if (name.equals(WorldLiquid.WATER)) {
            return new FlowingLiquid(
                number,
                name,
                block,
                Blocks.flowing_water,
                () -> FlowConfig.intervalTicks,
                needsSeal);
        }
        // How viscous it is, its block says itself
        int interval = Math.max(1, block.tickRate(null));
        return new FlowingLiquid(number, name, block, block, () -> interval, needsSeal);
    }

    /** Only for tests. */
    static void set(FlowingLiquid... all) {
        list = new LiquidList(LiquidsConfig.liquids, all);
    }

    /** {@code null} if this block is not on the list. */
    public static FlowingLiquid of(Block block) {
        for (FlowingLiquid liquid : all()) {
            if (liquid.is(block)) {
                return liquid;
            }
        }
        return null;
    }

    public static FlowingLiquid of(String name) {
        for (FlowingLiquid liquid : all()) {
            if (liquid.name.equals(name)) {
                return liquid;
            }
        }
        return null;
    }

    /** Do not change. */
    public static FlowingLiquid[] all() {
        LiquidList current = list;
        if (current == null) {
            return NONE;
        }
        if (current.lines != LiquidsConfig.liquids && !LiquidFlow.isRunning()) {
            // On a server its list applies. GTNHLib swaps it out without reporting it. If a world is calculated here
            // itself, someone has changed it in the menu. Then it only applies in the next world
            setUp();
            current = list;
        }
        return current.all;
    }

    /** The lines from the config and what has come of them. */
    private static final class LiquidList {

        final String[] lines;
        final FlowingLiquid[] all;

        LiquidList(String[] lines, FlowingLiquid[] all) {
            this.lines = lines;
            this.all = all;
        }
    }
}
