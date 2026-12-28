package com.snellefiets.daywaterflows.client;

import java.util.function.Consumer;

import com.snellefiets.daywaterflows.flow.ExtraFeature;
import com.snellefiets.daywaterflows.flow.FlowSwitches;
import com.snellefiets.daywaterflows.flow.FlowingLiquid;

import cpw.mods.fml.client.config.ConfigGuiType;
import cpw.mods.fml.client.config.DummyConfigElement;

/**
 * A row with a switch. For a text with fixed choices Forge shows a button that goes through them one after the other.
 * Here there are two.
 */
final class SwitchEntry extends DummyConfigElement<String> {

    private final SwitchText text;
    private final Consumer<Boolean> setter;

    /** Forge shows a key that does not exist just as it is, so the finished name can stand there. */
    private SwitchEntry(SwitchText text, String defaultText, boolean isOn, Consumer<Boolean> setter) {
        super(text.name, defaultText, ConfigGuiType.STRING, text.name, new String[] { text.on, text.off });
        this.text = text;
        this.setter = setter;
        value = isOn ? text.on : text.off;
    }

    static SwitchEntry mainSwitch() {
        SwitchText text = ofThisWorld(SwitchText.mainSwitch());
        return new SwitchEntry(
            text,
            text.on,
            !FlowSwitches.isPaused(),
            running -> FlowSwitches.setMainSwitch(!running));
    }

    static SwitchEntry of(FlowingLiquid liquid) {
        SwitchText text = ofThisWorld(SwitchText.of(liquid));
        return new SwitchEntry(text, text.on, FlowSwitches.isSwitchedOn(liquid), on -> FlowSwitches.set(liquid, on));
    }

    private static SwitchText ofThisWorld(SwitchText text) {
        return FlowSwitches.worldState() == null ? text.asPreset() : text;
    }

    /** Only exists while a world is open. */
    static SwitchEntry sealing() {
        SwitchText text = SwitchText.sealing();
        return new SwitchEntry(
            text,
            text.off,
            FlowSwitches.current().reseal,
            on -> FlowSwitches.set(before -> before.withResealing(on)));
    }

    static SwitchEntry of(ExtraFeature feature) {
        SwitchText text = SwitchText.of(feature);
        return new SwitchEntry(text, text.on, feature.isSwitchedOn(), isOn -> FlowSwitches.set(feature, isOn));
    }

    @Override
    public String getComment() {
        return text.help;
    }

    /** Only comes with "Done", and only if someone has switched it. */
    @Override
    public void set(String chosen) {
        setter.accept(chosen.equals(text.on));
    }
}
