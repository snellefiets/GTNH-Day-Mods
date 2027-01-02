package com.snellefiets.dayblocklabels.label;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Proxy;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.snellefiets.dayblocklabels.GameStandIn;

class AttachRulesTest {

    private static final double[] FULL = { 0, 0, 0, 1, 1, 1 };
    private static final double[] CARPET = { 0, 0, 0, 1, 0.0625, 1 };
    private static final int TOP = 1;
    private static final int SOUTH = 3;
    private static final int NORTH_FACING = 2;

    @BeforeAll
    static void startBlocks() {
        GameStandIn.start();
    }

    /** The same block everywhere. */
    private static IBlockAccess worldOf(Block block) {
        return (IBlockAccess) Proxy.newProxyInstance(
            AttachRulesTest.class.getClassLoader(),
            new Class<?>[] { IBlockAccess.class },
            (self, method, arguments) -> method.getReturnType() == Block.class ? block : 0);
    }

    private static boolean canHold(Block block) {
        return AttachRules.canHold(worldOf(block), 0, 0, 0);
    }

    private static boolean isFree(Block block) {
        return AttachRules.isFree(worldOf(block), 0, 0, 0);
    }

    @Test
    void labelHoldsOnSolidThingsOnly() {
        assertTrue(canHold(Blocks.stone));
        assertTrue(canHold(Blocks.chest));
        assertFalse(canHold(Blocks.air));
        assertFalse(canHold(Blocks.water));
        assertFalse(canHold(Blocks.tallgrass));
        assertFalse(canHold(Blocks.piston_extension));
    }

    @Test
    void labelTakesThePlaceOfAirAndGrassButNotOfWater() {
        assertTrue(isFree(Blocks.air));
        assertTrue(isFree(Blocks.tallgrass));
        assertFalse(isFree(Blocks.water));
        assertFalse(isFree(Blocks.stone));
    }

    @Test
    void playerFacesTheNearestOfFourDirections() {
        assertEquals(0, AttachRules.facing(0));
        assertEquals(0, AttachRules.facing(44));
        assertEquals(1, AttachRules.facing(46));
        assertEquals(2, AttachRules.facing(180));
        assertEquals(3, AttachRules.facing(-90));
        assertEquals(0, AttachRules.facing(720));
    }

    @Test
    void labelGoesWhereTheFaceWasClicked() {
        BlockFace face = new BlockFace(FULL, SOUTH, 0);
        assertEquals(
            0,
            AttachRules.labelOn(face, SOUTH, 0, 0.1, 0.9, 1)
                .position());
        assertEquals(
            4,
            AttachRules.labelOn(face, SOUTH, 0, 0.5, 0.5, 1)
                .position());
        assertEquals(
            8,
            AttachRules.labelOn(face, SOUTH, 0, 0.9, 0.1, 1)
                .position());
    }

    /** Looking north, the far edge is at the top and west is on the left. */
    @Test
    void onTopThePlayerDecidesWhichWayIsUp() {
        BlockFace face = new BlockFace(FULL, TOP, NORTH_FACING);
        Label label = AttachRules.labelOn(face, TOP, NORTH_FACING, 0.1, 1, 0.1);
        assertEquals(0, label.position());
        assertEquals(NORTH_FACING, label.facing);
        assertEquals(TOP, label.side);
    }

    @Test
    void facingOnlyCountsOnTopAndBottom() {
        assertEquals(0, AttachRules.labelOn(new BlockFace(FULL, SOUTH, 1), SOUTH, 1, 0.5, 0.5, 1).facing);
    }

    @Test
    void nothingGoesOnAFaceThatIsTooSmall() {
        assertNull(AttachRules.labelOn(new BlockFace(CARPET, SOUTH, 0), SOUTH, 0, 0.5, 0.03, 1));
    }
}
