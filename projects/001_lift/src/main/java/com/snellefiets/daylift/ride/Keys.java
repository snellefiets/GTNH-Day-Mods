package com.snellefiets.daylift.ride;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What the rider is holding down. The key they set off with is leading. A second one is queued and turns at the next
 * matching junction, after that it is leading and the old one only counts again once it is pressed anew.
 */
final class Keys {

    /** A key and where the rider was looking when they pressed it. */
    static final class Press {

        final Key key;
        final float yaw;
        /** Until then the rider had already turned along this far, see {@link Route#viewTurn(double)}. */
        private final double viewTurn;

        private Press(Key key, float yaw, double viewTurn) {
            this.key = key;
            this.yaw = yaw;
            this.viewTurn = viewTurn;
        }

        /** Where the rider is looking if they have only turned along since then. */
        float yawAt(double viewTurnThere) {
            return yaw + (float) (viewTurnThere - viewTurn);
        }
    }

    private Key forward;
    private Key side;
    /** The newest one is at the back. */
    private final List<Press> pressed = new ArrayList<>();
    private Key leading;

    /**
     * @param yaw      where the rider is looking
     * @param viewTurn they have already turned along this far
     * @return true if a key was newly pressed
     */
    boolean report(PressedKeys now, float yaw, double viewTurn) {
        Key forwardNow = Key.forward(now.forward);
        Key sideNow = Key.side(now.side);
        boolean anyNew = change(forward, forwardNow, yaw, viewTurn);
        anyNew |= change(side, sideNow, yaw, viewTurn);
        forward = forwardNow;
        side = sideNow;
        if (leading != null && !isHeld(leading)) leading = null;
        return anyNew;
    }

    private boolean change(Key oldKey, Key newKey, float yaw, double viewTurn) {
        if (oldKey == newKey) return false;
        pressed.removeIf(press -> press.key == oldKey);
        if (newKey == null) return false;
        pressed.add(new Press(newKey, yaw, viewTurn));
        return true;
    }

    private boolean isHeld(Key key) {
        return pressed.stream()
            .anyMatch(press -> press.key == key);
    }

    boolean isAnyPressed() {
        return !pressed.isEmpty();
    }

    /** From a standstill the one pressed last counts first. */
    List<Press> newestFirst() {
        List<Press> all = new ArrayList<>(pressed);
        Collections.reverse(all);
        return all;
    }

    /** Null as long as the rider is not driving with a key. */
    Key leading() {
        return leading;
    }

    void drivesWith(Key key) {
        leading = key;
    }

    Press queued() {
        for (Press press : newestFirst()) if (press.key != leading) return press;
        return null;
    }

    /** From now on the queued key is leading, and the old one does not count anymore. */
    void turnWithQueued() {
        Press next = queued();
        if (next == null) return;
        pressed.removeIf(press -> press.key == leading);
        leading = next.key;
    }

    /** What is still pressed does not count anymore. */
    void forget() {
        pressed.clear();
        leading = null;
    }

    /** There is a new rider. */
    void releaseAll() {
        forget();
        forward = null;
        side = null;
    }
}
