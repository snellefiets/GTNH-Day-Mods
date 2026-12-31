package com.snellefiets.daycreatures.client;

import com.snellefiets.daycreatures.ground.GroundPose;

/** How a fox holds its joints. Its feet are its shins: 0 stands upright. */
final class FoxPoses extends GroundPoses {

    /** Turns the way it has gone into the phase of its steps. */
    private static final float STEP_PACE = 0.75F;
    private static final float CREEP_PACE = 1.1F;
    /** From this pace on it gallops instead of trotting. */
    private static final float GALLOP = 0.7F;

    /** The head to one side. */
    float tilt;

    @Override
    void rest() {
        super.rest();
        tilt = 0;
    }

    @Override
    void mix(GroundPoses other, float part) {
        super.mix(other, part);
        tilt += (((FoxPoses) other).tilt - tilt) * part;
    }

    @Override
    void stand(float age, float way, float amount) {
        float gallop = Math.max(0, (amount - GALLOP) / (1 - GALLOP));
        float trot = amount * (1 - gallop);
        float phase = way * STEP_PACE;
        float out = sin(phase);
        float still = 1 - amount;
        lift = Math.abs(cos(phase)) * 0.5F * trot + Math.max(0, out) * 2 * gallop;
        body = cos(phase) * 0.13F * gallop;
        chest = -cos(phase) * 0.06F * gallop;
        stretch = Math.max(0, out) * 2 * gallop;
        head = sin(age * 0.09F) * 0.04F * still - 0.1F * gallop;
        gap = out * 0.75F * trot + 0.1F * gallop;
        front = out * 0.95F * gallop;
        back = 0.3F * still + 0.2F * trot - out * 0.95F * gallop;
        foot = -0.12F * still - 0.2F * trot - Math.max(0, out) * 0.9F * gallop;
        ears = 0.1F + 0.6F * gallop;
        twitch = still * sin(age * 0.4F) * Math.max(0, sin(age * 0.05F) - 0.8F);
        tail(0.8F * still + 0.5F * trot + 0.1F * gallop, -0.3F * still - 0.2F * trot, -0.15F);
        float sway = sin(phase * 0.5F) * 0.12F * amount + sin(age * 0.06F) * 0.08F * still;
        curl(sway, sway, sway);
    }

    /** Nose to the ground, looking for beetles and berries. */
    @Override
    void graze(float age) {
        float sniff = sin(age * 0.9F);
        look = 0.1F;
        body = -0.12F;
        chest = -0.12F;
        head = -0.95F + sniff * 0.05F;
        duck = 2.5F;
        front = 0.25F;
        back = 0.25F;
        foot = -0.1F;
        ears = 0.2F;
        chew = Math.max(0, sin(age * 1.6F)) * 0.12F;
        tail(0.75F, -0.3F, -0.15F);
        curl(sin(age * 0.05F) * 0.1F, 0, 0);
    }

    /** On its haunches with the tail around it. */
    @Override
    void sit(float age) {
        body = 0.72F;
        chest = 0.22F;
        head = sin(age * 0.07F) * 0.04F;
        front = 0.06F;
        back = 1.35F;
        foot = -1.45F;
        ears = 0.05F;
        twitch = sin(age * 1.7F) * Math.max(0, sin(age * 0.06F) - 0.85F) * 2;
        tail(0, 0, 0);
        curl(0.5F, 0.8F, 0.7F);
    }

    /** Lying on its belly, head up. */
    @Override
    void crouch(float age) {
        body = 0;
        chest = 0.05F + sin(age * 0.08F) * 0.015F;
        head = 0.02F;
        front = 1.5F;
        back = 1.35F;
        foot = -1.5F;
        ears = 0.15F;
        tail(0.42F, -0.42F, 0);
        curl(0.4F, 0.6F, 0.5F);
    }

    @Override
    void leap() {
        look = 0;
        lift = 2;
        body = 0.12F;
        stretch = 1.5F;
        head = 0.1F;
        front = 1.2F;
        back = -1;
        foot = -1.4F;
        ears = 0.7F;
        tail(0.15F, -0.1F, -0.1F);
    }

    /** A fox does not climb: like a leap, which the renderer points upwards. */
    @Override
    void climb(float way, float amount) {
        leap();
        lift = 0;
    }

    @Override
    void special(GroundPose pose, float age, float way) {
        switch (pose) {
            case STALK:
                stalk(way);
                break;
            case LISTEN:
                listen(age);
                break;
            case POUNCE:
                pounce();
                break;
            case NUDGE:
                nudge(age);
                break;
            case EAT:
                crouch(age);
                look = 0;
                head = -0.35F + sin(age * 0.8F) * 0.06F;
                chew = Math.max(0, sin(age * 1.6F)) * 0.2F;
                break;
            default:
                sleep(age);
        }
    }

    /** Low on bent legs, nose and tail in one line. */
    private void stalk(float way) {
        float step = sin(way * CREEP_PACE);
        body = -0.04F;
        chest = -0.06F;
        head = -0.12F;
        duck = 2.4F;
        gap = step * 0.35F;
        front = 0.55F;
        back = 0.62F;
        foot = -0.45F;
        ears = 0.12F;
        tail(0.2F, -0.12F, -0.05F);
        curl(step * 0.08F, step * 0.08F, 0);
    }

    /** Head to one side, ears to the front. */
    private void listen(float age) {
        body = 0.08F;
        head = -0.35F;
        front = 0.1F;
        back = 0.35F;
        foot = -0.15F;
        tilt = 0.45F * sin(age * 0.11F);
        ears = -0.25F;
        twitch = sin(age * 1.2F) * 0.08F;
        tail(0.6F, -0.3F, -0.1F);
    }

    /** Over the top and down, forelegs and nose first. */
    private void pounce() {
        look = 0;
        lift = 1;
        body = -0.75F;
        chest = -0.15F;
        head = -1.2F;
        front = 0.1F;
        back = -0.9F;
        foot = -1.6F;
        ears = 0.2F;
        tail(-0.35F, 0.2F, 0.15F);
    }

    /** One paw forward, and the nose as far away from it as possible. */
    private void nudge(float age) {
        look = 0.4F;
        body = 0.04F;
        chest = 0.05F;
        head = -0.3F;
        duck = 0.8F;
        pull = 1.8F;
        front = 0.4F;
        back = 0.45F;
        gap = 0.4F + sin(age * 0.8F) * 0.22F;
        foot = -0.2F;
        ears = 0.75F;
        tail(0.25F, -0.1F, 0.1F);
    }

    /** Curled up with the nose under its tail. */
    private void sleep(float age) {
        look = 0;
        chest = sin(age * 0.06F) * 0.02F;
        head = -0.3F;
        duck = 3;
        pull = 2;
        front = 1.5F;
        back = 1.4F;
        foot = -1.5F;
        ears = 0.6F;
        tail(0.42F, -0.42F, 0);
        curl(1.25F, 1.25F, 0.6F);
    }
}
