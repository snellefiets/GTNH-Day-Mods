package com.snellefiets.daycreatures.client;

import org.joml.Matrix4f;

import com.snellefiets.daycreatures.squirrel.EntitySquirrel;
import com.snellefiets.daycreatures.squirrel.Pose;

/**
 * The squirrel out of boxes, drawn at {@link SquirrelRenderer#SCALE}. The nose points to -z, y goes down and 24 is the
 * ground. Sizes and texture positions have to match art/draw_squirrel.py.
 */
final class ModelSquirrel {

    private static final int TEXTURE = 64;
    private static final float GROUND = 24;
    private static final float BODY_HEIGHT = 3;

    private final Bone body;
    /** Nods, the head itself only turns. In one part it would turn around a tilted axis. */
    private final Bone neck;
    private final Bone head;
    private final Bone nut;
    private final Bone[] frontLegs = new Bone[2];
    private final Bone[] thighs = new Bone[2];
    private final Bone[] feet = new Bone[2];
    private final Bone[] tail = new Bone[3];

    private final SquirrelPoses now = new SquirrelPoses();
    private final SquirrelPoses before = new SquirrelPoses();

    ModelSquirrel() {
        body = box(null, 0, 0, 0, GROUND - BODY_HEIGHT, 3, -3, -6, -7.5F, 6, 6, 9);
        neck = new Bone(TEXTURE, TEXTURE);
        neck.setRotationPoint(0, -4.6F, -7);
        body.addChild(neck);
        head = box(neck, 0, 15, 0, 0, 0, -2.5F, -3.5F, -4, 5, 5, 5);
        box(head, 36, 25, 0, 0, 0, -1.5F, -1, -5, 3, 2, 1);
        nut = box(head, 44, 25, 0, 1.2F, -5.4F, -1, -1, -2, 2, 2, 2);
        for (int i = 0; i < 2; i++) {
            int side = i * 2 - 1;
            box(head, 52, 25, side * 1.6F, 0, 0, -0.5F, -6.5F, -1, 1, 3, 1);
            frontLegs[i] = box(body, 28, 25, side * 2, -1, -5.6F, -1, -1, -1, 2, 5, 2);
            thighs[i] = box(body, 0, 25, side * 2.5F, -0.9F, -0.4F, -1.5F, -2.4F, -2.2F, 3, 5, 4);
            feet[i] = box(thighs[i], 14, 25, 0, 2.6F, 0.8F, -1, 0.3F, -4, 2, 1, 5);
        }
        tail[0] = box(body, 40, 15, 0, -4, 1, -1.5F, -1.5F, -1, 3, 3, 6);
        tail[1] = box(tail[0], 30, 0, 0, 0, 4.5F, -2.5F, -2, -1, 5, 4, 8);
        tail[2] = box(tail[1], 20, 15, 0, 0, 6, -2, -1.5F, -1, 4, 3, 6);
    }

    private Bone box(Bone parent, int u, int v, float jointX, float jointY, float jointZ, float x, float y, float z,
        int width, int height, int depth) {
        Bone part = new Bone(TEXTURE, TEXTURE);
        part.setTextureOffset(u, v)
            .addBox(x, y, z, width, height, depth);
        part.setRotationPoint(jointX, jointY, jointZ);
        if (parent != null) parent.addChild(part);
        return part;
    }

    void draw(EntitySquirrel squirrel, Motion motion, Mesh mesh, Matrix4f place) {
        Pose pose = squirrel.appearance()
            .pose();
        float blend = squirrel.appearance()
            .blend(motion.partialTicks);
        now.set(pose, motion.age, motion.way, motion.pace);
        if (blend < 1) {
            before.set(
                squirrel.appearance()
                    .poseBefore(),
                motion.age,
                motion.way,
                motion.pace);
            before.mix(now, blend);
        }
        apply(blend < 1 ? before : now, motion.headYaw, motion.pitch);
        nut.showModel = pose == Pose.NIBBLE;
        body.addTo(mesh, place);
    }

    private void apply(SquirrelPoses pose, float headYaw, float headPitch) {
        float degree = (float) Math.PI / 180;
        body.rotationPointY = GROUND - BODY_HEIGHT - pose.lift;
        body.rotateAngleX = -pose.body;
        neck.rotateAngleX = -pose.head + Math.max(-40, Math.min(40, headPitch)) * degree * pose.look;
        head.rotateAngleY = pose.turn + Math.max(-75, Math.min(75, headYaw)) * degree * pose.look;
        for (int i = 0; i < 2; i++) {
            float gap = (i * 2 - 1) * pose.gap;
            frontLegs[i].rotateAngleX = -(pose.front + gap);
            thighs[i].rotateAngleX = -(pose.back + gap);
            feet[i].rotateAngleX = -pose.foot;
        }
        for (int i = 0; i < 3; i++) {
            tail[i].rotateAngleX = -pose.tail[i];
            tail[i].rotateAngleY = pose.curl[i];
        }
    }
}
