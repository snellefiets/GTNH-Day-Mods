package com.snellefiets.daylift.structure;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;

import com.snellefiets.daylib.api.IdleReason;
import com.snellefiets.daylift.DayLiftConfig;
import com.snellefiets.daylift.track.BlockPos;
import com.snellefiets.daylift.track.TrackPowerUnit;

/**
 * What a lift is missing, one line per finding. This only decides, the {@link StructureChecker} has looked before. It
 * is translated on the side of the player.
 */
public final class StructureReport {

    /** More spots of a blocked lane are not named. */
    private static final int MAX_SPOTS = 5;

    private final List<Line> lines = new ArrayList<>();
    private final Line length;
    /** Something stands on the only way. */
    private boolean blocked;

    private StructureReport(Line length) {
        this.length = length;
    }

    /**
     * @param powerUnits every one at the track
     * @param occupied   where something stands in the lane
     */
    static StructureReport evaluate(int rails, int platforms, List<TrackPowerUnit> powerUnits,
        List<BlockPos> occupied) {
        // Every power unit counts, even an empty one or one that is turned off
        int allowed = Math.max(1, powerUnits.size()) * DayLiftConfig.Column.maxRails;
        StructureReport report = new StructureReport(new Line(Finding.LENGTH, rails, allowed));
        if (platforms == 0) report.add(Finding.NO_PLATFORM);
        if (platforms > 1) report.add(Finding.TOO_MANY_PLATFORMS);
        report.checkPowerUnits(powerUnits);
        int minRails = DayLiftConfig.Column.minRails;
        if (rails < minRails) report.add(Finding.TOO_SHORT, rails, minRails);
        if (!powerUnits.isEmpty() && rails > allowed) report.add(Finding.TOO_LONG, rails, allowed);
        occupied.stream()
            .limit(MAX_SPOTS)
            .forEach(pos -> report.add(Finding.LANE_BLOCKED, pos.x, pos.y, pos.z));
        return report;
    }

    /** One that can deliver is enough, then the others do not matter. */
    private void checkPowerUnits(List<TrackPowerUnit> powerUnits) {
        if (powerUnits.isEmpty()) add(Finding.NO_POWER_UNIT);
        boolean canAnyDeliver = powerUnits.stream()
            .anyMatch(TrackPowerUnit::canDeliver);
        if (canAnyDeliver) return;
        boolean anyOff = powerUnits.stream()
            .anyMatch(powerUnit -> powerUnit.idleReason == IdleReason.REDSTONE);
        if (anyOff) add(Finding.POWER_UNIT_OFF);
        for (TrackPowerUnit powerUnit : powerUnits) {
            BlockPos vent = powerUnit.blockedVent;
            if (vent != null) add(Finding.VENT_BLOCKED, vent.x, vent.y, vent.z);
        }
    }

    /** What the only platform is doing right now. */
    void addUse(boolean isOccupied, boolean isCalled) {
        if (isOccupied) {
            add(Finding.OCCUPIED);
        } else if (isCalled) {
            add(Finding.MOVING);
        }
    }

    /** For a call, in L. If no power unit can deliver, the reason is already there. */
    public void checkSteam(int present, int needed) {
        if (present < needed && !hasPowerUnitProblem()) add(Finding.NOT_ENOUGH_STEAM, present, needed);
    }

    public void add(Finding finding, int... numbers) {
        lines.add(new Line(finding, numbers));
    }

    /** The way leads past everything that stands in the lane. */
    public void ignoreLane() {
        lines.removeIf(line -> line.finding == Finding.LANE_BLOCKED);
    }

    /** There is no way past here, and there is no other way. */
    public void markBlocked(BlockPos pos) {
        blocked = true;
        ignoreLane();
        add(Finding.LANE_BLOCKED, pos.x, pos.y, pos.z);
    }

    public boolean isReady() {
        return !blocked && lines.stream()
            .noneMatch(line -> line.finding.preventsRide());
    }

    /** Is a power unit that can deliver missing? */
    private boolean hasPowerUnitProblem() {
        return lines.stream()
            .anyMatch(
                line -> line.finding == Finding.NO_POWER_UNIT || line.finding == Finding.POWER_UNIT_OFF
                    || line.finding == Finding.VENT_BLOCKED);
    }

    /** Writes everything that is missing into the player's chat, one below the other. */
    public void tell(EntityPlayer player) {
        for (Line line : lines) player.addChatComponentMessage(message(line));
    }

    /** The first thing that keeps the lift from driving, null if nothing does. */
    public IChatComponent reason() {
        return lines.stream()
            .filter(line -> line.finding.preventsRide() || blocked && line.finding == Finding.LANE_BLOCKED)
            .findFirst()
            .map(StructureReport::message)
            .orElse(null);
    }

    public boolean has(Finding finding) {
        return lines.stream()
            .anyMatch(line -> line.finding == finding);
    }

    private static IChatComponent message(Line line) {
        return new ChatComponentTranslation(line.finding.langKey(), line.values());
    }

    /**
     * Everything that is shown at the button. If nothing is missing, "ready" is at the top, the length is always at the
     * bottom.
     */
    public List<Line> lines() {
        List<Line> all = new ArrayList<>();
        if (isReady()) all.add(new Line(Finding.READY));
        all.addAll(lines);
        all.add(length);
        return all;
    }

    /** A finding with its numbers. */
    public static final class Line {

        public final Finding finding;
        private final int[] numbers;

        private Line(Finding finding, int... numbers) {
            this.finding = finding;
            this.numbers = numbers;
        }

        /** What is filled in for %s in the text. */
        public Object[] values() {
            return Arrays.stream(numbers)
                .boxed()
                .toArray();
        }

        /** This is how the line goes to the client: number of the finding, then the numbers. */
        public int[] packed() {
            int[] packet = new int[numbers.length + 1];
            packet[0] = finding.ordinal();
            System.arraycopy(numbers, 0, packet, 1, numbers.length);
            return packet;
        }

        public static Line unpacked(int[] packet) {
            return new Line(Finding.values()[packet[0]], Arrays.copyOfRange(packet, 1, packet.length));
        }
    }
}
