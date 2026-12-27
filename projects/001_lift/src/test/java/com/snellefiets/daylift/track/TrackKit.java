package com.snellefiets.daylift.track;

import java.util.HashMap;
import java.util.Map;

import net.minecraftforge.common.util.ForgeDirection;

/** A small track for tests, without a world. */
public final class TrackKit implements Track.Source {

    private final Map<BlockPos, TrackPart> parts = new HashMap<>();

    @Override
    public TrackPart partAt(BlockPos pos) {
        return parts.get(pos);
    }

    public TrackKit part(TrackPartType type, int x, int y, int z, ForgeDirection face, ForgeDirection runDirection,
        boolean hasButton) {
        int meta = type.metaWithEnd(new RailEnd(face, runDirection));
        if (meta < 0) throw new IllegalArgumentException(type + " " + face + " " + runDirection);
        parts.put(new BlockPos(x, y, z), new TrackPart(type, meta, hasButton));
        return this;
    }

    public TrackKit rail(int x, int y, int z, ForgeDirection face, ForgeDirection runDirection) {
        return part(TrackPartType.RAIL, x, y, z, face, runDirection, false);
    }

    public TrackKit button(int x, int y, int z, ForgeDirection face, ForgeDirection runDirection) {
        return part(TrackPartType.RAIL, x, y, z, face, runDirection, true);
    }

    public TrackKit junction(int x, int y, int z, ForgeDirection face) {
        ForgeDirection runDirection = face == ForgeDirection.UP ? ForgeDirection.NORTH : ForgeDirection.UP;
        return part(TrackPartType.JUNCTION, x, y, z, face, runDirection, false);
    }

    /** Around the outside of the edge between these two faces. */
    public TrackKit outer(int x, int y, int z, ForgeDirection a, ForgeDirection b) {
        return part(TrackPartType.OUTER_EDGE, x, y, z, a, b.getOpposite(), false);
    }

    /** In the angle between these two faces. */
    public TrackKit inner(int x, int y, int z, ForgeDirection a, ForgeDirection b) {
        return part(TrackPartType.INNER_EDGE, x, y, z, a, b, false);
    }

    /** Several straight rails in a row, the first one exactly here. */
    public TrackKit row(int x, int y, int z, ForgeDirection face, ForgeDirection runDirection, int count) {
        for (int i = 0; i < count; i++) {
            rail(
                x + i * runDirection.offsetX,
                y + i * runDirection.offsetY,
                z + i * runDirection.offsetZ,
                face,
                runDirection);
        }
        return this;
    }

    public TrackKit without(int x, int y, int z) {
        parts.remove(new BlockPos(x, y, z));
        return this;
    }

    public int count() {
        return parts.size();
    }

    public Track trackAt(int x, int y, int z) {
        return Track.find(new BlockPos(x, y, z), this);
    }

    public static StopPoint stopPoint(int x, int y, int z, ForgeDirection face) {
        return new StopPoint(new BlockPos(x, y, z), face);
    }
}
