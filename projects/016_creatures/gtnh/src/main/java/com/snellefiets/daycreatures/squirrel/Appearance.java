package com.snellefiets.daycreatures.squirrel;

import com.snellefiets.daycreatures.animal.Growing;
import com.snellefiets.daycreatures.animal.PoseBlend;

/** What a player sees of a squirrel while it changes, from one pose to the next and from one size to the next. */
public final class Appearance {

    private final EntitySquirrel animal;
    private final PoseBlend<Pose> poses = new PoseBlend<>(Pose.RUN);
    private float trunkYaw;
    private final Growing size = new Growing();

    Appearance(EntitySquirrel animal) {
        this.animal = animal;
    }

    void tick() {
        poses.tick(animal.getPose());
        if (animal.isOnBark()) trunkYaw = animal.yawToTrunk();
        size.tick(animal.scale());
    }

    public Pose pose() {
        return poses.pose();
    }

    public Pose poseBefore() {
        return poses.before();
    }

    /** From 0, still the pose before, to 1, all of the new one. */
    public float blend(float partialTicks) {
        return poses.part(partialTicks);
    }

    /** Looking at the trunk, or at the one it just let go of. */
    public float trunkYaw() {
        return trunkYaw;
    }

    /** Compared to an adult. */
    public float scale(float partialTicks) {
        return size.at(partialTicks, animal.scale());
    }
}
