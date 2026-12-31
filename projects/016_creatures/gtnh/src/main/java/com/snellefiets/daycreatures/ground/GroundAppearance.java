package com.snellefiets.daycreatures.ground;

import com.snellefiets.daycreatures.animal.Growing;
import com.snellefiets.daycreatures.animal.PoseBlend;

/** What a player sees of an animal of the ground while it changes. */
public final class GroundAppearance {

    private final EntityGroundAnimal animal;
    private final PoseBlend<GroundPose> poses = new PoseBlend<>(GroundPose.STAND);
    private final Growing size = new Growing();

    GroundAppearance(EntityGroundAnimal animal) {
        this.animal = animal;
    }

    void tick() {
        poses.tick(animal.getPose());
        size.tick(animal.scale());
    }

    public GroundPose pose() {
        return poses.pose();
    }

    public GroundPose poseBefore() {
        return poses.before();
    }

    /** From 0, still the pose before, to 1, all of the new one. */
    public float blend(float partialTicks) {
        return poses.part(partialTicks);
    }

    /** Compared to an adult. */
    public float scale(float partialTicks) {
        return size.at(partialTicks, animal.scale());
    }
}
