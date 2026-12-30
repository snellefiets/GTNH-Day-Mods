package com.snellefiets.daylift.structure;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.api.IdleReason;
import com.snellefiets.daylift.DefaultConfig;
import com.snellefiets.daylift.FakePowerUnit;
import com.snellefiets.daylift.track.BlockPos;
import com.snellefiets.daylift.track.TrackPowerUnit;

class StructureReportTest {

    private static final List<BlockPos> LANE_FREE = Collections.emptyList();

    @BeforeEach
    void setDefaults() {
        DefaultConfig.set();
    }

    @Test
    void nothingIsMissing() {
        StructureReport report = check(2, 1, powerUnits(IdleReason.NONE));
        assertTrue(report.isReady());
        assertEquals(findings(Finding.READY), findings(report));
        assertTrue(check(64, 1, powerUnits(IdleReason.NONE)).isReady());
    }

    /** Whether there is enough steam is only settled by calling. */
    @Test
    void anEmptyPowerUnitIsEnough() {
        assertTrue(check(10, 1, powerUnits(IdleReason.EMPTY)).isReady());
    }

    @Test
    void eachFindingAlone() {
        assertEquals(findings(Finding.NO_PLATFORM), findings(check(10, 0, powerUnits(IdleReason.NONE))));
        assertEquals(findings(Finding.TOO_MANY_PLATFORMS), findings(check(10, 2, powerUnits(IdleReason.NONE))));
        assertEquals(findings(Finding.NO_POWER_UNIT), findings(check(10, 1, powerUnits())));
        assertEquals(findings(Finding.POWER_UNIT_OFF), findings(check(10, 1, powerUnits(IdleReason.REDSTONE))));
        assertFalse(check(1, 1, powerUnits(IdleReason.NONE)).isReady());
    }

    @Test
    void ventBlockedWithPosition() {
        StructureReport report = StructureReport.evaluate(
            10,
            1,
            Arrays.asList(
                loaded(IdleReason.VENT_BLOCKED, new BlockPos(-7, 70, 12)),
                loaded(IdleReason.VENT_BLOCKED, new BlockPos(1, 2, 3))),
            LANE_FREE);
        assertEquals(findings(Finding.VENT_BLOCKED, Finding.VENT_BLOCKED), findings(report));
        assertArrayEquals(
            new Object[] { -7, 70, 12 },
            report.lines()
                .get(0)
                .values());
    }

    /** What the unit was like before its chunk was unloaded counts, and the player learns where to look. */
    @Test
    void ventBlockedFarAway() {
        BlockPos vent = new BlockPos(500, 70, 12);
        TrackPowerUnit farAway = new TrackPowerUnit(new BlockPos(499, 70, 12), IdleReason.VENT_BLOCKED, vent, null);
        StructureReport report = StructureReport.evaluate(10, 1, Collections.singletonList(farAway), LANE_FREE);
        assertFalse(report.isReady());
        assertArrayEquals(new Object[] { 500, 70, 12 }, only(report).values());
    }

    /** With redstone the power unit only names the signal, still both should be shown. */
    @Test
    void offAndVentBlocked() {
        StructureReport report = StructureReport
            .evaluate(10, 1, Collections.singletonList(loaded(IdleReason.REDSTONE, new BlockPos(1, 2, 3))), LANE_FREE);
        assertEquals(findings(Finding.POWER_UNIT_OFF, Finding.VENT_BLOCKED), findings(report));
    }

    @Test
    void aSecondPowerUnitIsEnough() {
        for (IdleReason idleReason : new IdleReason[] { IdleReason.REDSTONE, IdleReason.VENT_BLOCKED }) {
            List<TrackPowerUnit> two = Arrays
                .asList(loaded(idleReason, new BlockPos(1, 2, 3)), loaded(IdleReason.NONE, null));
            assertTrue(
                StructureReport.evaluate(10, 1, two, LANE_FREE)
                    .isReady());
        }
    }

    @Test
    void tooShortAndTooLong() {
        StructureReport.Line shortLine = only(check(1, 1, powerUnits(IdleReason.NONE)));
        assertEquals(Finding.TOO_SHORT, shortLine.finding);
        assertArrayEquals(new Object[] { 1, 2 }, shortLine.values());
        StructureReport.Line longLine = only(check(65, 1, powerUnits(IdleReason.NONE)));
        assertEquals(Finding.TOO_LONG, longLine.finding);
        assertArrayEquals(new Object[] { 65, 64 }, longLine.values());
    }

    /** An empty one or one that is turned off counts too. */
    @Test
    void eachPowerUnitAllowsMore() {
        List<TrackPowerUnit> two = powerUnits(IdleReason.NONE, IdleReason.REDSTONE);
        assertTrue(check(65, 1, two).isReady());
        assertTrue(check(128, 1, two).isReady());
        StructureReport.Line longLine = only(check(129, 1, two));
        assertEquals(Finding.TOO_LONG, longLine.finding);
        assertArrayEquals(new Object[] { 129, 128 }, longLine.values());
        // Without a power unit only the power unit is missing
        assertEquals(findings(Finding.NO_POWER_UNIT), findings(check(200, 1, powerUnits())));
    }

    /** A block in the lane only blocks its own spot, one line per position, at most five. */
    @Test
    void laneDoesNotPreventAnything() {
        List<BlockPos> seven = new ArrayList<>();
        for (int y = 60; y < 67; y++) seven.add(new BlockPos(-3, y, 7));
        StructureReport report = StructureReport.evaluate(10, 1, powerUnits(IdleReason.NONE), seven);
        assertTrue(report.isReady());
        assertEquals(
            findings(
                Finding.READY,
                Finding.LANE_BLOCKED,
                Finding.LANE_BLOCKED,
                Finding.LANE_BLOCKED,
                Finding.LANE_BLOCKED,
                Finding.LANE_BLOCKED),
            findings(report));
        assertArrayEquals(
            new Object[] { -3, 60, 7 },
            report.lines()
                .get(1)
                .values());
        report.ignoreLane();
        assertEquals(findings(Finding.READY), findings(report));
    }

    /** If the block stands on the only way, it does not come, and only this one is named. */
    @Test
    void blockedWay() {
        StructureReport report = StructureReport
            .evaluate(10, 1, powerUnits(IdleReason.NONE), Arrays.asList(new BlockPos(1, 2, 3), new BlockPos(4, 5, 6)));
        report.markBlocked(new BlockPos(4, 5, 6));
        assertFalse(report.isReady());
        assertArrayEquals(new Object[] { 4, 5, 6 }, only(report).values());
    }

    /** The length is always at the very bottom. */
    @Test
    void lengthIsAlwaysThere() {
        List<StructureReport.Line> lines = check(70, 1, powerUnits(IdleReason.NONE, IdleReason.EMPTY)).lines();
        StructureReport.Line last = lines.get(lines.size() - 1);
        assertEquals(Finding.LENGTH, last.finding);
        assertArrayEquals(new Object[] { 70, 128 }, last.values());
    }

    @Test
    void everythingMissingAtOnce() {
        StructureReport report = StructureReport
            .evaluate(1, 0, powerUnits(), Collections.singletonList(new BlockPos(0, 80, 0)));
        assertEquals(
            findings(Finding.NO_PLATFORM, Finding.NO_POWER_UNIT, Finding.TOO_SHORT, Finding.LANE_BLOCKED),
            findings(report));
    }

    @Test
    void wayToTheClient() {
        for (int[] packet : new int[][] { { Finding.READY.ordinal() },
            { Finding.VENT_BLOCKED.ordinal(), -7, 70, 12 } }) {
            assertArrayEquals(
                packet,
                StructureReport.Line.unpacked(packet)
                    .packed());
        }
    }

    /** At the button it also says whether the platform can come right now. */
    @Test
    void whatThePlatformIsDoing() {
        assertEquals(Finding.OCCUPIED, whileUsed(true, false));
        assertEquals(Finding.MOVING, whileUsed(false, true));
        // Somebody has just landed on it, it stops in a moment
        assertEquals(Finding.OCCUPIED, whileUsed(true, true));
        StructureReport unused = check(10, 1, powerUnits(IdleReason.NONE));
        unused.addUse(false, false);
        assertEquals(findings(Finding.READY), findings(unused));
    }

    private static Finding whileUsed(boolean isOccupied, boolean isCalled) {
        StructureReport report = check(10, 1, powerUnits(IdleReason.NONE));
        report.addUse(isOccupied, isCalled);
        return only(report).finding;
    }

    @Test
    void steamForTheWay() {
        StructureReport enough = check(10, 1, powerUnits(IdleReason.NONE));
        enough.checkSteam(400, 400);
        assertTrue(enough.isReady());
        StructureReport tooLittle = check(10, 1, powerUnits(IdleReason.EMPTY));
        tooLittle.checkSteam(396, 400);
        assertEquals(Finding.NOT_ENOUGH_STEAM, only(tooLittle).finding);
        assertArrayEquals(new Object[] { 396, 400 }, only(tooLittle).values());
        // Turned off it cannot deliver anything, and that is what the player has to know
        StructureReport off = check(10, 1, powerUnits(IdleReason.REDSTONE));
        off.checkSteam(0, 400);
        assertEquals(findings(Finding.POWER_UNIT_OFF), findings(off));
    }

    private static StructureReport check(int rails, int platforms, List<TrackPowerUnit> powerUnits) {
        return StructureReport.evaluate(rails, platforms, powerUnits, LANE_FREE);
    }

    @Test
    void theReasonIsTheFirstThingThatKeepsItFromDriving() {
        assertNull(check(10, 1, powerUnits(IdleReason.NONE)).reason());
        assertEquals("daylift.structure.no_platform", key(check(10, 0, powerUnits(IdleReason.NONE)).reason()));
        StructureReport blocked = check(10, 1, powerUnits(IdleReason.NONE));
        blocked.markBlocked(new BlockPos(4, 5, 6));
        assertEquals("daylift.structure.lane_blocked", key(blocked.reason()));
    }

    private static String key(IChatComponent reason) {
        return ((ChatComponentTranslation) reason).getKey();
    }

    private static List<TrackPowerUnit> powerUnits(IdleReason... idleReasons) {
        List<TrackPowerUnit> units = new ArrayList<>();
        for (IdleReason idleReason : idleReasons) units.add(loaded(idleReason, null));
        return units;
    }

    private static TrackPowerUnit loaded(IdleReason idleReason, BlockPos blockedVent) {
        return new TrackPowerUnit(new BlockPos(0, 0, 0), idleReason, blockedVent, new FakePowerUnit(1000));
    }

    private static List<Finding> findings(Finding... findings) {
        return Arrays.asList(findings);
    }

    /** Without the length, which is always there. */
    private static List<Finding> findings(StructureReport report) {
        return report.lines()
            .stream()
            .map(line -> line.finding)
            .filter(finding -> finding != Finding.LENGTH)
            .collect(Collectors.toList());
    }

    private static StructureReport.Line only(StructureReport report) {
        assertEquals(1, findings(report).size());
        return report.lines()
            .get(0);
    }
}
