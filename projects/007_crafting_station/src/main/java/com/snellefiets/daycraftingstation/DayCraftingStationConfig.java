package com.snellefiets.daycraftingstation;

import com.gtnewhorizon.gtnhlib.config.Config;
import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;

/** Values from config/daycraftingstation.cfg, one class per section. */
public final class DayCraftingStationConfig {

    private DayCraftingStationConfig() {}

    static void register() throws ConfigException {
        ConfigurationManager.registerConfig(Storage.class);
    }

    @Config(modid = DayCraftingStation.MOD_ID, category = "lager")
    public static final class Storage {

        @Config.Name("immer")
        @Config.Comment({ "These blocks always count as storage at the Crafting Station.",
            "One block per line, for example minecraft:hopper. The metadata may follow, for GregTech machines that is",
            "their ID, for example gregtech:gt.blockmachines:9235. Without a number the line applies to all of them." })
        // Chests and shelves that only accept one type of item
        @Config.DefaultStringList({ "BiblioCraft:Bibliotheca", "BiblioCraft:BookcaseFilled",
            "BiblioWoodsBoP:BiblioWoodBookcase", "BiblioWoodsForestry:BiblioWoodFstBookcase",
            "BiblioWoodsForestry:BiblioWoodFstBookcase2", "BiblioWoodsNatura:BiblioWoodBookcase",
            "Forestry:apicultureChest", "Forestry:arboriculture", "Forestry:lepidopterology",
            "TConstruct:CraftingSlab:6", "TConstruct:ToolStationBlock:6", "witchery:poppetshelf" })
        public static String[] always;

        @Config.Name("nie")
        @Config.Comment("These blocks never count as storage. Same format as immer. If a block is in both lists, nie wins.")
        // Machines whose slots behave like those of a chest
        @Config.DefaultStringList({ "minecraft:hopper", "minecraft:dispenser", "minecraft:dropper",
            "ae2fc:fluid_interface", "ae2fc:ingredient_buffer", "ae2fc:large_ingredient_buffer",
            "appliedenergistics2:tile.BlockInterface", "Automagy:blockGolemWorkbench",
            "BuildCraft|Builders:fillerBlock", "BuildCraft|Silicon:laserTableBlock", "ExtraUtilities:trashcan",
            "gadomancy:BlockArcaneDropper", "LogisticsPipes:logisticsSolidBlock",
            "neenergistics:tile.pattern_interface", "OpenBlocks:blockPlacer", "OpenBlocks:itemDropper",
            "openmodularturrets:baseTierWood", "ProjRed|Expansion:projectred.expansion.machine2",
            "Railcraft:machine.gamma", "StevesCarts:BlockCargoManager", "TConstruct:HeldItemBlock",
            "TMechworks:RedstoneMachine" })
        public static String[] never;

        private Storage() {}
    }
}
