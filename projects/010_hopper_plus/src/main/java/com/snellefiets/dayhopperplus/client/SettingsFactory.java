package com.snellefiets.dayhopperplus.client;

import net.minecraft.client.gui.GuiScreen;

import com.gtnewhorizon.gtnhlib.config.SimpleGuiFactory;

/** Tells Forge which screen is behind the "Config" button in the mod list. Its name is given in {@code @Mod}. */
public final class SettingsFactory implements SimpleGuiFactory {

    @Override
    public Class<? extends GuiScreen> mainConfigGuiClass() {
        return Settings.class;
    }
}
