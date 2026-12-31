package com.snellefiets.daycreatures.client;

import net.minecraft.client.model.ModelRenderer;

import com.snellefiets.daycreatures.ground.GroundPose;

/** The hedgehog: a low back full of spines and a pointed face, or nothing but a ball of spines. */
final class ModelHedgehog extends GroundModel {

    private static final Cuboid TRUNK = new Cuboid(6, 5, 8).paintedAt(0, 0);
    private static final Cuboid SPINES = new Cuboid(6, 4, 8).paintedAt(0, 42);
    /** So far they stick out, in model pixels. */
    private static final float SPINE = 0.5F;
    private static final Cuboid FACE = new Cuboid(4, 3, 3).paintedAt(28, 0);
    private static final Cuboid SNOUT = new Cuboid(2, 2, 2).paintedAt(28, 6);
    private static final Cuboid EAR = new Cuboid(2, 2, 1).paintedAt(42, 0);
    private static final Cuboid LEG = new Cuboid(1, 2, 2).paintedAt(36, 6);
    // Together they make a round ball
    private static final Cuboid CORE = new Cuboid(7, 7, 7).paintedAt(0, 14);
    private static final Cuboid WIDE = new Cuboid(9, 5, 5).paintedAt(28, 14);
    private static final Cuboid HIGH = new Cuboid(5, 9, 5).paintedAt(0, 28);
    private static final Cuboid LONG = new Cuboid(5, 5, 9).paintedAt(20, 28);

    private ModelRenderer trunk;
    private ModelRenderer ball;
    private ModelRenderer neck;
    private ModelRenderer head;
    private ModelRenderer snout;
    private final ModelRenderer[] frontLegs = new ModelRenderer[2];
    private final ModelRenderer[] backLegs = new ModelRenderer[2];

    ModelHedgehog() {
        super(new HedgehogPoses(), new HedgehogPoses());
        body = joint(null, 0, 0, 0);
        addTrunk();
        addHead();
        for (int i = 0; i < 2; i++) addSide(i, i * 2 - 1);
        ball = joint(body, 0, 0, 0);
        box(ball, CORE, -3.5F, -3.5F, -3.5F);
        box(ball, WIDE, -4.5F, -2.5F, -2.5F);
        box(ball, HIGH, -2.5F, -4.5F, -2.5F);
        box(ball, LONG, -2.5F, -2.5F, -4.5F);
    }

    private void addTrunk() {
        trunk = joint(body, 0, 0, 0);
        box(trunk, TRUNK, -3, -3, -4);
        shell(trunk, SPINES, -3, -3, -4, SPINE);
    }

    private void addHead() {
        neck = joint(trunk, 0, 0, -3.6F);
        head = joint(neck, 0, 0, 0);
        box(head, FACE, -2, -1.4F, -3);
        snout = joint(head, 0, 0.5F, -2.6F);
        box(snout, SNOUT, -1, -0.9F, -2);
    }

    private void addSide(int i, int side) {
        ModelRenderer ear = joint(head, side * 1.7F, -1.2F, -0.9F);
        box(ear, EAR, -1, -1.4F, -0.5F);
        ear.rotateAngleY = -side * 0.5F;
        frontLegs[i] = joint(trunk, side * 2, 1.6F, -2.6F);
        box(frontLegs[i], LEG, -0.5F, 0, -1);
        backLegs[i] = joint(trunk, side * 2, 1.6F, 2.4F);
        box(backLegs[i], LEG, -0.5F, 0, -1);
    }

    @Override
    void apply(GroundPoses angles, float yaw, float pitch) {
        trunk.rotateAngleX = -angles.body;
        ball.rotateAngleX = -angles.body;
        neck.rotateAngleX = -(angles.head - angles.body) + pitch;
        head.rotateAngleY = yaw + ((HedgehogPoses) angles).sniff;
        snout.rotateAngleX = angles.chew;
        for (int i = 0; i < 2; i++) {
            float step = (i * 2 - 1) * angles.gap;
            frontLegs[i].rotateAngleX = -(angles.front + step - angles.body);
            backLegs[i].rotateAngleX = -(angles.back - step - angles.body);
        }
    }

    @Override
    void show(GroundPose pose) {
        ball.showModel = pose == GroundPose.CURL;
        trunk.showModel = !ball.showModel;
    }
}
