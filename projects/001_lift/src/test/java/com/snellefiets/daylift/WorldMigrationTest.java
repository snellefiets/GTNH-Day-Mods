package com.snellefiets.daylift;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import net.minecraftforge.common.util.ForgeDirection;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylift.track.RailEnd;
import com.snellefiets.daylift.track.TrackPartType;

/** Worlds from before 0.3.0, where horizontal rails were blocks of their own. The names never change anymore. */
class WorldMigrationTest {

    private static final ForgeDirection[] WALLS = { ForgeDirection.SOUTH, ForgeDirection.WEST, ForgeDirection.NORTH,
        ForgeDirection.EAST };

    @Test
    void namesInOldWorlds() {
        assertEquals("horizontal_guide_rail", WorldMigration.HORIZONTAL);
        assertEquals("horizontal_guide_rail_with_button", WorldMigration.HORIZONTAL_WITH_BUTTON);
    }

    @Test
    void inTheWallItStaysHorizontal() {
        for (int oldMeta = 0; oldMeta < WALLS.length; oldMeta++) {
            ForgeDirection wall = WALLS[oldMeta];
            List<RailEnd> ends = TrackPartType.RAIL.ends(WorldMigration.railMeta(oldMeta));
            for (RailEnd end : ends) {
                assertEquals(wall, end.face);
                assertEquals(0, end.direction.offsetY);
            }
        }
    }

    @Test
    void inTheFloorNothingChanges() {
        assertEquals(new RailEnd(ForgeDirection.UP, ForgeDirection.NORTH), firstEnd(WorldMigration.railMeta(4)));
        assertEquals(new RailEnd(ForgeDirection.UP, ForgeDirection.EAST), firstEnd(WorldMigration.railMeta(5)));
    }

    private static RailEnd firstEnd(int meta) {
        return TrackPartType.RAIL.ends(meta)
            .get(0);
    }

    /** The light is in the tile entity today, so the orientation is all that counts. */
    @Test
    void aLitButtonPointsTheSameWay() {
        for (int oldMeta = 0; oldMeta < WorldMigration.TOP_BIT; oldMeta++) {
            assertEquals(WorldMigration.railMeta(oldMeta), WorldMigration.railMeta(oldMeta + WorldMigration.TOP_BIT));
        }
    }
}
