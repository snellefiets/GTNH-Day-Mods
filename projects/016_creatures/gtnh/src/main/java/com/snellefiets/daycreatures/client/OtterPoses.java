package com.snellefiets.daycreatures.client;

import com.snellefiets.daycreatures.ground.GroundPose;

/**
 * How an otter holds its joints. In the water everything is measured against its own body, which the model turns onto
 * its back.
 */
final class OtterPoses extends GroundPoses {

    /** Turns the way it has gone into the phase of its steps. */
    private static final float STEP_PACE = 1.1F;
    private static final float PADDLES = 0.35F;
    /** An upright leg points to the ground, this one straight to the back. */
    private static final float TO_THE_BACK = -1.45F;

    /** 0 on the ground, 1 carried by the water. */
    float afloat;
    /** The whole body to one side, rump and chest against each other. */
    float sway;
    /** Rolls a little from side to side. */
    float rock;
    /** The arms over the chest. */
    float folded;

    @Override
    void rest() {
        super.rest();
        afloat = sway = rock = folded = 0;
    }

    @Override
    void mix(GroundPoses other, float part) {
        super.mix(other, part);
        OtterPoses to = (OtterPoses) other;
        afloat += (to.afloat - afloat) * part;
        sway += (to.sway - sway) * part;
        rock += (to.rock - rock) * part;
        folded += (to.folded - folded) * part;
    }

    /** With its back arched. When it runs the arch opens and closes. */
    @Override
    void stand(float age, float way, float amount) {
        float phase = way * STEP_PACE;
        float still = 1 - amount;
        float arch = 0.22F + sin(phase) * 0.12F * amount;
        body = arch;
        chest = -2 * arch;
        head = sin(age * 0.09F) * 0.05F * still;
        gap = sin(phase) * 0.7F * amount;
        foot = 0;
        tail(-0.35F, 0.25F, 0.15F);
        curl(sin(age * 0.05F) * 0.1F * still, sin(phase) * 0.15F * amount, 0.1F);
    }

    /** Sniffs at the ground. */
    @Override
    void graze(float age) {
        body = 0.1F;
        chest = -0.2F;
        head = -0.7F + sin(age * 0.9F) * 0.05F;
        duck = 1.2F;
        front = 0.3F;
        chew = Math.max(0, sin(age * 1.6F)) * 0.12F;
        tail(-0.3F, 0.2F, 0.1F);
    }

    /** Upright on its hind feet and its tail, paws on its chest. */
    @Override
    void sit(float age) {
        body = 1.05F;
        chest = 0.2F;
        head = 0.05F + sin(age * 0.07F) * 0.04F;
        front = 0.75F;
        back = 0.7F;
        foot = 0;
        tail(-0.1F, 0.1F, 0);
        curl(0.25F, 0.3F, 0.2F);
    }

    /** Flat on its belly. */
    @Override
    void crouch(float age) {
        look = 0.3F;
        chest = 0.03F + sin(age * 0.08F) * 0.02F;
        head = -0.05F;
        duck = 0.6F;
        front = 1.4F;
        back = 1.2F;
        foot = 0;
        tail(-0.1F, 0.05F, 0);
        curl(0.35F, 0.4F, 0.3F);
    }

    @Override
    void leap() {
        look = 0;
        lift = 1;
        stretch = 0;
        head = 0.05F;
        front = 1.2F;
        back = -1.1F;
        foot = -1.4F;
        tail(0.1F, -0.05F, 0);
    }

    /** An otter does not climb: like a leap, which the renderer points upwards. */
    @Override
    void climb(float way, float amount) {
        leap();
        lift = 0;
    }

    @Override
    void special(GroundPose pose, float age, float way) {
        afloat = 1;
        switch (pose) {
            case SWIM:
                swim(age);
                break;
            case DIVE:
                dive(age);
                break;
            case FLOAT:
                floatOnBack(age);
                break;
            case FLOAT_EAT:
                floatOnBack(age);
                eat(age);
                break;
            default:
                stand(age, way, 0);
                afloat = 0;
        }
    }

    /** Head up, the legs paddle under water, the tail steers. */
    private void swim(float age) {
        float stroke = age * PADDLES;
        lift = -1.2F + sin(age * 0.11F) * 0.25F;
        body = 0.05F;
        chest = 0.08F;
        head = 0.16F;
        front = 0.2F;
        back = -0.8F;
        foot = -1.1F;
        gap = sin(stroke) * 0.55F;
        sway = sin(stroke * 0.5F) * 0.05F;
        tail(0.02F, 0.02F, 0.02F);
        curl(sin(stroke * 0.5F - 0.8F) * 0.2F, sin(stroke * 0.5F - 1.6F) * 0.25F, sin(stroke * 0.5F - 2.4F) * 0.3F);
    }

    /** Legs laid back, the whole body snakes through the water. */
    private void dive(float age) {
        float wave = age * 0.45F;
        look = 0;
        body = sin(wave) * 0.12F;
        chest = -sin(wave + 0.6F) * 0.14F;
        front = TO_THE_BACK;
        back = TO_THE_BACK + sin(wave) * 0.15F;
        foot = TO_THE_BACK;
        tail(sin(wave - 0.8F) * 0.25F, sin(wave - 1.6F) * 0.3F, sin(wave - 2.4F) * 0.3F);
    }

    /** Paws on its chest, head and hind feet out of the water. The angles are those of an otter on its belly. */
    private void floatOnBack(float age) {
        look = 0;
        lift = sin(age * 0.07F) * 0.3F;
        rock = sin(age * 0.045F) * 0.07F;
        chest = -0.08F;
        head = -0.3F;
        front = 0.7F;
        folded = 0.35F;
        back = -1.1F + sin(age * 0.05F) * 0.08F;
        foot = -0.35F;
        tail(-0.12F, -0.05F, 0);
        curl(sin(age * 0.05F) * 0.2F, sin(age * 0.05F - 0.7F) * 0.25F, sin(age * 0.05F - 1.4F) * 0.25F);
    }

    private void eat(float age) {
        head = -0.6F + sin(age * 0.7F) * 0.08F;
        front = 1.05F + sin(age * 0.7F) * 0.1F;
        chew = Math.max(0, sin(age * 1.5F)) * 0.2F;
    }
}
