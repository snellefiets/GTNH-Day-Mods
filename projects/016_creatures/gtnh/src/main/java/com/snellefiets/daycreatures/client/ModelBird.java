package com.snellefiets.daycreatures.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

import com.snellefiets.daycreatures.bird.BirdAppearance;
import com.snellefiets.daycreatures.bird.EntityOwl;
import com.snellefiets.daycreatures.bird.EntityWinged;

/**
 * A bird out of boxes, all kinds the same way. The nose points to -z, y goes down and 24 is the ground. Where the
 * pictures start has to match art/draw_birds.py.
 */
final class ModelBird extends ModelBase {

    // Where the pictures start
    private static final int[] BODY_AT = { 0, 0 };
    private static final int[] HEAD_AT = { 0, 20 };
    private static final int[] NECK_AT = { 18, 20 };
    private static final int[] BEAK_AT = { 42, 20 };
    private static final int[] TAIL_AT = { 40, 28 };
    private static final int[] LEG_AT = { 54, 20 };
    private static final int[] TOES_AT = { 40, 42 };
    private static final int[] FOLDED_AT = { 36, 0 };
    private static final int[] INNER_AT = { 0, 32 };
    private static final int[] OUTER_AT = { 0, 42 };
    private static final int[] FINGER_AT = { 40, 38 };
    private static final int[] MOUSE_AT = { 0, 54 };
    private static final int[] MOUSE_TAIL_AT = { 14, 54 };

    private static final float GROUND = 24;
    private static final int[] NECK = { 3, 3, 8 };
    private static final int[] TOES = { 1, 1, 2 };
    private static final int[] MOUSE = { 2, 2, 4 };
    private static final int[] MOUSE_TAIL = { 1, 1, 3 };
    private static final int FINGERS = 3;
    private static final int LONGEST_FINGER = 5;
    /** Wings and folded wings point a little backwards, in radians. */
    private static final float SWEEP = 0.08F;
    private static final float HAND_SWEEP = 0.22F;
    private static final float FOLDED = 0.06F;

    private final BirdShape shape;
    private final ModelRenderer body;
    private final ModelRenderer neck;
    /** Nods, turns and tilts the head, one after the other. In one part it would do so around tilted axes. */
    private final ModelRenderer nod;
    private final ModelRenderer turn;
    private final ModelRenderer head;
    private final ModelRenderer tail;
    private final ModelRenderer[] folded = new ModelRenderer[2];
    private final ModelRenderer[] shoulders = new ModelRenderer[2];
    private final ModelRenderer[] hands = new ModelRenderer[2];
    private final ModelRenderer[] legs = new ModelRenderer[2];
    /** In the claws of an owl. */
    private final ModelRenderer mouse;

    private final BirdPoses now;
    private final BirdPoses before;

    ModelBird(BirdShape shape) {
        this.shape = shape;
        now = new BirdPoses(shape);
        before = new BirdPoses(shape);
        textureWidth = 64;
        textureHeight = 64;

        int[] size = shape.body;
        boolean hasNeck = shape == BirdShape.WILD_GOOSE;
        body = joint(null, 0, GROUND - shape.hip(), 0);
        box(body, BODY_AT, size, -size[0] / 2F, -size[1] / 2F, -size[2] * 0.45F);
        neck = joint(body, 0, (hasNeck ? 1.5F : 0.5F) - size[1] / 2F, (hasNeck ? 0.5F : 1) - size[2] * 0.45F);
        if (hasNeck) box(neck, NECK_AT, NECK, -1.5F, -1.5F, 1 - NECK[2]);
        nod = joint(neck, 0, 0, hasNeck ? 1.5F - NECK[2] : 0);
        turn = joint(nod, 0, 0, 0);
        head = joint(turn, 0, 0, 0);
        addHead(hasNeck);
        tail = joint(body, 0, 1.2F - size[1] / 2F, size[2] * 0.5F);
        box(tail, TAIL_AT, shape.tail, -shape.tail[0] / 2F, -0.5F, 0);
        for (int i = 0; i < 2; i++) {
            addWing(i, i * 2 - 1);
            addLeg(i, i * 2 - 1);
        }
        mouse = joint(null, 0, GROUND - legLength(), 0);
        if (shape == BirdShape.OWL) addMouse();
    }

    private void addMouse() {
        float claws = legLength() - MOUSE[1];
        box(mouse, MOUSE_AT, MOUSE, -MOUSE[0] / 2F, claws, -1.5F - MOUSE[2] / 2F);
        box(mouse, MOUSE_TAIL_AT, MOUSE_TAIL, -0.5F, claws + 1, MOUSE[2] / 2F - 1.5F);
    }

    private void addHead(boolean hasNeck) {
        int[] size = shape.head;
        int[] beak = shape.beak;
        float low = hasNeck ? -size[1] / 2F : -1;
        box(head, HEAD_AT, size, -size[0] / 2F, -low - size[1], -size[2] * 0.6F);
        float mouth = low + (size[1] > 4 ? 1 : 0.8F);
        box(head, BEAK_AT, beak, -beak[0] / 2F, -mouth - beak[1], -size[2] * 0.6F - beak[2]);
    }

    private void addWing(int i, int side) {
        int[] trunk = shape.body;
        if (shape.foldedWing != null) {
            int[] size = shape.foldedWing;
            folded[i] = joint(body, side * trunk[0] / 2F, 0.2F - trunk[1] / 2F, -trunk[2] * 0.32F);
            folded[i].rotateAngleX = -FOLDED;
            folded[i].rotateAngleY = -side * FOLDED;
            box(folded[i], FOLDED_AT, size, side > 0 ? -0.2F : 0.2F - size[0], 0, 0);
        }
        int[] inner = shape.innerWing;
        int[] outer = shape.outerWing;
        shoulders[i] = joint(body, side * (trunk[0] / 2F - 0.5F), 1 - trunk[1] / 2F, -trunk[2] * 0.3F);
        shoulders[i].rotateAngleY = -side * SWEEP;
        box(shoulders[i], INNER_AT, inner, side > 0 ? 0 : -inner[0], -0.5F, 0);
        hands[i] = joint(shoulders[i], side * inner[0], 0, 0);
        hands[i].rotateAngleY = -side * HAND_SWEEP;
        box(hands[i], OUTER_AT, outer, side > 0 ? 0 : -outer[0], -0.5F, 0);
        if (shape == BirdShape.CROW) addFingers(hands[i], side);
    }

    /** A crow spreads the ends of its wings. */
    private void addFingers(ModelRenderer hand, int side) {
        for (int i = 0; i < FINGERS; i++) {
            int[] size = { LONGEST_FINGER - i, 1, 1 };
            ModelRenderer finger = joint(hand, side * 3.5F, 0, 0.6F + i * 2);
            finger.rotateAngleY = -side * (i - 0.5F) * 0.16F;
            box(finger, FINGER_AT, size, side > 0 ? 0 : -size[0], -0.5F, 0);
        }
    }

    private void addLeg(int i, int side) {
        float length = legLength();
        int[] size = { 1, shape.leg, 1 };
        legs[i] = joint(null, side * shape.body[0] * 0.24F, GROUND - length, 0);
        box(legs[i], LEG_AT, size, -0.5F, length - size[1], -0.5F);
        box(legs[i], TOES_AT, TOES, -0.5F, length - TOES[1], -0.5F - TOES[2]);
    }

    private float legLength() {
        return shape.hip() - shape.body[1] * 0.25F;
    }

    private ModelRenderer joint(ModelRenderer parent, float x, float y, float z) {
        ModelRenderer joint = new ModelRenderer(this);
        joint.setRotationPoint(x, y, z);
        if (parent != null) parent.addChild(joint);
        return joint;
    }

    /** @param picture where it starts */
    private void box(ModelRenderer joint, int[] picture, int[] size, float x, float y, float z) {
        joint.setTextureOffset(picture[0], picture[1])
            .addBox(x, y, z, size[0], size[1], size[2]);
    }

    @Override
    public void render(Entity entity, float way, float amount, float age, float headYaw, float headPitch, float scale) {
        EntityWinged bird = (EntityWinged) entity;
        BirdAppearance appearance = bird.appearance();
        float partialTicks = age - bird.ticksExisted;
        float blend = appearance.poses()
            .part(partialTicks);
        float pitch = bird.prevRotationPitch + (bird.rotationPitch - bird.prevRotationPitch) * partialTicks;
        BirdPoses.Moment moment = new BirdPoses.Moment(bird, partialTicks, way, new float[] { headYaw, pitch });
        mouse.showModel = bird instanceof EntityOwl && ((EntityOwl) bird).carriesMouse();
        now.set(
            appearance.poses()
                .pose(),
            moment);
        if (blend < 1) {
            before.set(
                appearance.poses()
                    .before(),
                moment);
            now.mixWith(before, blend);
        }
        draw(now, scale);
    }

    void draw(BirdPoses pose, float scale) {
        hold(pose);
        for (ModelRenderer leg : legs) leg.render(scale);
        mouse.render(scale);
        body.render(scale);
    }

    /** Puts every part where it belongs. */
    void hold(BirdPoses pose) {
        body.rotationPointY = GROUND - shape.hip() - pose.lift;
        body.rotateAngleX = -pose.body;
        neck.rotateAngleX = -pose.neck;
        nod.rotationPointY = pose.duck;
        nod.rotateAngleX = -pose.head;
        turn.rotateAngleY = -pose.look;
        head.rotateAngleZ = -pose.tilt;
        tail.rotateAngleX = pose.tail + shape.tailUp;
        for (int i = 0; i < 2; i++) {
            int side = i * 2 - 1;
            if (folded[i] != null) folded[i].showModel = !pose.isSpread;
            shoulders[i].showModel = pose.isSpread;
            shoulders[i].rotateAngleZ = -side * pose.flap;
            hands[i].rotateAngleZ = -side * pose.tip;
            legs[i].rotationPointY = GROUND - legLength() - pose.lift;
            legs[i].rotateAngleX = -(pose.legs + side * pose.gap);
        }
        mouse.rotationPointY = GROUND - legLength() - pose.lift;
        mouse.rotateAngleX = -pose.legs;
    }
}
