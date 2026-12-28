package com.snellefiets.daywaterflows.client;

import net.minecraft.client.gui.GuiScreen;

import com.gtnewhorizon.gtnhlib.config.SimpleGuiFactory;

/** Tells Forge the screen behind the "Config" button in the mod list. The name is in {@code @Mod}. */
public final class ConfigScreenFactory implements SimpleGuiFactory {

    @Override
    public Class<? extends GuiScreen> mainConfigGuiClass() {
        return ConfigScreen.class;
    }
}
