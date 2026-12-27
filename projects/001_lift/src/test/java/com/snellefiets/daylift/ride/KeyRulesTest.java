package com.snellefiets.daylift.ride;

import static net.minecraftforge.common.util.ForgeDirection.DOWN;
import static net.minecraftforge.common.util.ForgeDirection.EAST;
import static net.minecraftforge.common.util.ForgeDirection.NORTH;
import static net.minecraftforge.common.util.ForgeDirection.SOUTH;
import static net.minecraftforge.common.util.ForgeDirection.UP;
import static net.minecraftforge.common.util.ForgeDirection.WEST;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;

import net.minecraftforge.common.util.ForgeDirection;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylift.track.RailMeta;

/** Every key with every view, on the wall and in the floor. */
class KeyRulesTest {

    private static final ForgeDirection[] WALLS = { SOUTH, WEST, NORTH, EAST };
    private static final ForgeDirection[] ALL = ForgeDirection.VALID_DIRECTIONS;

    private static float yaw(ForgeDirection facing) {
        return RailMeta.of(facing) * 90.0F;
    }

    private static ForgeDirection press(Key key, ForgeDirection facing, ForgeDirection face,
        ForgeDirection... possible) {
        List<ForgeDirection> works = Arrays.asList(possible);
        return KeyRules.direction(key, yaw(facing), face, works::contains);
    }

    /** Whoever looks north has east on the right. */
    private static ForgeDirection rightOf(ForgeDirection facing) {
        return switch (facing) {
            case NORTH -> EAST;
            case EAST -> SOUTH;
            case SOUTH -> WEST;
            default -> NORTH;
        };
    }

    @Test
    void facingIsRounded() {
        assertEquals(SOUTH, KeyRules.facing(0));
        assertEquals(SOUTH, KeyRules.facing(44));
        assertEquals(WEST, KeyRules.facing(46));
        assertEquals(NORTH, KeyRules.facing(-180));
        assertEquals(EAST, KeyRules.facing(-90));
        assertEquals(EAST, KeyRules.facing(630));
        assertEquals(SOUTH, KeyRules.facing(-44));
    }

    @Test
    void onTheWallUpAndDown() {
        for (ForgeDirection wall : WALLS) {
            for (ForgeDirection facing : WALLS) {
                assertEquals(UP, press(Key.W, facing, wall, UP, DOWN));
                assertEquals(DOWN, press(Key.S, facing, wall, UP, DOWN));
                // At the very top W does nothing
                assertNull(press(Key.W, facing, wall, DOWN));
            }
        }
    }

    /** Left and right as the rider sees it, also with the back to the wall. */
    @Test
    void onTheWallLeftAndRight() {
        for (ForgeDirection wall : WALLS) {
            for (ForgeDirection facing : new ForgeDirection[] { wall, wall.getOpposite() }) {
                assertEquals(rightOf(facing), press(Key.D, facing, wall, ALL));
                assertEquals(rightOf(facing).getOpposite(), press(Key.A, facing, wall, ALL));
                // The rider is not looking sideways, W and S do nothing here
                ForgeDirection across = rightOf(facing);
                assertNull(press(Key.W, facing, wall, across, across.getOpposite()));
                assertNull(press(Key.S, facing, wall, across, across.getOpposite()));
            }
        }
    }

    @Test
    void alongTheWall() {
        for (ForgeDirection wall : WALLS) {
            ForgeDirection towardsWall = wall.getOpposite();
            for (ForgeDirection facing : new ForgeDirection[] { rightOf(wall), rightOf(towardsWall) }) {
                ForgeDirection back = facing.getOpposite();
                assertEquals(facing, press(Key.W, facing, wall, facing, back));
                assertEquals(back, press(Key.S, facing, wall, facing, back));
                // A and D as if the rider were looking at the wall
                assertEquals(rightOf(towardsWall), press(Key.D, facing, wall, facing, back));
                assertEquals(rightOf(wall), press(Key.A, facing, wall, facing, back));
                // If it also goes up or down, that counts first
                assertEquals(UP, press(Key.W, facing, wall, ALL));
            }
        }
    }

    /** Only the view decides. */
    @Test
    void inTheFloor() {
        for (ForgeDirection facing : WALLS) {
            assertEquals(facing, press(Key.W, facing, UP, WALLS));
            assertEquals(facing.getOpposite(), press(Key.S, facing, UP, WALLS));
            assertEquals(rightOf(facing), press(Key.D, facing, UP, WALLS));
            assertEquals(rightOf(facing).getOpposite(), press(Key.A, facing, UP, WALLS));
            // The rail runs crosswise: only A and D
            assertNull(press(Key.W, facing, UP, rightOf(facing), rightOf(facing).getOpposite()));
        }
    }

    // region Several keys

    private static PressedKeys pressed(int forward, int side) {
        return new PressedKeys(forward, side, false);
    }

    @Test
    void secondKeyIsQueued() {
        Keys keys = new Keys();
        assertTrue(keys.report(pressed(1, 0), 180, 0));
        keys.drivesWith(Key.W);
        assertNull(keys.queued());
        assertTrue(keys.report(pressed(1, -1), 170, 0));
        assertEquals(Key.D, keys.queued().key);
        // At a corner after that the rider has turned along by 90 degrees
        assertEquals(
            260,
            keys.queued()
                .yawAt(90));
        keys.turnWithQueued();
        assertEquals(Key.D, keys.leading());
        // The old one only counts again once it is pressed anew
        assertNull(keys.queued());
        assertFalse(keys.report(pressed(0, -1), 180, 0));
        assertTrue(keys.report(pressed(1, -1), 180, 0));
        assertEquals(Key.W, keys.queued().key);
    }

    @Test
    void leadingKeyReleased() {
        Keys keys = new Keys();
        keys.report(pressed(1, 0), 0, 0);
        keys.drivesWith(Key.W);
        keys.report(pressed(1, 1), 0, 0);
        assertFalse(keys.report(pressed(0, 1), 0, 0));
        assertNull(keys.leading());
        assertTrue(keys.isAnyPressed());
        assertEquals(
            Key.A,
            keys.newestFirst()
                .get(0).key);
    }

    /** From a standstill the one pressed last counts first. After Shift none counts anymore that is still pressed. */
    @Test
    void newestFirstAndShift() {
        Keys keys = new Keys();
        keys.report(pressed(0, 1), 0, 0);
        keys.report(pressed(-1, 1), 0, 0);
        assertEquals(
            Key.S,
            keys.newestFirst()
                .get(0).key);
        keys.forget();
        assertFalse(keys.report(pressed(-1, 1), 0, 0));
        assertFalse(keys.isAnyPressed());
        assertFalse(keys.report(pressed(0, 1), 0, 0));
        assertTrue(keys.report(pressed(-1, 1), 0, 0));
    }

    // endregion
}
