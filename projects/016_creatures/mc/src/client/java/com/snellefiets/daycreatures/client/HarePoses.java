package com.snellefiets.daycreatures.client;

/** How a hare holds its joints. */
final class HarePoses extends GroundPoses {

    /** Turns the way it has gone into the phase of its hop. */
    private static final float HOP_PACE = 0.8F;

    /** Standing with a moving nose, hopping and bounding with more speed. */
    @Override
    void stand(float age, float way, float amount) {
        float phase = way * HOP_PACE;
        float out = sin(phase);
        float flying = Math.max(0, out);
        float still = 1 - amount;
        lift = flying * 3 * amount;
        body = cos(phase) * 0.24F * amount;
        chest = -0.06F - cos(phase) * 0.08F * amount;
        stretch = flying * 2 * amount;
        head = body * 0.3F;
        front = out * 0.85F * amount;
        back = -0.2F * still + (0.05F - out * 0.95F) * amount;
        foot = -flying * 1.1F * amount;
        gap = 0.07F * amount;
        ears = 0.2F + 0.7F * amount;
        twitch = still * spike(age) * 0.3F;
        chew = still * sin(age * 1.3F) * 0.07F;
        tail(0.7F * still - (0.3F + flying * 0.4F) * amount, 0, 0);
    }

    @Override
    void graze(float age) {
        float bite = sin(age * 1.7F);
        look = 0.15F;
        body = -0.14F;
        chest = -0.22F;
        head = -0.85F + bite * 0.04F;
        duck = 1.6F;
        front = 0.45F;
        back = -0.15F;
        ears = 0.7F;
        twitch = spike(age) * 0.25F;
        chew = bite * 0.16F;
        tail(0.6F, 0, 0);
    }

    @Override
    void sit(float age) {
        body = 1.08F;
        chest = 0.04F;
        head = 0.04F;
        front = 0.12F;
        back = 1.05F;
        ears = -0.06F;
        twitch = spike(age) * 0.5F;
        chew = sin(age * 1.3F) * 0.07F;
        tail(0.25F, 0, 0);
    }

    /** Pressed flat, nothing moves but the breath. */
    @Override
    void crouch(float age) {
        look = 0;
        chest = sin(age * 0.1F) * 0.015F;
        head = -0.12F;
        duck = 1;
        front = 1.5F;
        back = 1.42F;
        ears = 1.45F;
        tail(0.3F, 0, 0);
    }

    @Override
    void leap() {
        look = 0;
        lift = 2;
        body = 0.08F;
        chest = -0.06F;
        stretch = 2;
        head = 0.05F;
        front = 1.2F;
        back = -1.15F;
        foot = -1.3F;
        gap = 0.06F;
        ears = 1.3F;
        tail(-0.7F, 0, 0);
    }

    /** A hare does not climb: like a leap, which the renderer points upwards. */
    @Override
    void climb(float way, float amount) {
        leap();
        lift = 0;
    }

    /** Still most of the time, then a short flick. */
    private static float spike(float age) {
        float wave = Math.max(0, sin(age * 0.07F) - 0.9F) * 10;
        return wave * sin(age * 1.9F);
    }
}
