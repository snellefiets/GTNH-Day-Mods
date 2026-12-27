package com.snellefiets.daylib.client;

import net.minecraft.client.gui.GuiScreen;

import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.gtnewhorizon.gtnhlib.config.SimpleGuiConfig;
import com.snellefiets.daylib.DayLib;
import com.snellefiets.daylib.DayLibConfig;
import com.snellefiets.daylib.tickbreak.TickbreakConfig;

/** The page under Mod Options, Day Lib, Config. */
public final class Settings extends SimpleGuiConfig {

    public Settings(GuiScreen parent) throws ConfigException {
        super(parent, DayLib.MOD_ID, DayLib.MOD_NAME, TickbreakConfig.class, DayLibConfig.class);
    }
}
