package com.snellefiets.daycreatures.client;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

import com.snellefiets.daycreatures.ground.EntityDeer;

/** The deer: high on slender legs, a long neck, large ears and a white rump. Grown up bucks have small antlers. */
final class ModelDeer extends GroundModel {

    private static final Cuboid RUMP = new Cuboid(6, 7, 8).paintedAt(0, 0);
    private static final Cuboid CHEST = new Cuboid(6, 7, 7).paintedAt(28, 0);
    private static final Cuboid NECK = new Cuboid(3, 4, 8).paintedAt(0, 15);
    private static final Cuboid HEAD = new Cuboid(4, 4, 5).paintedAt(22, 15);
    private static final Cuboid MUZZLE = new Cuboid(3, 3, 3).paintedAt(22, 24);
    private static final Cuboid EAR = new Cuboid(2, 5, 1).paintedAt(40, 15);
    private static final Cuboid TAIL = new Cuboid(2, 3, 1).paintedAt(46, 15);
    private static final Cuboid ANTLER = new Cuboid(1, 5, 1).paintedAt(52, 15);
    private static final Cuboid TINE = new Cuboid(1, 1, 2).paintedAt(56, 15);
    private static final Cuboid FRONT_LEG = new Cuboid(2, 11, 2).paintedAt(56, 0);
    private static final Cuboid THIGH = new Cuboid(2, 7, 4).paintedAt(0, 27);
    private static final Cuboid SHIN = new Cuboid(2, 7, 2).paintedAt(12, 27);

    private static final float CHEST_Z = -2;
    private static final float EAR_SPREAD = 0.75F;
    private static final float EAR_TURN = 0.5F;
    private static final float ANTLER_SPREAD = 0.28F;
    private static final float ANTLER_BACK = 0.2F;

    private ModelRenderer chest;
    private ModelRenderer neck;
    /** Nods, the head itself only turns. In one part it would turn around a tilted axis. */
    private ModelRenderer nod;
    private ModelRenderer head;
    private ModelRenderer muzzle;
    private final ModelRenderer[] ears = new ModelRenderer[2];
    private final ModelRenderer[] antlers = new ModelRenderer[2];
    private final ModelRenderer[] frontLegs = new ModelRenderer[2];
    private final ModelRenderer[] thighs = new ModelRenderer[2];
    private final ModelRenderer[] shins = new ModelRenderer[2];

    ModelDeer() {
        super(new DeerPoses(), new DeerPoses());
        addTrunk();
        addHead();
        for (int i = 0; i < 2; i++) addSide(i, i * 2 - 1);
    }

    private void addTrunk() {
        body = joint(null, 0, 0, 3);
        box(body, RUMP, -3, -4, -3);
        chest = joint(body, 0, 0, CHEST_Z);
        box(chest, CHEST, -3, -3.8F, -6);
        tail = joint(body, 0, -3.2F, 4.8F);
        box(tail, TAIL, -1, 0, -0.3F);
    }

    private void addHead() {
        neck = joint(chest, 0, -1.6F, -4.6F);
        box(neck, NECK, -1.5F, -2, -7);
        nod = joint(neck, 0, -0.6F, -6);
        head = joint(nod, 0, 0, 0);
        box(head, HEAD, -2, -2.6F, -4);
        muzzle = joint(head, 0, 0.2F, -3.8F);
        box(muzzle, MUZZLE, -1.5F, -1.6F, -2.8F);
    }

    private void addSide(int i, int side) {
        ears[i] = joint(head, side * 1.6F, -2, -0.4F);
        box(ears[i], EAR, -1, -5, -0.5F);
        antlers[i] = joint(head, side * 0.9F, -2.3F, -1.4F);
        box(antlers[i], ANTLER, -0.5F, -5, -0.5F);
        box(antlers[i], TINE, -0.5F, -3.4F, -2.3F);
        frontLegs[i] = joint(chest, side * 1.9F, 2, -4.2F);
        box(frontLegs[i], FRONT_LEG, -1, -0.5F, -1);
        thighs[i] = joint(body, side * 2.2F, 0.5F, 2.8F);
        box(thighs[i], THIGH, -1, -1.5F, -2);
        shins[i] = joint(thighs[i], 0, 5, 1);
        box(shins[i], SHIN, -1, -0.5F, -1);
    }

    @Override
    void apply(GroundPoses angles, float yaw, float pitch) {
        float raised = ((DeerPoses) angles).neck;
        body.rotateAngleX = -angles.body;
        chest.rotateAngleX = -angles.chest;
        chest.rotationPointZ = CHEST_Z - angles.stretch;
        neck.rotateAngleX = -(raised - angles.body - angles.chest);
        // Half of the way around is done by the neck
        neck.rotateAngleY = yaw / 2;
        nod.rotateAngleX = -(angles.head - raised) + pitch;
        head.rotateAngleY = yaw / 2;
        muzzle.rotateAngleX = angles.chew;
        for (int i = 0; i < 2; i++) applySide(angles, i, i * 2 - 1);
        tail.rotateAngleX = angles.tail[0] * 2;
    }

    private void applySide(GroundPoses angles, int i, int side) {
        ears[i].rotateAngleX = -(angles.ears + (i == 0 ? angles.twitch : 0));
        ears[i].rotateAngleY = -side * EAR_TURN;
        ears[i].rotateAngleZ = side * EAR_SPREAD;
        antlers[i].rotateAngleX = -ANTLER_BACK;
        antlers[i].rotateAngleZ = side * ANTLER_SPREAD;
        frontLegs[i].rotateAngleX = -(angles.front + side * angles.gap - angles.body - angles.chest);
        // Diagonal pairs of legs move together
        float hind = angles.back - side * angles.gap;
        thighs[i].rotateAngleX = -(hind - angles.body);
        shins[i].rotateAngleX = -(angles.foot - side * angles.gap - hind);
    }

    @Override
    void show(Entity entity) {
        for (ModelRenderer antler : antlers) antler.showModel = ((EntityDeer) entity).hasAntlers();
    }
}
