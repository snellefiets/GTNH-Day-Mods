package com.snellefiets.daylift;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;

import com.gtnewhorizons.postea.api.BlockReplacementManager;
import com.gtnewhorizons.postea.api.ItemStackReplacementManager;
import com.snellefiets.daylift.track.TrackPartType;

import cpw.mods.fml.common.registry.GameRegistry;

/**
 * Worlds that were played with 0.2.x. Back then there were separate blocks for horizontal, and the corner could also
 * sit on the inside. While loading, Postea turns them into what exists today, with the same direction.
 * <p>
 * The old blocks stay registered for this, without a recipe and hidden in NEI. Otherwise the world forgets their
 * numbers at the first save, and whatever is loaded later would be gone.
 */
final class WorldMigration {

    static final String HORIZONTAL = "horizontal_guide_rail";
    static final String HORIZONTAL_WITH_BUTTON = "horizontal_guide_rail_with_button";

    /** For a button this bit meant that it is lit, for the corner that it sits on the inside of an angle. */
    static final int TOP_BIT = 8;

    static Block horizontal;
    static Block horizontalWithButton;

    private WorldMigration() {}

    /** In preInit, like all blocks. */
    static void register() {
        horizontal = oldBlock(HORIZONTAL);
        horizontalWithButton = oldBlock(HORIZONTAL_WITH_BUTTON);
    }

    private static Block oldBlock(String name) {
        Block block = new Block(Material.rock) {};
        block.setBlockName(DayLift.MOD_ID + "." + DayLiftBlocks.GUIDE_RAIL);
        block.setBlockTextureName("stone");
        GameRegistry.registerBlock(block, name);
        return block;
    }

    /** Until the end of postInit, after that Postea accepts nothing anymore. */
    static void migrate() {
        migrate(horizontal, DayLiftBlocks.guideRail);
        migrate(horizontalWithButton, DayLiftBlocks.guideRailWithButton);
        for (int meta = 0; meta < TOP_BIT; meta++) {
            BlockReplacementManager.addSimpleReplacement(
                DayLift.MOD_ID + ":" + DayLiftBlocks.OUTER_EDGE,
                meta + TOP_BIT,
                DayLiftBlocks.innerEdge,
                meta,
                true);
        }
    }

    private static void migrate(Block oldBlock, Block rail) {
        String name = Block.blockRegistry.getNameForObject(oldBlock);
        ItemStackReplacementManager.addSimpleReplacement(name, Item.getItemFromBlock(rail), 0, true);
        for (int meta = 0; meta < 2 * TOP_BIT; meta++) {
            BlockReplacementManager.addSimpleReplacement(name, meta, rail, railMeta(meta), true);
        }
    }

    /** The metadata that a horizontal rail of back then has today. In the floor nothing has changed. */
    static int railMeta(int oldMeta) {
        int direction = oldMeta % TOP_BIT;
        return direction < TrackPartType.FLOOR ? direction + TrackPartType.HORIZONTAL : direction;
    }
}
