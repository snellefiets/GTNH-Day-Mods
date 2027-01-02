package com.snellefiets.dayblocklabels.client;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityEnderChest;
import net.minecraft.world.World;

import com.snellefiets.dayblocklabels.label.BlockFace;
import com.snellefiets.dayblocklabels.label.LabelLayout;

import cpw.mods.fml.common.Loader;

/** Is an open chest lid covering a label right now? */
final class ChestLid {

    /** The lid starts here, in pixels above the floor. Iron Chests use the same model. */
    private static final double BOTTOM_EDGE = 9;
    private static final boolean IRON_CHESTS = Loader.isModLoaded("IronChest");

    private ChestLid() {}

    /**
     * @param x block the label lies on
     * @return whether the label has to disappear
     */
    static boolean covers(World world, int x, int y, int z, int side, BlockFace face, LabelLayout layout) {
        // The bottom side never moves
        if (side == 0) return false;
        if (side != 1 && !layout.reachesAbove(BOTTOM_EDGE - face.corner[1] * 16)) return false;
        Block block = world.getBlock(x, y, z);
        return block.hasTileEntity(world.getBlockMetadata(x, y, z)) && isOpen(world.getTileEntity(x, y, z));
    }

    private static boolean isOpen(TileEntity te) {
        if (te instanceof TileEntityChest chest) {
            // Only one half of a double chest moves the lid
            return isMoving(chest) || isMoving(chest.adjacentChestXNeg) || isMoving(chest.adjacentChestZNeg);
        }
        if (te instanceof TileEntityEnderChest chest) return chest.field_145972_a > 0 || chest.field_145975_i > 0;
        return IRON_CHESTS && IronChestLid.isOpen(te);
    }

    private static boolean isMoving(TileEntityChest chest) {
        return chest != null && (chest.lidAngle > 0 || chest.prevLidAngle > 0);
    }
}
