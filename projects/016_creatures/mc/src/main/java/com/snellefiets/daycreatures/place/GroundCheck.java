package com.snellefiets.daycreatures.place;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;

import com.snellefiets.daycreatures.tree.BlockKinds;
import com.snellefiets.daycreatures.tree.BlockLook;
import com.snellefiets.daycreatures.tree.BlockLook.Kind;
import com.snellefiets.daycreatures.tree.WorldLook;

/** Cuts a path off before it leads into a house, into danger or into a pit. */
public final class GroundCheck {

    private GroundCheck() {}

    /**
     * Shortens the path to its good part. An animal that is already under a roof, in the water or in the mud may find
     * its way out.
     */
    public static void cut(Level world, BlockLook look, Path path) {
        boolean inside = true;
        boolean sinking = true;
        for (int i = 0; i < path.getNodeCount(); i++) {
            Node point = path.getNode(i);
            boolean covered = Shelter.covered(look, point.x, point.y, point.z);
            inside &= covered;
            boolean swallowed = isSwallowed(look, point);
            sinking &= swallowed;
            boolean isBad = covered && !inside || swallowed && !sinking || dangerous(world, point.x, point.y, point.z);
            if (i > 0 && (isBad || jumpsIntoPit(look, path.getNode(i - 1), point))) {
                path.truncateNodes(i);
                return;
            }
        }
    }

    /** One block down is fine, it can get up there again. */
    private static boolean jumpsIntoPit(BlockLook look, Node from, Node to) {
        return from.y - to.y > 1 && Pit.isTrap(look, to.x, to.y, to.z);
    }

    /** Neither into water nor into powder snow. */
    private static boolean isSwallowed(BlockLook look, Node point) {
        Kind there = look.kind(point.x, point.y, point.z);
        Kind below = look.kind(point.x, point.y - 1, point.z);
        return there.swallows() || below.swallows();
    }

    static boolean dangerous(Level world, int x, int y, int z) {
        if (BlockKinds.isAvoided(block(world, x, y, z)) || BlockKinds.isAvoided(block(world, x, y - 1, z))) return true;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (BlockKinds.hurts(block(world, x + dx, y, z + dz))) return true;
            }
        }
        return false;
    }

    private static BlockState block(Level world, int x, int y, int z) {
        return WorldLook.blockAt(world, new BlockPos(x, y, z));
    }
}
