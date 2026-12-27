package com.snellefiets.daylift.buildguide;

import java.util.List;
import java.util.function.Predicate;

import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.gtnewhorizon.structurelib.alignment.constructable.IMultiblockInfoContainer;
import com.gtnewhorizon.structurelib.alignment.enumerable.ExtendedFacing;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;
import com.snellefiets.daylib.DayLibBlocks;
import com.snellefiets.daylift.DayLiftBlocks;
import com.snellefiets.daylift.DayLiftConfig;
import com.snellefiets.daylift.rail.TileGuideRailWithButton;
import com.snellefiets.daylift.track.RailMeta;
import com.snellefiets.daylift.track.Track;
import com.snellefiets.daylift.track.WorldView;

/**
 * Tells StructureLib how to build a lift. The projector turns this into its hologram and NEI into the 3D model. The
 * platform is missing because both only know blocks.
 */
public final class LiftBuildGuide implements IMultiblockInfoContainer<TileGuideRailWithButton> {

    /** This many lines explain the hologram in the chat. */
    private static final int LINES = 3;
    /** This is how StructureLib reports that everything is already there. */
    private static final int DONE = -1;

    /** Each part is a single block. Where it goes is defined in {@link LiftPlan}. */
    private final IStructureDefinition<TileGuideRailWithButton> parts = StructureDefinition
        .<TileGuideRailWithButton>builder()
        .addShape(LiftPlan.Part.BUTTON.name(), new String[][] { { "K" } })
        .addElement('K', new LiftElement(DayLiftBlocks.guideRailWithButton, RailMeta::of))
        .addShape(LiftPlan.Part.RAIL.name(), new String[][] { { "S" } })
        .addElement('S', new LiftElement(DayLiftBlocks.guideRail, RailMeta::of))
        // Any side would do. Placed against the rail, its gauge faces away from it
        .addShape(LiftPlan.Part.POWER_UNIT.name(), new String[][] { { "A" } })
        .addElement('A', new LiftElement(DayLibBlocks.steamPowerUnit, ForgeDirection::ordinal))
        .addShape(LiftPlan.Part.FREE.name(), new String[][] { { "-" } })
        .build();

    private LiftBuildGuide() {}

    /** In init, after that NEI reads all build guides. */
    public static void register() {
        IMultiblockInfoContainer.registerTileClass(TileGuideRailWithButton.class, new LiftBuildGuide());
    }

    /**
     * First the column from bottom to top, then the power unit. If the player does not carry one, at least the column
     * is there.
     *
     * @param projectors one rail above the button per projector
     * @param build      gets every spot of the lift, one after the other. False if this is the end
     */
    private static void walkThrough(TileGuideRailWithButton button, ItemStack projectors,
        Predicate<LiftPlan.Spot> build) {
        // From a horizontal rail there is no column to build
        ForgeDirection front = button.columnFront();
        if (front == ForgeDirection.UNKNOWN) return;
        int rails = Math.min(projectors.stackSize + 1, DayLiftConfig.Column.maxRails);
        boolean isColumnDone = LiftPlan.column(button.pos(), front, rails)
            .stream()
            .allMatch(build);
        // Only now it is clear which rails belong to the track, and one at another rail is just as good
        if (!isColumnDone || hasPowerUnit(button)) return;
        List<LiftPlan.Spot> powerUnit = LiftPlan.powerUnit(button.pos(), front);
        if (build.test(powerUnit.get(0))) build.test(powerUnit.get(1));
    }

    private static boolean hasPowerUnit(TileGuideRailWithButton button) {
        // NEI already asks before the button itself is there
        World world = button.getWorldObj();
        Track track = Track.find(button.pos(), pos -> WorldView.partAt(world, pos));
        return track != null && track.powerUnitSpots()
            .stream()
            .anyMatch(pos -> WorldView.powerUnitAt(world, pos) != null);
    }

    /** Hologram, otherwise building in creative mode and in NEI. */
    @Override
    public void construct(ItemStack projectors, boolean hologramOnly, TileGuideRailWithButton button,
        ExtendedFacing clicked) {
        walkThrough(
            button,
            projectors,
            spot -> parts.buildOrHints(
                button,
                projectors,
                spot.part.name(),
                button.getWorldObj(),
                ExtendedFacing.DEFAULT,
                spot.pos.x,
                spot.pos.y,
                spot.pos.z,
                0,
                0,
                0,
                hologramOnly));
    }

    /** Building from the inventory, at most this many blocks at once. */
    @Override
    public int survivalConstruct(ItemStack projectors, int max, ISurvivalBuildEnvironment environment,
        TileGuideRailWithButton button, ExtendedFacing clicked) {
        int[] built = { DONE };
        walkThrough(button, projectors, spot -> {
            int added = parts.survivalBuild(
                button,
                projectors,
                spot.part.name(),
                button.getWorldObj(),
                ExtendedFacing.DEFAULT,
                spot.pos.x,
                spot.pos.y,
                spot.pos.z,
                0,
                0,
                0,
                1,
                environment,
                false);
            if (added == DONE) return true;
            built[0] = Math.max(built[0], 0) + added;
            return added > 0 && built[0] < max;
        });
        return built[0];
    }

    /** Appears in the chat when the hologram is shown. */
    @Override
    public String[] getDescription(ItemStack projectors) {
        String[] text = new String[LINES];
        for (int i = 0; i < LINES; i++) text[i] = StatCollector.translateToLocal("daylift.buildguide." + (i + 1));
        return text;
    }
}
