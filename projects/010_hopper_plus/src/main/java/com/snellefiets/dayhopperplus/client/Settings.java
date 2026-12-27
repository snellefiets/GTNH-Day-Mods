package com.snellefiets.dayhopperplus.client;

import net.minecraft.client.gui.GuiScreen;

import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.gtnewhorizon.gtnhlib.config.SimpleGuiConfig;
import com.snellefiets.dayhopperplus.DayHopperPlus;
import com.snellefiets.dayhopperplus.DayHopperPlusConfig;

/** The page under Mod Options, Day Hoppy, Config. */
public final class Settings extends SimpleGuiConfig {

    public Settings(GuiScreen parent) throws ConfigException {
        super(parent, DayHopperPlus.MOD_ID, DayHopperPlus.MOD_NAME, DayHopperPlusConfig.class);
    }
}
