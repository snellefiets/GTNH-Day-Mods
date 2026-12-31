package com.snellefiets.daycreatures.client;

import com.snellefiets.daycreatures.squirrel.Pose;

/**
 * The angles of all joints for one pose at one moment, in radians. Positive lifts the front of a part up, for a leg
 * that
 * means forward.
 */
final class SquirrelPoses {

    /** How far the body is above its usual height, in model pixels. */
    float lift;
    float body;
    float head;
    /** Head to the side, on top of where the animal looks. */
    float turn;
    /** How much of the animal's look the head follows, 0 or 1. */
    float look;
    float front;
    float back;
    float foot;
    /** The left legs are ahead of the right ones by this much. */
    float gap;
    final float[] tail = new float[3];
    /** Tail to the side. */
    final float[] curl = new float[3];

    /**
     * @param age    in ticks
     * @param way    grows with the distance the animal moves
     * @param amount how fast it moves, 0 to 1
     */
    void set(Pose pose, float age, float way, float amount) {
        lift = body = head = turn = front = back = foot = gap = 0;
        look = 1;
        for (int i = 0; i < 3; i++) tail[i] = curl[i] = 0;
        switch (pose) {
            case SIT:
                sit(age, 0);
                break;
            case NIBBLE:
                sit(age, sin(age * 0.8F) * 0.06F);
                break;
            case CLIMB_UP:
            case CLIMB_DOWN:
                cling(age, way * 0.9F, amount);
                break;
            case LEAP:
                leap();
                break;
            case DIG:
                dig(age);
                break;
            case SLEEP:
                sleep(age);
                break;
            default:
                run(age, way, amount);
        }
    }

    private void sit(float age, float nibble) {
        lift = 0.05F;
        body = 0.95F;
        head = -0.85F + nibble;
        front = 0.35F + nibble * 2;
        back = -0.95F;
        tail(-1.15F, -0.95F + sin(age * 0.1F) * 0.05F, 1.25F);
    }

    private void leap() {
        look = 0;
        front = 1.35F;
        back = -1.25F;
        foot = -1.3F;
        gap = 0.1F;
        tail(0.05F, 0.05F, 0.1F);
    }

    /** Curled up, only its breath moves. */
    private void sleep(float age) {
        look = 0;
        lift = -2.4F;
        body = sin(age * 0.08F) * 0.02F;
        head = -0.35F;
        turn = 0.9F;
        front = 1.45F;
        back = 0.9F;
        foot = -0.7F;
        tail(-0.1F, 0.05F, 0);
        curl[0] = 0.8F;
        curl[1] = 1.05F;
        curl[2] = 1.05F;
    }

    /** Nose down, one paw after the other. */
    private void dig(float age) {
        look = 0;
        lift = 0.5F;
        body = -0.32F + sin(age * 0.7F) * 0.03F;
        head = -0.45F;
        front = 0.5F;
        gap = sin(age * 1.4F) * 0.35F;
        back = 0.32F;
        tail(-0.55F, -0.5F + sin(age * 0.35F) * 0.1F, 0.8F);
    }

    /** Standing with little motion, bounding with more. */
    private void run(float age, float way, float amount) {
        float s = sin(way);
        lift = Math.max(0, sin(way + 1.57F)) * 2 * amount;
        body = s * 0.2F * amount;
        head = -s * 0.16F * amount;
        front = s * 0.95F * amount;
        back = -s * 0.8F * amount;
        foot = (0.25F + s * 0.3F) * amount;
        gap = 0.12F * amount;
        float still = 1 - amount;
        tail(
            -0.15F * amount - 0.75F * still - sin(way - 0.7F) * 0.22F * amount,
            0.1F * amount - 0.6F * still - sin(way - 1.4F) * 0.28F * amount + sin(age * 0.12F) * 0.06F * still,
            0.25F * amount + 0.9F * still - sin(way - 2.1F) * 0.3F * amount);
    }

    private void cling(float age, float way, float amount) {
        float going = Math.min(1, amount * 2);
        float s = 0.35F * (1 - going) + sin(way) * going;
        look = 0;
        lift = -0.8F;
        head = 0.35F * (1 - going);
        turn = sin(age * 0.25F) * 0.5F * (1 - going);
        front = 0.5F + s * 0.6F;
        back = -0.35F - s * 0.55F;
        foot = 0.3F;
        gap = 0.2F + 0.15F * going;
        tail(0.1F + s * 0.06F, 0.12F, 0.2F + (0.55F + sin(age * 0.45F) * 0.2F) * (1 - going));
    }

    private void tail(float root, float middle, float tip) {
        tail[0] = root;
        tail[1] = middle;
        tail[2] = tip;
    }

    /** Between these angles (0) and the others (1). */
    void mix(SquirrelPoses other, float part) {
        lift += (other.lift - lift) * part;
        body += (other.body - body) * part;
        head += (other.head - head) * part;
        turn += (other.turn - turn) * part;
        look += (other.look - look) * part;
        front += (other.front - front) * part;
        back += (other.back - back) * part;
        foot += (other.foot - foot) * part;
        gap += (other.gap - gap) * part;
        for (int i = 0; i < 3; i++) {
            tail[i] += (other.tail[i] - tail[i]) * part;
            curl[i] += (other.curl[i] - curl[i]) * part;
        }
    }

    private static float sin(float angle) {
        return (float) Math.sin(angle);
    }
}
