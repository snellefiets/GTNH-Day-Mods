package com.snellefiets.dayblocklabels.label;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;

/** Where a label may go and how it lies there. It only looks at the world and never changes it. */
final class AttachRules {

    private AttachRules() {}

    /** No label holds on air, water or grass. */
    static boolean canHold(IBlockAccess world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        return block != Blocks.piston_extension && !isLiquid(block) && !isReplaced(block, world, x, y, z);
    }

    /** Air or something every block replaces, such as tall grass. Water would wash the label away again at once. */
    static boolean isFree(IBlockAccess world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        return block.isAir(world, x, y, z) || !isLiquid(block) && block.isReplaceable(world, x, y, z);
    }

    private static boolean isLiquid(Block block) {
        return block.getMaterial()
            .isLiquid();
    }

    private static boolean isReplaced(Block block, IBlockAccess world, int x, int y, int z) {
        return block.isAir(world, x, y, z) || block.isReplaceable(world, x, y, z);
    }

    /** @return 0 to 3 for south, west, north and east */
    static int facing(float yaw) {
        return MathHelper.floor_double(yaw * 4 / 360 + 0.5) & 3;
    }

    /**
     * @param hit x, y and z where the block was clicked, relative to it
     * @return the new label in that part of the face, {@code null} if the face is too small for one
     */
    static Label labelOn(BlockFace face, int side, int facing, double... hit) {
        if (!LabelLayout.fits(face.width, face.height)) return null;
        double u = face.u(hit[0], hit[1], hit[2]);
        double v = face.v(hit[0], hit[1], hit[2]);
        return new Label(side, LabelLayout.position(face.width, face.height, u, v), facing);
    }
}
