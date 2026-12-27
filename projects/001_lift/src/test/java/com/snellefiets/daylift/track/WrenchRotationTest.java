package com.snellefiets.daylift.track;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraftforge.common.util.ForgeDirection;

import org.junit.jupiter.api.Test;

/** The wrench: every orientation, every side, every field. */
class WrenchRotationTest {

    private static final ForgeDirection UP = ForgeDirection.UP;
    private static final ForgeDirection DOWN = ForgeDirection.DOWN;
    private static final double[] SPOTS = { 0.1, 0.5, 0.9 };

    private static ForgeDirection field(ForgeDirection side, double x, double y, double z) {
        return WrenchRotation.field(new ClickSpot(side, x, y, z));
    }

    @Test
    void nineFieldsOnEachSide() {
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            int centers = 0;
            int margins = 0;
            int corners = 0;
            for (double x : SPOTS) for (double y : SPOTS) for (double z : SPOTS) {
                // Only spots on this side
                double depth = (x - 0.5) * side.offsetX + (y - 0.5) * side.offsetY + (z - 0.5) * side.offsetZ;
                if (depth < 0.3) continue;
                ForgeDirection field = field(side, x, y, z);
                if (field == side) centers++;
                else if (field == ForgeDirection.UNKNOWN) corners++;
                else margins++;
            }
            assertEquals(1, centers);
            assertEquals(4, margins);
            assertEquals(4, corners);
        }
        assertEquals(UP, field(ForgeDirection.SOUTH, 0.5, 0.8, 1));
        assertEquals(ForgeDirection.EAST, field(ForgeDirection.SOUTH, 0.8, 0.5, 1));
        assertEquals(ForgeDirection.SOUTH, field(ForgeDirection.SOUTH, 0.7, 0.3, 1));
        assertEquals(ForgeDirection.UNKNOWN, field(ForgeDirection.SOUTH, 0.8, 0.8, 1));
        assertEquals(ForgeDirection.WEST, field(UP, 0.2, 1, 0.5));
    }

    @Test
    void railAfterEachClick() {
        for (int meta : TrackPartType.RAIL.metas()) for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            RailEnd before = TrackPartType.RAIL.ends(meta)
                .get(0);
            for (ForgeDirection field : ForgeDirection.VALID_DIRECTIONS) {
                if (field == side.getOpposite()) continue;
                String caseName = meta + " side " + side + " field " + field;
                int newMeta = WrenchRotation.turnedRail(meta, side, field);
                if (side == DOWN) {
                    assertEquals(TrackPartType.NO_META, newMeta, caseName);
                    continue;
                }
                assertTrue(newMeta != meta, caseName);
                int after = newMeta == TrackPartType.NO_META ? meta : newMeta;
                assertTrue(TrackPartType.RAIL.hasFace(after, side), caseName + ": the side is the front");
                if (field != side) {
                    assertTrue(
                        TrackPartType.RAIL.ends(after)
                            .contains(new RailEnd(side, field)),
                        caseName);
                    assertEquals(
                        newMeta,
                        WrenchRotation.turnedRail(meta, side, field.getOpposite()),
                        caseName + ": the opposite one does the same");
                } else if (before.face == side) {
                    assertEquals(TrackPartType.NO_META, newMeta, caseName + ": is already the front");
                } else if (before.direction != side && before.direction != side.getOpposite()) {
                    assertTrue(
                        TrackPartType.RAIL.ends(after)
                            .contains(new RailEnd(side, before.direction)),
                        caseName + ": run direction stays");
                }
            }
            assertEquals(TrackPartType.NO_META, WrenchRotation.turnedRail(meta, side, ForgeDirection.UNKNOWN));
        }
    }

    @Test
    void centerByExample() {
        // Vertical towards the south, now to the east: stays vertical
        assertEquals(3, WrenchRotation.turnedRail(0, ForgeDirection.EAST, ForgeDirection.EAST));
        // The same one from above: in the floor, runs away from the wall
        assertEquals(4, WrenchRotation.turnedRail(0, UP, UP));
        // In the floor north-south, now to the east: goes on running north-south. To the south: runs up and down there
        assertEquals(15, WrenchRotation.turnedRail(4, ForgeDirection.EAST, ForgeDirection.EAST));
        assertEquals(0, WrenchRotation.turnedRail(4, ForgeDirection.SOUTH, ForgeDirection.SOUTH));
        // Horizontal on the south wall, now to the west: goes on around the corner
        assertEquals(13, WrenchRotation.turnedRail(12, ForgeDirection.WEST, ForgeDirection.WEST));
    }

    /** From every orientation you get to every other one with at most one click. */
    @Test
    void everyOrientationWithOneClick() {
        for (int from : TrackPartType.RAIL.metas()) for (int to : TrackPartType.RAIL.metas()) {
            if (from == to) continue;
            RailEnd target = TrackPartType.RAIL.ends(to)
                .get(0);
            assertEquals(to, WrenchRotation.turnedRail(from, target.face, target.direction));
        }
    }

    /** A lit button from an old world. */
    @Test
    void oldValueCountsLikeTheValidOne() {
        assertEquals(TrackPartType.NO_META, WrenchRotation.turnedRail(8, ForgeDirection.SOUTH, UP));
        assertEquals(12, WrenchRotation.turnedRail(8, ForgeDirection.SOUTH, ForgeDirection.EAST));
    }

    @Test
    void junctionOnlyGetsAFront() {
        for (int meta : TrackPartType.JUNCTION.metas()) for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            boolean already = TrackPartType.JUNCTION.hasFace(meta, side);
            for (ForgeDirection field : ForgeDirection.VALID_DIRECTIONS) {
                if (field == side.getOpposite()) continue;
                int newMeta = WrenchRotation.turnedJunction(meta, side, field);
                if (already || side == DOWN) assertEquals(TrackPartType.NO_META, newMeta);
                else assertTrue(TrackPartType.JUNCTION.hasFace(newMeta, side));
            }
            assertEquals(TrackPartType.NO_META, WrenchRotation.turnedJunction(meta, side, ForgeDirection.UNKNOWN));
        }
    }
}
