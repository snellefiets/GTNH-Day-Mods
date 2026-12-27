package com.snellefiets.daylib.powerunit;

import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;

import net.minecraft.util.EnumChatFormatting;

import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.drawable.Rectangle;
import com.cleanroommc.modularui.drawable.UITexture;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.utils.Alignment;
import com.cleanroommc.modularui.value.sync.BooleanSyncValue;
import com.cleanroommc.modularui.value.sync.IntSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widget.Widget;
import com.cleanroommc.modularui.widgets.TextWidget;
import com.cleanroommc.modularui.widgets.layout.Flow;
import com.snellefiets.daylib.DayLib;
import com.snellefiets.daylib.DayLibBlocks;
import com.snellefiets.daylib.DayLibConfig;

/**
 * The window of the Steam Power Unit: name, steam level and state on the left, the pressure gauge at the right edge.
 * The
 * server builds it as well and sends the four values while it is open.
 */
final class PowerUnitWindow {

    private static final int WIDTH = 200;
    private static final int HEIGHT = 88;
    private static final int GAUGE_WIDTH = 48;
    private static final int GAUGE_HEIGHT = 42;

    /** Distance between the text and the edge of the red bar. The other rows are indented by the same amount. */
    private static final int INDENT = 4;
    private static final int MARGIN = 5;

    private static final int TEXT_COLOR = 0xFF2A1608;
    private static final int WARNING = 0xFF6E0F0A;
    private static final int WARNING_TEXT = 0xFFFFE9DC;

    private static final UITexture FRAME = UITexture.builder()
        .location(DayLib.MOD_ID, "gui/window")
        .imageSize(32, 32)
        .adaptable(3)
        .build();
    private static final UITexture PRESSURE_GAUGE = UITexture.fullImage(DayLib.MOD_ID, "gui/pressure_gauge");

    private PowerUnitWindow() {}

    static ModularPanel build(TileSteamPowerUnit unit, PanelSyncManager sync) {
        IntSyncValue steam = new IntSyncValue(unit::steam);
        IntSyncValue tank = new IntSyncValue(() -> DayLibConfig.tankLiters);
        BooleanSyncValue redstone = new BooleanSyncValue(unit::hasRedstone);
        BooleanSyncValue blocked = new BooleanSyncValue(unit::isVentBlocked);
        sync.syncValue("steam", steam)
            .syncValue("tank", tank)
            .syncValue("redstone", redstone)
            .syncValue("blocked", blocked);

        IKey name = IKey.lang("tile." + DayLib.MOD_ID + "." + DayLibBlocks.STEAM_POWER_UNIT + ".name")
            .style(EnumChatFormatting.BOLD);
        IKey level = IKey.lang(
            "daylib.powerunit.level",
            () -> new Object[] { formatNumber(steam.getIntValue()), formatNumber(tank.getIntValue()) });

        Flow rows = Flow.column()
            .pos(MARGIN, MARGIN + 2)
            .size(WIDTH - 2 * MARGIN, HEIGHT - 2 * MARGIN - 4)
            .crossAxisAlignment(Alignment.CrossAxis.START)
            .childPadding(4)
            .collapseDisabledChild()
            .child(row(name))
            .child(row(level))
            .child(
                row(IKey.lang("daylib.powerunit.on"))
                    .setEnabledIf(w -> !redstone.getBoolValue() && !blocked.getBoolValue()))
            .child(row(IKey.lang("daylib.powerunit.off_redstone")).setEnabledIf(w -> redstone.getBoolValue()))
            .child(
                new TextWidget<>(IKey.lang("daylib.powerunit.vent_blocked")).color(WARNING_TEXT)
                    .shadow(false)
                    .padding(INDENT, 2)
                    .background(new Rectangle().color(WARNING))
                    .setEnabledIf(w -> blocked.getBoolValue()))
            .child(row(IKey.lang("daylib.powerunit.vent_hint")).setEnabledIf(w -> blocked.getBoolValue()));

        return ModularPanel.defaultPanel(DayLib.MOD_ID + ":" + DayLibBlocks.STEAM_POWER_UNIT, WIDTH, HEIGHT)
            .background(FRAME)
            .child(rows)
            .child(
                new Widget<>().size(GAUGE_WIDTH, GAUGE_HEIGHT)
                    .pos(WIDTH, (HEIGHT - GAUGE_HEIGHT) / 2)
                    .background(PRESSURE_GAUGE)
                    .overlay(new Needle(() -> (double) steam.getIntValue() / tank.getIntValue()))
                    .excludeAreaInRecipeViewer());
    }

    private static TextWidget<?> row(IKey text) {
        return new TextWidget<>(text).color(TEXT_COLOR)
            .shadow(false)
            .marginLeft(INDENT);
    }
}
