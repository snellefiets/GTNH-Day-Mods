package com.snellefiets.daywaterflows.client;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;
import com.snellefiets.daywaterflows.DayWaterFlows;
import com.snellefiets.daywaterflows.config.ControlTickerConfig;
import com.snellefiets.daywaterflows.config.DisplacementConfig;
import com.snellefiets.daywaterflows.config.FlowConfig;
import com.snellefiets.daywaterflows.config.GapsConfig;
import com.snellefiets.daywaterflows.config.LiquidsConfig;
import com.snellefiets.daywaterflows.config.MessengerConfig;
import com.snellefiets.daywaterflows.config.PerformanceConfig;
import com.snellefiets.daywaterflows.config.PipeConfig;
import com.snellefiets.daywaterflows.config.PumpConfig;
import com.snellefiets.daywaterflows.config.SealingConfig;
import com.snellefiets.daywaterflows.flow.ExtraFeature;
import com.snellefiets.daywaterflows.flow.FlowSwitches;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;
import com.snellefiets.daywaterflows.flow.FlowingLiquids;

import cpw.mods.fml.client.config.DummyConfigElement.DummyCategoryElement;
import cpw.mods.fml.client.config.GuiConfig;
import cpw.mods.fml.client.config.IConfigElement;

/**
 * At the top the switches of the open world, below everything else from the config, every group on its own page. That
 * applies to all worlds.
 */
@SuppressWarnings("rawtypes")
public final class ConfigScreen extends GuiConfig {

    /** What happens near a player and what happens far away. In the file this is spread over four categories. */
    private static final Object[][] NEAR_AND_FAR = {
        // Near
        { PerformanceConfig.class, "nearRings" }, { FlowConfig.class, "intervalTicks" },
        { ControlTickerConfig.class, "nearRunners" }, { ControlTickerConfig.class, "nearInterval" },
        { ControlTickerConfig.class, "playerRadius" },
        // Far
        { PerformanceConfig.class, "farBlocks" }, { ControlTickerConfig.class, "farRunners" },
        { ControlTickerConfig.class, "farInterval" },
        // For both
        { ControlTickerConfig.class, "range" }, { ControlTickerConfig.class, "followRange" },
        { ControlTickerConfig.class, "minDifference" }, { PerformanceConfig.class, "timeMicroseconds" },
        // Long Distance Waterflow
        { MessengerConfig.class, "enabled" }, { MessengerConfig.class, "strategy" }, { MessengerConfig.class, "count" },
        { MessengerConfig.class, "distance" }, { MessengerConfig.class, "rings" },
        { MessengerConfig.class, "interval" }, { MessengerConfig.class, "intervalAfterFind" } };

    private static final Object[][] FLOW = { { FlowConfig.class, "minDifference" }, { FlowConfig.class, "edgeSearch" },
        { FlowConfig.class, "dipSearch" } };

    /** These groups look like they do in the file. */
    private static final Class<?>[] OTHERS = { SealingConfig.class, GapsConfig.class, DisplacementConfig.class,
        PumpConfig.class, PipeConfig.class };

    /** Forge calls this every time it is opened. So the rows always show the state of right now. */
    public ConfigScreen(GuiScreen parent) {
        super(parent, entries(), DayWaterFlows.MOD_ID, false, false, DayWaterFlows.MOD_NAME);
    }

    private static List<IConfigElement> entries() {
        List<IConfigElement> entries = new ArrayList<>();
        Minecraft minecraft = Minecraft.getMinecraft();
        // On someone else's server its switches apply. There only the command sets them
        if (minecraft.theWorld == null || minecraft.isIntegratedServerRunning()) {
            entries.add(SwitchEntry.mainSwitch());
            for (FlowingLiquid liquid : FlowingLiquids.all()) {
                entries.add(SwitchEntry.of(liquid));
            }
            if (FlowSwitches.worldState() != null) {
                entries.add(SwitchEntry.sealing());
            }
            for (ExtraFeature feature : ExtraFeature.values()) {
                entries.add(SwitchEntry.of(feature));
            }
        }
        entries.add(group("near_far", NEAR_AND_FAR));
        entries.addAll(ConfigurationManager.getConfigElementsMulti(true, LiquidsConfig.class));
        entries.add(group("flow", FLOW));
        entries.addAll(ConfigurationManager.getConfigElementsMulti(true, OTHERS));
        return entries;
    }

    private static IConfigElement group(String name, Object[][] values) {
        List<IConfigElement> entries = new ArrayList<>();
        for (Object[] value : values) {
            entries.add(entry((Class<?>) value[0], (String) value[1]));
        }
        return new DummyCategoryElement<>(name, SwitchText.key(name), entries);
    }

    private static IConfigElement entry(Class<?> type, String name) {
        for (IConfigElement entry : ConfigurationManager.getConfigElementsMulti(false, type)) {
            if (entry.getName()
                .equals(name)) {
                return entry;
            }
        }
        throw new IllegalArgumentException(type.getSimpleName() + " has no " + name);
    }
}
