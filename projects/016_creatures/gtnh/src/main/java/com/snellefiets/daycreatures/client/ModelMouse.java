package com.snellefiets.daycreatures.client;

import net.minecraft.client.model.ModelRenderer;

import com.snellefiets.daycreatures.ground.GroundPose;

/** The wood mouse: a small round body, big ears, big eyes and a long bare tail. */
final class ModelMouse extends GroundModel {

    private static final Cuboid RUMP = new Cuboid(5, 5, 4).paintedAt(0, 0);
    private static final Cuboid CHEST = new Cuboid(4, 4, 4).paintedAt(40, 12);
    private static final Cuboid HEAD = new Cuboid(4, 4, 4).paintedAt(24, 0);
    private static final Cuboid SNOUT = new Cuboid(2, 2, 2).paintedAt(40, 0);
    private static final Cuboid EAR = new Cuboid(4, 2, 1).paintedAt(48, 0);
    /** Above and below the ear, which makes it round. */
    private static final Cuboid EAR_RIM = new Cuboid(2, 1, 1).paintedAt(48, 3);
    private static final Cuboid FRONT_LEG = new Cuboid(1, 3, 1).paintedAt(0, 12);
    private static final Cuboid THIGH = new Cuboid(1, 3, 3).paintedAt(4, 12);
    private static final Cuboid FOOT = new Cuboid(1, 1, 3).paintedAt(12, 12);
    private static final Cuboid TAIL = new Cuboid(1, 1, 4).paintedAt(20, 12);
    private static final Cuboid SEED = new Cuboid(3, 2, 1).paintedAt(30, 12);

    private static final float NECK_Y = -0.5F;
    private static final float NECK_Z = -4.5F;
    private static final float EAR_SPREAD = 0.3F;
    /** Ears stand a little sideways, so that they show from the side as well. */
    private static final float EAR_TURN = 0.45F;
    /** The hind legs step less far than the front legs. */
    private static final float HIND_STEP = 0.6F;
    /** Shorter than the box, so that the parts overlap where the tail bends. */
    private static final float TAIL_JOINT = 3.7F;

    /** Nods, the head itself only turns. In one part it would turn around a tilted axis. */
    private ModelRenderer neck;
    private ModelRenderer head;
    private ModelRenderer snout;
    private ModelRenderer seed;
    private final ModelRenderer[] ears = new ModelRenderer[2];
    private final ModelRenderer[] frontLegs = new ModelRenderer[2];
    private final ModelRenderer[] thighs = new ModelRenderer[2];
    private final ModelRenderer[] feet = new ModelRenderer[2];
    private final ModelRenderer[] tails = new ModelRenderer[GroundPoses.TAIL_PARTS];

    ModelMouse() {
        super(new MousePoses(), new MousePoses());
        body = joint(null, 0, 0, 1);
        box(body, RUMP, -2.5F, -3, -2);
        box(body, CHEST, -2, -2.4F, -5);
        addHead();
        for (int i = 0; i < 2; i++) addSide(i, i * 2 - 1);
        addSeed();
        addTail();
    }

    private void addHead() {
        neck = joint(body, 0, NECK_Y, NECK_Z);
        head = joint(neck, 0, 0, 0);
        box(head, HEAD, -2, -2, -3.5F);
        snout = joint(head, 0, 0.5F, -3.3F);
        box(snout, SNOUT, -1, -1, -2);
    }

    private void addSide(int i, int side) {
        ears[i] = joint(head, side * 1.6F, -1.6F, -0.4F);
        box(ears[i], EAR, -2 + side * 0.6F, -2.5F, -0.5F);
        box(ears[i], EAR_RIM, -1 + side * 0.6F, -3.5F, -0.5F);
        box(ears[i], EAR_RIM, -1 + side * 0.6F, -0.5F, -0.5F);
        frontLegs[i] = joint(body, side * 1.7F, 0.5F, -3.8F);
        box(frontLegs[i], FRONT_LEG, -0.5F, -0.5F, -0.5F);
        thighs[i] = joint(body, side * 2.4F, 0.5F, 0.3F);
        box(thighs[i], THIGH, -0.5F, -1.5F, -2);
        feet[i] = joint(thighs[i], 0, 1.5F, 0);
        box(feet[i], FOOT, -0.5F, 0, -2.5F);
    }

    /** Held by one paw, reaching over to the other one. */
    private void addSeed() {
        seed = joint(frontLegs[0], 1.7F, 2.3F, -0.8F);
        box(seed, SEED, -1.5F, -1, -0.5F);
    }

    private void addTail() {
        tail = joint(body, 0, 0.2F, 1.8F);
        tails[0] = tail;
        for (int i = 1; i < tails.length; i++) tails[i] = joint(tails[i - 1], 0, 0, TAIL_JOINT);
        for (ModelRenderer part : tails) box(part, TAIL, -0.5F, -0.5F, 0);
    }

    @Override
    void apply(GroundPoses angles, float yaw, float pitch) {
        body.rotateAngleX = -angles.body;
        neck.rotationPointY = NECK_Y + angles.duck;
        neck.rotationPointZ = NECK_Z + angles.pull;
        neck.rotateAngleX = -(angles.head - angles.body) + pitch;
        head.rotateAngleY = yaw;
        snout.rotateAngleX = angles.chew;
        for (int i = 0; i < 2; i++) applySide(angles, i, i * 2 - 1);
        applyTail(angles);
    }

    private void applySide(GroundPoses angles, int i, int side) {
        float ear = angles.ears + (i == 0 ? angles.twitch : 0);
        ears[i].rotateAngleX = -(ear - angles.head);
        ears[i].rotateAngleY = -side * EAR_TURN;
        ears[i].rotateAngleZ = side * EAR_SPREAD;
        frontLegs[i].rotateAngleX = -(angles.front + side * angles.gap - angles.body);
        float hind = angles.back - side * angles.gap * HIND_STEP;
        thighs[i].rotateAngleX = -(hind - angles.body);
        feet[i].rotateAngleX = -(angles.foot - hind);
    }

    private void applyTail(GroundPoses angles) {
        for (int i = 0; i < tails.length; i++) {
            tails[i].rotateAngleX = -(angles.tail[i] - (i == 0 ? angles.body : 0));
            tails[i].rotateAngleY = angles.curl[i];
        }
    }

    @Override
    void show(GroundPose pose) {
        seed.showModel = pose == GroundPose.GRAZE;
    }
}
