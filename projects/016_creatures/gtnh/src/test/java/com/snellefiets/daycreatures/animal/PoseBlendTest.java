package com.snellefiets.daycreatures.animal;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PoseBlendTest {

    private enum Pose {
        SIT,
        FLY
    }

    @Test
    void fadesFromOnePoseToTheNext() {
        PoseBlend<Pose> poses = new PoseBlend<>(Pose.SIT);
        poses.tick(Pose.SIT);
        assertEquals(1, poses.part(0));
        poses.tick(Pose.FLY);
        assertEquals(Pose.SIT, poses.before());
        assertEquals(Pose.FLY, poses.pose());
        assertEquals(0, poses.part(0));
        assertEquals(0.125F, poses.part(0.5F));
        for (int i = 0; i < 4; i++) poses.tick(Pose.FLY);
        assertEquals(1, poses.part(0));
        assertEquals(1, poses.part(0.9F));
    }
}
