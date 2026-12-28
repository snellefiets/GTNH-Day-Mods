package com.snellefiets.daywaterflows.flow;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

import org.junit.jupiter.api.Test;

import com.snellefiets.daywaterflows.config.LiquidsConfig;

/** The list from the config. */
class FlowingLiquidsTest {

    /** A block that flows every 7 ticks, like Railcraft's creosote. */
    private static final class ViscousBlock extends Block {

        ViscousBlock() {
            super(Material.water);
        }

        @Override
        public int tickRate(World world) {
            return 7;
        }
    }

    private static final Block BLOCK = new ViscousBlock();

    private static String names(String... lines) {
        StringBuilder s = new StringBuilder();
        for (FlowingLiquid liquid : FlowingLiquids.read(lines, name -> BLOCK)) {
            s.append(liquid.index)
                .append(liquid.name)
                .append(liquid.needsSeal ? "+ " : " ");
        }
        return s.toString()
            .trim();
    }

    @Test
    void theDefault() {
        assertEquals("0water+ 1creosote", names("water;yes;yes", "creosote;yes;no"));
        assertEquals("0creosote 1water+", names("creosote;yes;no", "water;yes;yes"));
    }

    @Test
    void caseAndSpaces() {
        assertEquals("0water+", names("  Water ; YES; Yes"));
        assertEquals("0water+ 1creosote", names("water;true;TRUE", "CREOSOTE;yes;no"));
        assertEquals("0creosote", names("water;false;true", "creosote;yes;false"));
    }

    /** The line stays, the liquid does not flow. */
    @Test
    void switchedOff() {
        assertEquals("0creosote", names("water;no;yes", "creosote;yes;no"));
        assertEquals("", names("water;no;yes", "creosote;no;no"));
    }

    /** A wrong line does not count, all others do. */
    @Test
    void wrongLines() {
        for (String wrong : new String[] { "madeup;yes;yes", "oil;yes;no", "lava;yes;no", "water", "water;yes",
            ";yes;yes", "water;yes;yes;yes", "water;yes;", "water;maybe;yes", "water;yes;1", "water,yes,yes", ";;",
            "*;yes;no" }) {
            assertEquals("0creosote", names(wrong, "creosote;yes;no"), wrong);
        }
    }

    @Test
    void aDuplicateCountsOnlyOnceAndTheFirstWins() {
        assertEquals("0water+ 1creosote", names("water;yes;yes", "creosote;yes;no", "water;yes;no"));
        assertEquals("0creosote", names("water;no;yes", "creosote;yes;no", "water;yes;yes"));
    }

    /** This is how GTNHLib sends an empty list. */
    @Test
    void emptyList() {
        assertEquals("", names());
        assertEquals("", names(""));
    }

    /** Railcraft is missing or has switched off its block. */
    @Test
    void withoutABlockInTheWorld() {
        FlowingLiquid[] all = FlowingLiquids
            .read(new String[] { "creosote;yes;no", "water;yes;yes" }, name -> name.equals("water") ? BLOCK : null);
        assertEquals(1, all.length);
        assertEquals("water", all[0].name);
        assertEquals(0, all[0].index);
    }

    /** Creosote is more sluggish than water, its block says so. */
    @Test
    void intervalFromTheBlock() {
        FlowingLiquid creosote = FlowingLiquids.read(new String[] { "creosote;yes;no" }, name -> BLOCK)[0];
        assertEquals(7, creosote.interval());
        assertTrue(creosote.is(BLOCK));
        assertSame(BLOCK, creosote.still);
    }

    /** On a server GTNHLib swaps out the lines. If they are the same, everything goes on unchanged. */
    @Test
    void theServerDecides() {
        String[] own = LiquidsConfig.liquids;
        FlowingLiquid water = new FlowingLiquid(0, "water", null, null, () -> 5, true);
        try {
            LiquidsConfig.liquids = new String[] { "water;yes;yes" };
            FlowingLiquids.set(water);
            LiquidsConfig.liquids = new String[] { "water;yes;yes" };
            assertArrayEquals(new FlowingLiquid[] { water }, FlowingLiquids.all());
            assertSame(water, FlowingLiquids.of("water"));
            // Without Lib there is no block here, so nothing is left
            LiquidsConfig.liquids = new String[] { "water;no;yes" };
            assertNull(FlowingLiquids.of("water"));
            assertEquals(0, FlowingLiquids.all().length);
        } finally {
            LiquidsConfig.liquids = own;
            FlowingLiquids.set(water);
        }
        assertNotNull(Arrays.toString(FlowingLiquids.all()));
    }
}
