package com.snellefiets.daylift.rail;

import java.util.function.Predicate;

import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.snellefiets.daylift.track.BlockPos;
import com.snellefiets.daylift.track.Chunks;
import com.snellefiets.daylift.track.DirectionChoice;
import com.snellefiets.daylift.track.RailEnd;
import com.snellefiets.daylift.track.TrackPartType;
import com.snellefiets.daylift.track.WorldView;

/**
 * Leads the track around an edge on the outside or through an angle on the inside. It connects exactly two rails and
 * aligns itself with them.
 */
public class BlockEdge extends BlockTrackPart {

    /** Picture on both sides if it leads from wall to wall. */
    private final String wallToWall;

    /** @param wallToFloor picture on both sides if it leads from the wall into the floor */
    public BlockEdge(TrackPartType type, String name, String wallToWall, String wallToFloor) {
        super(type, name, wallToFloor);
        this.wallToWall = wallToWall;
    }

    @Override
    String front(int meta) {
        return type.hasFace(meta, ForgeDirection.UP) ? super.front(meta) : wallToWall;
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        super.onNeighborBlockChange(world, x, y, z, neighbor);
        if (world.isRemote) return;
        BlockPos pos = new BlockPos(x, y, z);
        int currentMeta = world.getBlockMetadata(x, y, z);
        Predicate<RailEnd> runsHere = end -> WorldView.isConnected(world, pos, end);
        int newMeta = DirectionChoice.whenNeighborChanged(type, runsHere, currentMeta);
        // What is not loaded next door could be attached. Then it rather stays as it is
        if (newMeta != currentMeta && areNeighborsLoaded(world, pos, currentMeta)) setMeta(world, pos, newMeta);
    }

    private boolean areNeighborsLoaded(World world, BlockPos pos, int meta) {
        return type.ends(meta)
            .stream()
            .allMatch(end -> Chunks.isLoaded(world, pos.plus(end.direction)));
    }
}
