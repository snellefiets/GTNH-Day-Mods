package com.snellefiets.daycreatures.client;

import com.snellefiets.daycreatures.ground.GroundPose;

/** How a deer holds its joints. Its feet are its shins: 0 stands upright. */
final class DeerPoses extends GroundPoses {

    /** Turns the way it has gone into the phase of its steps. */
    private static final float STEP_PACE = 0.55F;
    /** From this pace on it gallops instead of walking. */
    private static final float GALLOP = 0.65F;

    /** The neck against the floor: 0 is straight ahead, more points up. */
    float neck;

    @Override
    void rest() {
        super.rest();
        neck = 0;
    }

    @Override
    void mix(GroundPoses other, float part) {
        super.mix(other, part);
        neck += (((DeerPoses) other).neck - neck) * part;
    }

    @Override
    void stand(float age, float way, float amount) {
        float gallop = Math.max(0, (amount - GALLOP) / (1 - GALLOP));
        float walk = amount * (1 - gallop);
        float phase = way * STEP_PACE;
        float out = sin(phase);
        float still = 1 - amount;
        lift = Math.abs(cos(phase)) * 0.5F * walk + Math.max(0, out) * 3 * gallop;
        body = cos(phase) * 0.15F * gallop;
        chest = -cos(phase) * 0.07F * gallop;
        stretch = Math.max(0, out) * 1.5F * gallop;
        neck = 0.85F + sin(phase * 2) * 0.05F * walk - cos(phase) * 0.12F * gallop;
        head = -0.12F + sin(age * 0.07F) * 0.03F * still;
        gap = out * 0.6F * walk + 0.1F * gallop;
        front = out * 0.95F * gallop;
        back = 0.22F * still + 0.15F * walk - out * 0.95F * gallop;
        foot = -0.16F * still - 0.2F * walk - Math.max(0, out) * 0.9F * gallop;
        ears = 0.25F + 0.4F * gallop;
        twitch = still * flick(age);
        tail(0.9F * gallop, 0, 0);
    }

    /** Down to the leaves, with its forelegs apart. */
    @Override
    void graze(float age) {
        look = 0.1F;
        body = -0.16F;
        chest = -0.12F;
        neck = -1.12F + sin(age * 0.08F) * 0.04F;
        head = -1.2F;
        front = 0.12F;
        gap = 0.34F;
        back = 0.24F;
        foot = -0.16F;
        ears = 0.5F;
        twitch = flick(age);
        chew = Math.max(0, sin(age * 1.1F)) * 0.14F;
    }

    /** Head up, ears to the front. Nothing else moves. */
    @Override
    void sit(float age) {
        neck = 1.2F;
        head = 0.04F;
        back = 0.22F;
        foot = -0.16F;
        ears = -0.12F;
        twitch = flick(age) * 0.6F;
        tail(0.35F, 0, 0);
    }

    /** Lying down, its legs folded under it. */
    @Override
    void crouch(float age) {
        chest = 0.03F + sin(age * 0.06F) * 0.012F;
        neck = 0.95F;
        head = -0.08F;
        front = -1.47F;
        back = 1.4F;
        foot = -1.5F;
        ears = 0.3F;
        twitch = flick(age);
        chew = Math.max(0, sin(age * 0.5F)) * 0.1F;
    }

    @Override
    void leap() {
        look = 0;
        lift = 2;
        body = 0.12F;
        stretch = 1.5F;
        neck = 0.7F;
        front = 1.25F;
        back = -1.05F;
        foot = -1.35F;
        ears = 0.7F;
        tail(0.9F, 0, 0);
    }

    /** A deer does not climb: like a leap, which the renderer points upwards. */
    @Override
    void climb(float way, float amount) {
        leap();
        lift = 0;
    }

    @Override
    void special(GroundPose pose, float age, float way) {
        if (pose == GroundPose.BOUND) {
            leap();
            lift = 0;
        } else {
            stand(age, way, 0);
        }
    }

    /** Still most of the time, then a short flick. */
    private static float flick(float age) {
        return sin(age * 1.5F) * Math.max(0, sin(age * 0.055F) - 0.85F) * 3;
    }
}
