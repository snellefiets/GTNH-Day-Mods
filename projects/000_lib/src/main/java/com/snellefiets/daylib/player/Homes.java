package com.snellefiets.daylib.player;

import java.util.ArrayList;
import java.util.List;

/** The places where one player spends their time. Where they were long enough is their home. */
public final class Homes {

    /** A place reaches this far around its middle, in blocks. */
    public static final double REACH = 32;
    public static final int MOST_PLACES = 32;
    /** Whoever has spent half an hour somewhere is at home there. */
    static final int HOME_SECONDS = 30 * 60;
    /** After this much play elsewhere a place is forgotten. */
    static final int FORGOTTEN_SECONDS = 10 * 60 * 60;

    /** The longer somebody is in a place, the less its middle moves. */
    private static final int STEADY_SECONDS = 600;
    /** Being back makes up for being away this many times as fast. */
    private static final int BACK = 20;

    public static final class Place {

        public double x;
        public double z;
        public int seconds;
        /** Seconds of play elsewhere. */
        public int away;

        public Place(double x, double z, int seconds, int away) {
            this.x = x;
            this.z = z;
            this.seconds = seconds;
            this.away = away;
        }

        double strength() {
            return seconds * (1 - away / (double) FORGOTTEN_SECONDS);
        }

        double distanceSquared(double fromX, double fromZ) {
            return (x - fromX) * (x - fromX) + (z - fromZ) * (z - fromZ);
        }
    }

    public final List<Place> places = new ArrayList<>();

    /** One more second of play, spent here. */
    public void second(double x, double z) {
        Place here = null;
        for (Place place : places) {
            if (place.distanceSquared(x, z) > REACH * REACH) continue;
            if (here == null || place.distanceSquared(x, z) < here.distanceSquared(x, z)) here = place;
        }
        if (here == null) {
            if (places.size() >= MOST_PLACES) places.remove(weakest());
            here = new Place(x, z, 0, 0);
            places.add(here);
        }
        here.seconds++;
        double part = 1.0 / Math.min(here.seconds, STEADY_SECONDS);
        here.x += (x - here.x) * part;
        here.z += (z - here.z) * part;
        here.away = Math.max(0, here.away - BACK);
        for (Place place : places) if (place != here) place.away++;
        places.removeIf(place -> place.away >= FORGOTTEN_SECONDS);
    }

    /** Adds a place somebody else has remembered. Of two places close to each other the one with more time stays. */
    void merge(Place other) {
        for (Place place : places) {
            if (place.distanceSquared(other.x, other.z) > REACH * REACH) continue;
            if (place.seconds < other.seconds) places.set(places.indexOf(place), other);
            return;
        }
        if (places.size() >= MOST_PLACES) places.remove(weakest());
        places.add(other);
    }

    private Place weakest() {
        Place weakest = places.get(0);
        for (Place place : places) if (place.strength() < weakest.strength()) weakest = place;
        return weakest;
    }

    /** @return null if there is none yet */
    public Place closestHome(double x, double z) {
        Place closest = null;
        for (Place place : places) {
            if (place.seconds < HOME_SECONDS) continue;
            if (closest == null || place.distanceSquared(x, z) < closest.distanceSquared(x, z)) closest = place;
        }
        return closest;
    }

    /** Is there a home closer than this? */
    public boolean isHomeWithin(double distance, double x, double z) {
        Place closest = closestHome(x, z);
        return closest != null && closest.distanceSquared(x, z) < distance * distance;
    }
}
