package com.snellefiets.daycreatures.client;

import net.minecraft.client.gui.GuiScreen;

import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.gtnewhorizon.gtnhlib.config.SimpleGuiConfig;
import com.snellefiets.daycreatures.BirdsConfig;
import com.snellefiets.daycreatures.BlueTitConfig;
import com.snellefiets.daycreatures.CrowConfig;
import com.snellefiets.daycreatures.DayCreatures;
import com.snellefiets.daycreatures.DayCreaturesConfig;
import com.snellefiets.daycreatures.DeerConfig;
import com.snellefiets.daycreatures.FoxConfig;
import com.snellefiets.daycreatures.HareConfig;
import com.snellefiets.daycreatures.HedgehogConfig;
import com.snellefiets.daycreatures.HomesConfig;
import com.snellefiets.daycreatures.MouseConfig;
import com.snellefiets.daycreatures.OtterConfig;
import com.snellefiets.daycreatures.OwlConfig;
import com.snellefiets.daycreatures.RobinConfig;
import com.snellefiets.daycreatures.WildGooseConfig;

/** The page under Mod Options, Day Creatures, Config. Every kind of animal has its own page behind it. */
public final class Settings extends SimpleGuiConfig {

    private static final boolean PAGE_PER_CATEGORY = true;

    public Settings(GuiScreen parent) throws ConfigException {
        super(
            parent,
            DayCreatures.MOD_ID,
            DayCreatures.MOD_NAME,
            PAGE_PER_CATEGORY,
            DayCreaturesConfig.class,
            HareConfig.class,
            MouseConfig.class,
            HedgehogConfig.class,
            DeerConfig.class,
            OtterConfig.class,
            FoxConfig.class,
            OwlConfig.class,
            HomesConfig.class,
            RobinConfig.class,
            BlueTitConfig.class,
            CrowConfig.class,
            WildGooseConfig.class,
            BirdsConfig.class);
    }
}
