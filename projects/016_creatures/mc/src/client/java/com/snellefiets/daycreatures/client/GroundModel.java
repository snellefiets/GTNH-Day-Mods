package com.snellefiets.daycreatures.client;

import org.joml.Matrix4f;

import com.snellefiets.daycreatures.ground.EntityGroundAnimal;
import com.snellefiets.daycreatures.ground.GroundAppearance;
import com.snellefiets.daycreatures.ground.GroundPose;

/**
 * An animal of the ground out of boxes, fading between its poses and standing on the floor in each of them. The nose
 * points to -z, y goes down and 24 is the ground. Sizes and texture positions have to match
 * art/draw_ground_animals.py.
 */
abstract class GroundModel {

    private static final int TEXTURE = 64;
    static final float GROUND = 24;
    private static final float HEAD_YAW_LIMIT = 60;
    private static final float HEAD_PITCH_LIMIT = 30;
    private static final float DEGREE = (float) Math.PI / 180;

    /** All other parts hang on this one. */
    Bone body;
    /** First part of the tail. */
    Bone tail;

    private final GroundPoses now;
    private final GroundPoses before;

    GroundModel(GroundPoses now, GroundPoses before) {
        this.now = now;
        this.before = before;
    }

    /** Size of a box in pixels and where its picture starts. */
    static final class Cuboid {

        private final int width;
        private final int height;
        private final int depth;
        private int u;
        private int v;

        Cuboid(int width, int height, int depth) {
            this.width = width;
            this.height = height;
            this.depth = depth;
        }

        Cuboid paintedAt(int left, int top) {
            u = left;
            v = top;
            return this;
        }
    }

    final Bone joint(Bone parent, float x, float y, float z) {
        Bone joint = new Bone(TEXTURE, TEXTURE);
        joint.setRotationPoint(x, y, z);
        if (parent != null) parent.addChild(joint);
        return joint;
    }

    /** x, y and z are the corner of the box, seen from the joint. */
    final void box(Bone joint, Cuboid size, float x, float y, float z) {
        joint.setTextureOffset(size.u, size.v)
            .addBox(x, y, z, size.width, size.height, size.depth);
    }

    /** The same, but every side moved outwards by a part of a pixel. */
    final void shell(Bone joint, Cuboid size, float x, float y, float z, float outwards) {
        joint.setTextureOffset(size.u, size.v)
            .addBox(new float[] { x, y, z }, new int[] { size.width, size.height, size.depth }, outwards);
    }

    void draw(EntityGroundAnimal animal, Motion motion, Mesh mesh, Matrix4f place) {
        GroundAppearance appearance = animal.appearance();
        float blend = appearance.blend(motion.partialTicks);
        GroundPose pose = appearance.pose();
        now.set(pose, motion.age, motion.way, motion.pace);
        GroundPoses shown = now;
        if (blend < 1) {
            before.set(appearance.poseBefore(), motion.age, motion.way, motion.pace);
            before.mix(now, blend);
            shown = before;
        }
        show(animal, motion.partialTicks);
        hold(shown, pose, motion.headYaw, motion.pitch);
        body.addTo(mesh, place);
    }

    /** Puts every joint where the angles say and the whole animal onto the floor. */
    void hold(GroundPoses angles, GroundPose pose, float headYaw, float headPitch) {
        float yaw = clamp(headYaw, HEAD_YAW_LIMIT) * DEGREE * angles.look;
        float pitch = clamp(headPitch, HEAD_PITCH_LIMIT) * DEGREE * angles.look;
        apply(angles, yaw, pitch);
        show(pose);
        body.rotationPointY = 0;
        body.rotationPointY = height(angles);
    }

    /** Where the joint of the body belongs, so that the animal stands on the floor. The joint is at 0 for now. */
    float height(GroundPoses angles) {
        return GROUND - LowestPoint.of(body, tail) - angles.lift;
    }

    /** Yaw and pitch are how far the head follows the animal's look, in radians. */
    abstract void apply(GroundPoses angles, float yaw, float pitch);

    /** For what is only there now and then. */
    void show(EntityGroundAnimal animal) {}

    void show(EntityGroundAnimal animal, float partialTicks) {
        show(animal);
    }

    /** For what is only there in some poses. */
    void show(GroundPose pose) {}

    private static float clamp(float angle, float limit) {
        return Math.max(-limit, Math.min(limit, angle));
    }
}
