package com.snellefiets.daywaterflows.client;

import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;

import com.snellefiets.daywaterflows.DayWaterFlows;
import com.snellefiets.daywaterflows.flow.ExtraFeature;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;

/** What stands on a switch with two positions. The same in the config menu and in the question for a new world. */
final class SwitchText {

    final String name;
    final String help;
    /** What the switch says in this position. */
    final String on;
    final String off;

    private SwitchText(String name, String help, String on, String off) {
        this.name = name;
        this.help = help;
        this.on = on;
        this.off = off;
    }

    static SwitchText mainSwitch() {
        return new SwitchText(setting("main"), setting("main.help"), green("running"), red("paused"));
    }

    static SwitchText of(FlowingLiquid liquid) {
        String name = I18n.format(liquid.still.getUnlocalizedName() + ".name");
        return new SwitchText(name, setting("liquid.help"), green("flows"), red("stands_still"));
    }

    static SwitchText of(ExtraFeature feature) {
        return new SwitchText(setting(feature.name), setting(feature.name + ".help"), green("on"), red("off"));
    }

    static SwitchText sealing() {
        return new SwitchText(setting("reseal"), setting("reseal.help"), green("yes"), setting("no"));
    }

    /** Without an open world it is only the preset for new ones. The name and the help say so then. */
    SwitchText asPreset() {
        return new SwitchText(setting("preset", name), setting("preset.help"), on, off);
    }

    static String key(String name) {
        return DayWaterFlows.MOD_ID + ".setting." + name;
    }

    private static String setting(String name, Object... values) {
        return I18n.format(key(name), values);
    }

    private static String green(String name) {
        return EnumChatFormatting.GREEN + setting(name);
    }

    private static String red(String name) {
        return EnumChatFormatting.RED + setting(name);
    }
}
