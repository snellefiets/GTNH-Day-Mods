package com.snellefiets.daycreatures.client;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.util.MathHelper;

/** The hare: a long lean body with high hindquarters, long ears and long hind feet. */
final class ModelHare extends GroundModel {

    private static final Cuboid RUMP = new Cuboid(6, 7, 7).paintedAt(0, 0);
    private static final Cuboid CHEST = new Cuboid(5, 6, 8).paintedAt(26, 0);
    private static final Cuboid HEAD = new Cuboid(5, 5, 5).paintedAt(0, 14);
    private static final Cuboid MUZZLE = new Cuboid(3, 3, 2).paintedAt(20, 14);
    private static final Cuboid EAR = new Cuboid(2, 8, 1).paintedAt(30, 14);
    private static final Cuboid TAIL = new Cuboid(3, 3, 3).paintedAt(36, 14);
    private static final Cuboid FRONT_LEG = new Cuboid(2, 7, 2).paintedAt(48, 14);
    private static final Cuboid THIGH = new Cuboid(2, 7, 5).paintedAt(0, 24);
    private static final Cuboid FOOT = new Cuboid(2, 2, 7).paintedAt(14, 24);

    private static final float CHEST_Z = -2;
    private static final float NECK_Y = -2;
    private static final float NECK_Z = -5;
    private static final float EAR_SPREAD = 0.16F;
    /** Upright ears stand a little sideways, so that they show from the side as well. */
    private static final float EAR_TURN = 0.45F;

    private ModelRenderer chest;
    /** Nods, the head itself only turns. In one part it would turn around a tilted axis. */
    private ModelRenderer neck;
    private ModelRenderer head;
    private ModelRenderer muzzle;
    private final ModelRenderer[] ears = new ModelRenderer[2];
    private final ModelRenderer[] frontLegs = new ModelRenderer[2];
    private final ModelRenderer[] thighs = new ModelRenderer[2];
    private final ModelRenderer[] feet = new ModelRenderer[2];

    ModelHare() {
        super(new HarePoses(), new HarePoses());
        addTrunk();
        addHead();
        for (int i = 0; i < 2; i++) addSide(i, i * 2 - 1);
    }

    private void addTrunk() {
        body = joint(null, 0, 0, 3);
        box(body, RUMP, -3, -4, -3);
        chest = joint(body, 0, -0.2F, CHEST_Z);
        box(chest, CHEST, -2.5F, -3, -6);
        tail = joint(body, 0, -2.5F, 3.5F);
        box(tail, TAIL, -1.5F, -1.5F, -0.5F);
    }

    private void addHead() {
        neck = joint(chest, 0, NECK_Y, NECK_Z);
        head = joint(neck, 0, 0, 0);
        box(head, HEAD, -2.5F, -3.5F, -4);
        muzzle = joint(head, 0, -0.5F, -3.5F);
        box(muzzle, MUZZLE, -1.5F, -1, -2.3F);
    }

    private void addSide(int i, int side) {
        ears[i] = joint(head, side * 1.3F, -3, -0.5F);
        box(ears[i], EAR, -1, -8, -0.5F);
        frontLegs[i] = joint(chest, side * 1.7F, 0.5F, -4);
        box(frontLegs[i], FRONT_LEG, -1, -0.5F, -1);
        thighs[i] = joint(body, side * 2.9F, 0.3F, 1);
        box(thighs[i], THIGH, -1, -2, -3);
        feet[i] = joint(thighs[i], 0, 5, 1);
        box(feet[i], FOOT, -1, -0.5F, -6);
    }

    @Override
    void apply(GroundPoses angles, float yaw, float pitch) {
        body.rotateAngleX = -angles.body;
        chest.rotateAngleX = -angles.chest;
        chest.rotationPointZ = CHEST_Z - angles.stretch;
        neck.rotationPointY = NECK_Y + angles.duck;
        neck.rotationPointZ = NECK_Z + angles.pull;
        neck.rotateAngleX = -(angles.head - angles.body - angles.chest) + pitch;
        head.rotateAngleY = yaw;
        muzzle.rotateAngleX = angles.chew;
        for (int i = 0; i < 2; i++) applySide(angles, i, i * 2 - 1);
        tail.rotateAngleX = -(angles.tail[0] - angles.body);
    }

    private void applySide(GroundPoses angles, int i, int side) {
        float ear = angles.ears + (i == 0 ? angles.twitch : 0);
        ears[i].rotateAngleX = -(ear - angles.head);
        // Laid back, turned ears would cross each other
        float upright = Math.max(0, MathHelper.cos(ear - angles.head));
        ears[i].rotateAngleY = -side * EAR_TURN * upright * upright;
        ears[i].rotateAngleZ = side * EAR_SPREAD;
        frontLegs[i].rotateAngleX = -(angles.front + side * angles.gap - angles.body - angles.chest);
        float hind = angles.back + side * angles.gap;
        thighs[i].rotateAngleX = -(hind - angles.body);
        feet[i].rotateAngleX = -(angles.foot - hind);
    }
}
