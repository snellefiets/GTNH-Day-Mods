package com.snellefiets.daycreatures.client;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

import com.snellefiets.daycreatures.ground.EntityOtter;
import com.snellefiets.daycreatures.ground.GroundPose;
import com.snellefiets.daycreatures.ground.OtterMotion;

/** The otter: a long body on short legs, a flat head and a strong tail. In the water it turns around its own axis. */
final class ModelOtter extends GroundModel {

    private static final Cuboid RUMP = new Cuboid(6, 5, 8).paintedAt(0, 0);
    private static final Cuboid CHEST = new Cuboid(5, 5, 8).paintedAt(28, 0);
    private static final Cuboid HEAD = new Cuboid(5, 4, 5).paintedAt(0, 13);
    private static final Cuboid MUZZLE = new Cuboid(4, 2, 2).paintedAt(20, 13);
    private static final Cuboid EAR = new Cuboid(1, 1, 1).paintedAt(32, 13);
    private static final Cuboid ARM = new Cuboid(2, 4, 2).paintedAt(36, 13);
    private static final Cuboid THIGH = new Cuboid(2, 4, 3).paintedAt(44, 13);
    private static final Cuboid FOOT = new Cuboid(2, 1, 4).paintedAt(0, 22);
    private static final Cuboid TAIL_ROOT = new Cuboid(3, 3, 5).paintedAt(12, 22);
    private static final Cuboid TAIL_MIDDLE = new Cuboid(2, 2, 5).paintedAt(28, 22);
    private static final Cuboid TAIL_TIP = new Cuboid(1, 1, 4).paintedAt(42, 22);
    private static final Cuboid FISH = new Cuboid(6, 2, 1).paintedAt(0, 31);
    private static final Cuboid FISH_TAIL = new Cuboid(1, 3, 1).paintedAt(14, 31);

    /** Where the parts of the tail begin, seen from the part before. Shorter than the box, so that they overlap. */
    private static final float[] TAIL_JOINTS = { 0, 4, 4 };
    /** From its feet to its middle while the water carries it, in model pixels. */
    private static final float MIDDLE = 3;
    private static final float NECK_Y = -1.4F;
    private static final float NECK_Z = -7;
    private static final float HALF_A_TURN = (float) Math.PI;

    private ModelRenderer trunk;
    private ModelRenderer chest;
    /** Nods, the head itself only turns. In one part it would turn around a tilted axis. */
    private ModelRenderer neck;
    private ModelRenderer head;
    private ModelRenderer muzzle;
    private ModelRenderer fish;
    private final ModelRenderer[] arms = new ModelRenderer[2];
    private final ModelRenderer[] thighs = new ModelRenderer[2];
    private final ModelRenderer[] feet = new ModelRenderer[2];
    private final ModelRenderer[] tails = new ModelRenderer[GroundPoses.TAIL_PARTS];
    private float rolled;
    private float pitch;

    ModelOtter() {
        super(new OtterPoses(), new OtterPoses());
        body = joint(null, 0, 0, 0);
        addTrunk();
        addHead();
        for (int i = 0; i < 2; i++) addSide(i, i * 2 - 1);
        addTail();
    }

    private void addTrunk() {
        trunk = joint(body, 0, 0, 1);
        box(trunk, RUMP, -3, -2.5F, -1);
        chest = joint(trunk, 0, 0, 0);
        box(chest, CHEST, -2.5F, -2.4F, -7.5F);
        fish = joint(chest, 0, 3.6F, -5);
        box(fish, FISH, -3, -1, -0.5F);
        box(fish, FISH_TAIL, 3, -1.5F, -0.5F);
    }

    private void addHead() {
        neck = joint(chest, 0, NECK_Y, NECK_Z);
        head = joint(neck, 0, 0, 0);
        box(head, HEAD, -2.5F, -1.8F, -4.5F);
        muzzle = joint(head, 0, 0.8F, -4.2F);
        box(muzzle, MUZZLE, -2, -0.9F, -2);
        for (int side = -1; side <= 1; side += 2) {
            box(joint(head, side * 2.3F, -1.5F, -1.2F), EAR, -0.5F, -0.7F, -0.5F);
        }
    }

    private void addSide(int i, int side) {
        arms[i] = joint(chest, side * 2.1F, 1.4F, -5.2F);
        box(arms[i], ARM, -1, -0.5F, -1);
        thighs[i] = joint(trunk, side * 2.5F, 1, 4.6F);
        box(thighs[i], THIGH, -1, -1, -1.5F);
        feet[i] = joint(thighs[i], 0, 2.6F, 0);
        box(feet[i], FOOT, -1, -0.5F, -3);
    }

    private void addTail() {
        tail = joint(trunk, 0, -0.4F, 6.4F);
        tails[0] = tail;
        for (int i = 1; i < tails.length; i++) tails[i] = joint(tails[i - 1], 0, 0, TAIL_JOINTS[i]);
        box(tails[0], TAIL_ROOT, -1.5F, -1.5F, 0);
        box(tails[1], TAIL_MIDDLE, -1, -1, 0);
        box(tails[2], TAIL_TIP, -0.5F, -0.5F, 0);
    }

    @Override
    void show(Entity entity, float partialTicks) {
        OtterMotion motion = ((EntityOtter) entity).motion();
        rolled = motion.rolled(partialTicks);
        pitch = motion.pitch(partialTicks);
    }

    /** For pictures without an animal. */
    void turn(float rolled, float pitch) {
        this.rolled = rolled;
        this.pitch = pitch;
    }

    @Override
    void show(GroundPose pose) {
        fish.showModel = pose == GroundPose.FLOAT_EAT;
    }

    @Override
    float height(GroundPoses angles) {
        float afloat = ((OtterPoses) angles).afloat;
        float standing = afloat == 1 ? 0 : super.height(angles);
        return standing * (1 - afloat) + (GROUND - MIDDLE - angles.lift) * afloat;
    }

    @Override
    void apply(GroundPoses angles, float yaw, float nod) {
        OtterPoses otter = (OtterPoses) angles;
        body.rotateAngleX = -pitch;
        body.rotateAngleZ = rolled * HALF_A_TURN + otter.rock;
        trunk.rotateAngleX = -angles.body;
        trunk.rotateAngleY = otter.sway;
        chest.rotateAngleX = -angles.chest;
        chest.rotateAngleY = -2 * otter.sway;
        neck.rotationPointY = NECK_Y + angles.duck;
        neck.rotationPointZ = NECK_Z + angles.pull;
        neck.rotateAngleX = -(angles.head - angles.body - angles.chest) + nod;
        head.rotateAngleY = yaw + otter.sway;
        muzzle.rotateAngleX = angles.chew;
        for (int i = 0; i < 2; i++) applySide(otter, i, i * 2 - 1);
        for (int i = 0; i < tails.length; i++) {
            tails[i].rotateAngleX = -(angles.tail[i] - (i == 0 ? angles.body : 0));
            tails[i].rotateAngleY = angles.curl[i];
        }
    }

    private void applySide(OtterPoses angles, int i, int side) {
        arms[i].rotateAngleX = -(angles.front + side * angles.gap - angles.body - angles.chest);
        arms[i].rotateAngleZ = side * angles.folded;
        // Diagonal pairs of legs move together
        float hind = angles.back - side * angles.gap;
        thighs[i].rotateAngleX = -(hind - angles.body);
        feet[i].rotateAngleX = -(angles.foot - side * angles.gap - hind);
    }
}
