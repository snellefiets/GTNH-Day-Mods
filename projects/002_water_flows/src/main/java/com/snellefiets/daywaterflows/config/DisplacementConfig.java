package com.snellefiets.daywaterflows.config;

import com.gtnewhorizon.gtnhlib.config.Config;
import com.snellefiets.daywaterflows.DayWaterFlows;

/** Category "displacement" in config/daywaterflows.cfg. */
@Config(modid = DayWaterFlows.MOD_ID, category = "displacement")
@Config.LangKeyPattern(pattern = DayWaterFlows.MENU_NAMES)
public final class DisplacementConfig {

    @Config.Comment("If a block replaces liquid, the liquid moves aside: first down, then to the sides, then up. If there is no room right around the block, the mod checks at most this many blocks further away, and as many again from the surface. 0 = only right around the block and at the surface above it.")
    @Config.DefaultInt(200)
    @Config.RangeInt(min = 0, max = 5000)
    @Config.RequiresMcRestart
    public static int searchLimit;

    @Config.Comment({ "Classes that may delete or convert liquid, one per line. What they replace does not move aside.",
        "Preset: sponges, Drain Cover and the old wash plant from GregTech, Blood Magic and Witchery (these two put it back themselves)." })
    @Config.DefaultStringList({ "openblocks.common.block.BlockSponge", "openblocks.common.item.ItemSpongeOnAStick",
        "ganymedes01.etfuturum.blocks.BlockSponge", "astrotibs.villagenames.prismarine.block.BlockSpongeVN",
        "gregtech.common.covers.CoverDrain",
        "gtPlusPlus.xmod.gregtech.common.tileentities.machines.multi.processing.MTEIndustrialWashPlantLegacy",
        "WayofTime.alchemicalWizardry.common.tileEntity.TESpectralContainer",
        "com.emoniph.witchery.brewing.BlockSlurp" })
    @Config.RequiresMcRestart
    public static String[] exceptions;

    @Config.Comment({
        "Classes that replace a full block with air but get nothing for it, one per line. What they delete moves aside. Pumps do not belong here.",
        "Preset: the miners from GregTech and the Tunnel Bore from Railcraft." })
    @Config.DefaultStringList({ "gregtech.common.misc.DrillingLogicDelegate",
        "mods.railcraft.common.carts.EntityTunnelBore" })
    @Config.RequiresMcRestart
    public static String[] onlyDisplacing;

    private DisplacementConfig() {}
}
