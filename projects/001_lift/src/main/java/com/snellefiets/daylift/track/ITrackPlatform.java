package com.snellefiets.daylift.track;

/** What a track has to know about a platform that hangs on it. Only on the server. */
public interface ITrackPlatform {

    /** The last stop point where it was. */
    StopPoint lastStop();

    /** Is it on its way to a button, without a rider? */
    boolean isCalled();

    boolean isCalledTo(StopPoint stopPoint);

    /** Is a player standing on it, riding or not? */
    boolean isOccupied();

    /** Something has changed next to it, maybe its rail is gone. */
    void checkRail();
}
