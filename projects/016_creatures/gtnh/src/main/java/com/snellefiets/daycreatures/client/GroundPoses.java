package com.snellefiets.daycreatures.client;

import com.snellefiets.daycreatures.ground.GroundPose;

/**
 * The angles of all joints for one pose at one moment, in radians. Positive lifts the front of a part up, for a leg
 * that means forward. Head, ears, legs, feet and tail are measured against the floor, not against the body they hang
 * on: 0 is a level head, an upright leg or a flat foot, whatever the body does.
 */
abstract class GroundPoses {

    static final int TAIL_PARTS = 3;

    /** How far the lowest point of the animal is above the floor, in model pixels. */
    float lift;
    float body;
    /** The front half against the body. */
    float chest;
    /** How much longer the body is, in model pixels. */
    float stretch;
    float head;
    /** How far the head sinks and draws back towards the body, in model pixels. */
    float duck;
    float pull;
    /** How much of the animal's look the head follows, 0 to 1. */
    float look;
    float front;
    float back;
    float foot;
    /** How far the legs of the two sides are apart. */
    float gap;
    /** How far the ears are laid back. */
    float ears;
    /** One ear on top of that. */
    float twitch;
    /** Nose and mouth moving. */
    float chew;
    final float[] tail = new float[TAIL_PARTS];
    /** Tail to the side. */
    final float[] curl = new float[TAIL_PARTS];

    /**
     * @param age    in ticks
     * @param way    grows with the distance the animal moves
     * @param amount how fast it moves, 0 to 1
     */
    final void set(GroundPose pose, float age, float way, float amount) {
        rest();
        switch (pose) {
            case GRAZE:
                graze(age);
                break;
            case SIT:
                sit(age);
                break;
            case CROUCH:
                crouch(age);
                break;
            case LEAP:
                leap();
                break;
            case CLIMB:
                climb(way, amount);
                break;
            case STALK:
            case LISTEN:
            case POUNCE:
            case EAT:
            case SLEEP:
            case CURL:
            case NUDGE:
            case BOUND:
            case SWIM:
            case DIVE:
            case FLOAT:
            case FLOAT_EAT:
                special(pose, age, way);
                break;
            default:
                stand(age, way, amount);
        }
    }

    abstract void stand(float age, float way, float amount);

    abstract void graze(float age);

    abstract void sit(float age);

    abstract void crouch(float age);

    abstract void leap();

    abstract void climb(float way, float amount);

    /** What only some of them do. */
    void special(GroundPose pose, float age, float way) {
        stand(age, way, 0);
    }

    void rest() {
        lift = body = chest = stretch = head = duck = pull = 0;
        front = back = foot = gap = ears = twitch = chew = 0;
        look = 1;
        tail(0, 0, 0);
        curl(0, 0, 0);
    }

    final void tail(float root, float middle, float tip) {
        tail[0] = root;
        tail[1] = middle;
        tail[2] = tip;
    }

    final void curl(float root, float middle, float tip) {
        curl[0] = root;
        curl[1] = middle;
        curl[2] = tip;
    }

    /** Between these angles (0) and the others (1). */
    void mix(GroundPoses other, float part) {
        lift = between(lift, other.lift, part);
        body = between(body, other.body, part);
        chest = between(chest, other.chest, part);
        stretch = between(stretch, other.stretch, part);
        head = between(head, other.head, part);
        duck = between(duck, other.duck, part);
        pull = between(pull, other.pull, part);
        look = between(look, other.look, part);
        front = between(front, other.front, part);
        back = between(back, other.back, part);
        foot = between(foot, other.foot, part);
        gap = between(gap, other.gap, part);
        ears = between(ears, other.ears, part);
        twitch = between(twitch, other.twitch, part);
        chew = between(chew, other.chew, part);
        for (int i = 0; i < TAIL_PARTS; i++) {
            tail[i] = between(tail[i], other.tail[i], part);
            curl[i] = between(curl[i], other.curl[i], part);
        }
    }

    private static float between(float from, float to, float part) {
        return from + (to - from) * part;
    }

    static float sin(float angle) {
        return (float) Math.sin(angle);
    }

    static float cos(float angle) {
        return (float) Math.cos(angle);
    }
}
