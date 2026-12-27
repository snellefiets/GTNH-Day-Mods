package com.snellefiets.daylift.track;

import java.util.function.Predicate;

/** Where a track ends when you follow it from a part in one direction. Works without a world. */
public final class TrackEnd {

    public enum Kind {
        /** Here it can go on. */
        OPEN,
        /** Nobody knows how it goes on there, or it is too long to find out. */
        NOT_LOADED,
        /** It leads back to where it began. */
        LOOP
    }

    public final Kind kind;
    /** The last part. */
    public final BlockPos pos;
    /** The end of it that leads on. */
    public final RailEnd end;

    private TrackEnd(Kind kind, BlockPos pos, RailEnd end) {
        this.kind = kind;
        this.pos = pos;
        this.end = end;
    }

    public static TrackEnd find(BlockPos start, RailEnd towards, Track.Source source, Predicate<BlockPos> isLoaded) {
        BlockPos pos = start;
        RailEnd end = towards;
        for (int i = 0; i < Track.MAX_LENGTH; i++) {
            BlockPos next = pos.plus(end.direction);
            if (!isLoaded.test(next)) return new TrackEnd(Kind.NOT_LOADED, pos, end);
            TrackPart part = source.partAt(next);
            if (part == null || !part.hasEnd(end.counterpart())) return new TrackEnd(Kind.OPEN, pos, end);
            pos = next;
            end = part.otherEnd(end.counterpart());
            if (pos.equals(start) && end.equals(towards)) return new TrackEnd(Kind.LOOP, pos, end);
        }
        return new TrackEnd(Kind.NOT_LOADED, pos, end);
    }
}
