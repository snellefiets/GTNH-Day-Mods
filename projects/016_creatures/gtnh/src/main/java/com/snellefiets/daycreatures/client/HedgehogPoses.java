package com.snellefiets.daycreatures.client;

import com.snellefiets.daycreatures.ground.GroundPose;

/** How a hedgehog holds its joints. As a ball it has none. */
final class HedgehogPoses extends GroundPoses {

    /** Turns the way it has gone into the phase of its steps. */
    private static final float STEP_PACE = 2.2F;

    /** The nose to one side. */
    float sniff;

    @Override
    void rest() {
        super.rest();
        sniff = 0;
    }

    @Override
    void mix(GroundPoses other, float part) {
        super.mix(other, part);
        sniff += (((HedgehogPoses) other).sniff - sniff) * part;
    }

    /** Quick little steps, the nose never far from the ground. */
    @Override
    void stand(float age, float way, float amount) {
        float phase = way * STEP_PACE;
        lift = Math.abs(cos(phase)) * 0.3F * amount;
        body = sin(phase * 2) * 0.03F * amount;
        gap = sin(phase) * 0.7F * amount;
        head = -0.18F + sin(age * 0.35F) * 0.05F;
        sniff = sin(age * 0.13F) * 0.18F;
    }

    @Override
    void graze(float age) {
        look = 0.1F;
        body = -0.1F;
        head = -0.42F + sin(age * 0.9F) * 0.06F;
        sniff = sin(age * 0.21F) * 0.4F;
        chew = Math.max(0, sin(age * 1.8F)) * 0.15F;
    }

    /** Looks out of its spines and holds its nose into the wind. */
    @Override
    void sit(float age) {
        body = 0.12F;
        head = 0.22F + sin(age * 0.8F) * 0.05F;
        sniff = sin(age * 0.09F) * 0.25F;
    }

    /** Flat on its belly. */
    @Override
    void crouch(float age) {
        look = 0;
        body = sin(age * 0.07F) * 0.015F;
        head = -0.12F;
        front = 1.4F;
        back = -1.4F;
    }

    @Override
    void leap() {
        front = 0.9F;
        back = -0.9F;
        lift = 0.5F;
    }

    /** A hedgehog does not climb: like a leap, which the renderer points upwards. */
    @Override
    void climb(float way, float amount) {
        leap();
        lift = 0;
    }

    /** Only the ball breathes. */
    @Override
    void special(GroundPose pose, float age, float way) {
        if (pose == GroundPose.CURL) {
            look = 0;
            body = sin(age * 0.09F) * 0.025F;
        } else {
            stand(age, way, 0);
        }
    }
}
