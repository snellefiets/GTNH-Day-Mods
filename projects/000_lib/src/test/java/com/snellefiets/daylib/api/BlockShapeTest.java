package com.snellefiets.daylib.api;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import net.minecraft.util.AxisAlignedBB;

import org.junit.jupiter.api.Test;

class BlockShapeTest {

    @Test
    void farmlandIsFull() {
        assertTrue(BlockShape.isFull(1, 15 / 16.0, 1));
    }

    @Test
    void missingRoomInAnyDirectionIsAGap() {
        double chest = 14 / 16.0;

        assertFalse(BlockShape.isFull(chest, 1, 1));
        assertFalse(BlockShape.isFull(1, chest, 1));
        assertFalse(BlockShape.isFull(1, 1, chest));
    }

    private static AxisAlignedBB box(double fromX, double fromY, double fromZ, double toX, double toY, double toZ) {
        return AxisAlignedBB.getBoundingBox(fromX, fromY, fromZ, toX, toY, toZ);
    }

    /** The middle of a cable and its arms to the west and to the east. */
    private static List<AxisAlignedBB> cable() {
        return new ArrayList<>(
            Arrays.asList(
                box(0.3, 0.3, 0.3, 0.7, 0.7, 0.7),
                box(0, 0.3, 0.3, 0.3, 0.7, 0.7),
                box(0.7, 0.3, 0.3, 1, 0.7, 0.7)));
    }

    @Test
    void aCableIsNotSolid() {
        assertFalse(BlockShape.isSolid(cable()));
    }

    @Test
    void aCableInAllDirectionsIsMostlyAir() {
        List<AxisAlignedBB> cable = cable();
        cable.add(box(0.3, 0, 0.3, 0.7, 0.3, 0.7));
        cable.add(box(0.3, 0.7, 0.3, 0.7, 1, 0.7));
        cable.add(box(0.3, 0.3, 0, 0.7, 0.7, 0.3));
        cable.add(box(0.3, 0.3, 0.7, 0.7, 0.7, 1));

        assertFalse(BlockShape.isSolid(cable));
    }

    @Test
    void aSlopeMadeOfStepsIsSolid() {
        List<AxisAlignedBB> slope = Arrays
            .asList(box(0, 0, 0, 0.25, 1, 1), box(0.25, 0, 0, 0.5, 0.75, 1), box(0.5, 0, 0, 1, 0.25, 1));

        assertTrue(BlockShape.isSolid(slope));
    }

    @Test
    void withoutPartsTheBoundsCount() {
        assertTrue(BlockShape.isSolid(Collections.emptyList()));
    }
}
