package com.snellefiets.daycraftingstation.client.questbook;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.IIcon;

import betterquesting.api.storage.BQ_Settings;
import betterquesting.api2.client.gui.themes.gui_args.GArgsNone;
import betterquesting.api2.client.gui.themes.presets.PresetGUIs;
import betterquesting.client.gui2.GuiHome;
import betterquesting.client.gui2.GuiQuestLines;
import betterquesting.client.themes.ThemeRegistry;
import drethic.questbook.item.QBItems;

/** What this mod needs from BetterQuesting. */
final class QuestBook {

    private QuestBook() {}

    /** The page that its key opens too. With the settings of the pack it is the one that was open last. */
    static GuiScreen currentPage() {
        if (BQ_Settings.useBookmark && GuiHome.bookmark != null) return GuiHome.bookmark;
        GuiScreen home = ThemeRegistry.INSTANCE.getGui(PresetGUIs.HOME, GArgsNone.NONE);
        return BQ_Settings.useBookmark && BQ_Settings.skipHome ? new GuiQuestLines(home) : home;
    }

    /** Only the picture. As an item it would have a shimmer over it. */
    static IIcon picture() {
        return QBItems.ItemQuestBook.getIconFromDamage(0);
    }
}
