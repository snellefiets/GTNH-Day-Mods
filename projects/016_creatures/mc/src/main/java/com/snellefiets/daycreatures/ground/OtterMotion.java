package com.snellefiets.daycreatures.ground;

import net.minecraft.core.particles.ParticleTypes;

/** How an otter turns onto its back and points its nose down or up. Client only. */
public final class OtterMotion {

    /** Half a turn takes half a second. */
    private static final float ROLL_TICKS = 10;
    /** Each tick it follows its way by this part, so that it bends instead of tipping over. */
    private static final float FOLLOWS = 0.2F;
    private static final float STEEPEST = 1.1F;
    /** Slower than this there is no way to point to, in blocks per tick. */
    private static final double STILL = 0.01;
    private static final int WAKE_TICKS = 4;

    private final EntityOtter otter;
    /** 0 on its belly, 1 on its back. */
    private float rolled;
    private float rolledBefore;
    /** Up, in radians. */
    private float pitch;
    private float pitchBefore;

    OtterMotion(EntityOtter otter) {
        this.otter = otter;
    }

    void tick() {
        GroundPose pose = otter.pose();
        rolledBefore = rolled;
        float step = pose == GroundPose.FLOAT || pose == GroundPose.FLOAT_EAT ? 1 : -1;
        rolled = Math.max(0, Math.min(1, rolled + step / ROLL_TICKS));
        double up = otter.getY() - otter.yo;
        double ahead = Math.hypot(otter.getX() - otter.xo, otter.getZ() - otter.zo);
        boolean isDiving = pose == GroundPose.DIVE && Math.abs(up) + ahead > STILL;
        float wanted = isDiving ? (float) Math.atan2(up, ahead) : 0;
        pitchBefore = pitch;
        pitch += (Math.max(-STEEPEST, Math.min(STEEPEST, wanted)) - pitch) * FOLLOWS;
        if (pose == GroundPose.SWIM && ahead > STILL && otter.tickCount % WAKE_TICKS == 0) ripple();
    }

    private void ripple() {
        double side = (otter.dice()
            .nextDouble() - 0.5) * otter.getBbWidth();
        otter.level()
            .addParticle(
                ParticleTypes.FISHING,
                otter.xo + side,
                otter.getY() + otter.getBbHeight() / 2,
                otter.zo - side,
                0,
                0.01,
                0);
    }

    /** From 0, on its belly, to 1, on its back. */
    public float rolled(float partialTicks) {
        float part = rolledBefore + (rolled - rolledBefore) * partialTicks;
        return part * part * (3 - 2 * part);
    }

    /** Up, in radians. */
    public float pitch(float partialTicks) {
        return pitchBefore + (pitch - pitchBefore) * partialTicks;
    }
}
