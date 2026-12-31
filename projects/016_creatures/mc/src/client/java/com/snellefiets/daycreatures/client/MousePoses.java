package com.snellefiets.daycreatures.client;

/** How a mouse holds its joints. */
final class MousePoses extends GroundPoses {

    /** Turns the way it has gone into the phase of its steps, which are quick and small. */
    private static final float STEP_PACE = 1.7F;

    /** Sniffing while still, scurrying on diagonal pairs of legs with speed. */
    @Override
    void stand(float age, float way, float amount) {
        float phase = way * STEP_PACE;
        float still = 1 - amount;
        lift = Math.abs(cos(phase)) * 0.3F * amount;
        body = sin(phase * 2) * 0.03F * amount;
        head = -0.04F + sin(age * 0.35F) * 0.04F * still;
        gap = sin(phase) * 0.75F * amount;
        ears = 0.15F + 0.35F * amount;
        twitch = still * sin(age * 0.5F) * 0.08F;
        chew = still * sin(age * 2.1F) * 0.15F;
        tail(0.44F - 0.2F * amount, -0.28F + 0.14F * amount, -0.16F + 0.08F * amount);
        float sway = sin(phase - 1) * 0.2F * amount;
        curl(0.15F * still + sway, 0.3F * still - sway, 0.35F * still + sway * 0.5F);
    }

    /** On its haunches with a seed in the front paws. */
    @Override
    void graze(float age) {
        float bite = sin(age * 1.9F);
        look = 0;
        body = 0.85F;
        head = 0.1F + bite * 0.06F;
        front = 1.25F + bite * 0.05F;
        back = 0.65F;
        ears = 0.2F;
        chew = bite * 0.2F;
        tail(0.25F, -0.25F, 0);
        curl(0.35F, 0.5F, 0.5F);
    }

    @Override
    void sit(float age) {
        body = 1.2F;
        head = 0.25F + sin(age * 0.45F) * 0.12F;
        front = 0.45F;
        back = 0.25F;
        ears = 0.05F;
        chew = sin(age * 2.4F) * 0.22F;
        tail(0.15F, -0.15F, 0);
        curl(0.2F, 0.35F, 0.4F);
    }

    /** A small ball with the tail around it. */
    @Override
    void crouch(float age) {
        look = 0;
        body = sin(age * 0.12F) * 0.015F;
        head = -0.35F;
        duck = 0.8F;
        pull = 1.8F;
        front = 1.4F;
        back = 1.3F;
        ears = 0.75F;
        tail(0.3F, 0, 0);
        curl(1.3F, 1.7F, 0.4F);
    }

    @Override
    void leap() {
        look = 0;
        lift = 1.5F;
        body = 0.08F;
        head = 0.05F;
        front = 1.25F;
        back = -1.15F;
        foot = -1.25F;
        ears = 1;
        tail(-0.1F, 0.1F, 0.1F);
    }

    /** Seen as if it walked on the wall: legs spread, the renderer turns the whole mouse upright. */
    @Override
    void climb(float way, float amount) {
        float going = Math.min(1, amount * 2);
        float step = sin(way * STEP_PACE) * going;
        look = 0;
        head = 0.1F;
        front = 0.7F;
        back = -0.55F;
        gap = step * 0.55F + 0.2F * (1 - going);
        ears = 0.35F;
        tail(0.05F, 0, 0);
        curl(step * 0.2F, -step * 0.25F, step * 0.2F);
    }
}
