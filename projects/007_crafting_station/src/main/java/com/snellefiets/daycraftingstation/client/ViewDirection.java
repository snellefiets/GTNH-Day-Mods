package com.snellefiets.daycraftingstation.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.util.MathHelper;

import com.snellefiets.daycraftingstation.storage.Offset;

/** One of the four directions a player can look, and what is left and right from there. */
enum ViewDirection {

    // In quarter turns of the player, starting at 0 degrees
    SOUTH(0, 1),
    WEST(-1, 0),
    NORTH(0, -1),
    EAST(1, 0);

    private static final int QUARTER_DEGREES = 90;

    private final int frontX;
    private final int frontZ;

    ViewDirection(int frontX, int frontZ) {
        this.frontX = frontX;
        this.frontZ = frontZ;
    }

    static ViewDirection of(float yaw) {
        int quarter = MathHelper.floor_double(yaw / QUARTER_DEGREES + 0.5);
        return values()[Math.floorMod(quarter, values().length)];
    }

    /** From left to right, then from top to bottom, then from front to back. */
    Comparator<Offset> order() {
        return Comparator.comparingInt(this::right)
            .thenComparingInt(place -> -place.y)
            .thenComparingInt(this::back);
    }

    /** The ends of the language keys for where this is, such as "right" and "below". */
    List<String> sides(Offset place) {
        List<String> sides = new ArrayList<>();
        addSide(sides, right(place), "left", "right");
        addSide(sides, back(place), "front", "behind");
        addSide(sides, place.y, "below", "above");
        return sides;
    }

    private static void addSide(List<String> sides, int distance, String before, String after) {
        if (distance != 0) sides.add(distance < 0 ? before : after);
    }

    private int right(Offset place) {
        return place.z * frontX - place.x * frontZ;
    }

    /** Behind the station, so further away from the player. */
    private int back(Offset place) {
        return place.x * frontX + place.z * frontZ;
    }
}
