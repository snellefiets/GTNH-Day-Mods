package com.snellefiets.daycreatures.bird;

import com.snellefiets.daycreatures.animal.PoseBlend;

/** What only the client knows about a bird: how far it is in its movements. */
public final class BirdAppearance {

    /** As long as a hop of a small bird takes, in ticks. */
    private static final int HOP = 4;
    private static final double MOVES = 0.02;
    private static final int SILENT = -1;

    private final EntityWinged bird;
    private final PoseBlend<BirdPose> poses = new PoseBlend<>(BirdPose.SIT);
    private int hop = HOP;
    /** Since it last moved. */
    private int still;
    /** Since it took off or landed. */
    private int since;
    /** Since it began to call, negative before that. */
    private int call = SILENT;
    private boolean isScolding;

    BirdAppearance(EntityWinged bird) {
        this.bird = bird;
    }

    void tick() {
        BirdPose now = bird.getPose();
        since = now == poses.pose() ? since + 1 : 0;
        poses.tick(now);
        boolean moves = Math.hypot(bird.posX - bird.prevPosX, bird.posZ - bird.prevPosZ) > MOVES;
        if (hop < HOP) {
            hop++;
        } else if (moves && now == BirdPose.GROUND) {
            hop = 0;
        }
        still = moves ? 0 : still + 1;
        if (call != SILENT) call++;
    }

    public PoseBlend<BirdPose> poses() {
        return poses;
    }

    /** From 0, just off the ground, to 1, landed. */
    public float hop(float partialTicks) {
        return Math.min(1, (hop + partialTicks) / HOP);
    }

    /** In ticks. */
    public float still(float partialTicks) {
        return still == 0 ? 0 : still + partialTicks;
    }

    /** Now it can be heard. */
    public void beginCall() {
        call = 0;
    }

    void scold() {
        isScolding = true;
        beginCall();
    }

    /** @return has it begun to scold since the last time? */
    public boolean takeScolding() {
        boolean begins = isScolding;
        isScolding = false;
        return begins;
    }

    /** In ticks since it last began to call, negative if it never did. */
    public float call(float partialTicks) {
        return call == SILENT ? SILENT : call + partialTicks;
    }

    /** Has it changed its pose just now? */
    public boolean hasJustChanged() {
        return since == 0;
    }
}
