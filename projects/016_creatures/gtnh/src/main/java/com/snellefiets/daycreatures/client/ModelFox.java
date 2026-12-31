package com.snellefiets.daycreatures.client;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

import com.snellefiets.daycreatures.ground.EntityFox;
import com.snellefiets.daycreatures.ground.GroundPose;
import com.snellefiets.daycreatures.life.Species;

/** The fox: slender legs, a pointed muzzle, large ears and a bushy tail. It carries its prey in its mouth. */
final class ModelFox extends GroundModel {

    private static final Cuboid RUMP = new Cuboid(6, 7, 8).paintedAt(0, 0);
    private static final Cuboid CHEST = new Cuboid(6, 7, 8).paintedAt(30, 0);
    private static final Cuboid HEAD = new Cuboid(7, 6, 6).paintedAt(0, 15);
    private static final Cuboid MUZZLE = new Cuboid(3, 3, 4).paintedAt(26, 15);
    private static final Cuboid EAR = new Cuboid(3, 4, 1).paintedAt(40, 15);
    private static final Cuboid FRONT_LEG = new Cuboid(2, 9, 2).paintedAt(48, 15);
    private static final Cuboid THIGH = new Cuboid(2, 6, 4).paintedAt(26, 26);
    private static final Cuboid SHIN = new Cuboid(2, 6, 2).paintedAt(56, 15);
    private static final Cuboid TAIL_ROOT = new Cuboid(3, 3, 5).paintedAt(0, 27);
    private static final Cuboid TAIL_MIDDLE = new Cuboid(4, 4, 6).paintedAt(0, 36);
    private static final Cuboid TAIL_TIP = new Cuboid(3, 3, 4).paintedAt(42, 26);
    private static final Cuboid HARE = new Cuboid(10, 4, 4).paintedAt(20, 37);
    private static final Cuboid HARE_EARS = new Cuboid(4, 1, 2).paintedAt(0, 47);
    private static final Cuboid MOUSE = new Cuboid(4, 2, 2).paintedAt(12, 47);
    private static final Cuboid MOUSE_TAIL = new Cuboid(4, 1, 1).paintedAt(24, 47);
    private static final Cuboid SQUIRREL = new Cuboid(6, 3, 3).paintedAt(34, 46);
    private static final Cuboid SQUIRREL_TAIL = new Cuboid(4, 3, 2).paintedAt(0, 51);

    private static final float CHEST_Z = -2;
    private static final float NECK_Y = -2.5F;
    private static final float NECK_Z = -5;
    private static final float EAR_TURN = 0.3F;
    private static final float EAR_SPREAD = 0.14F;
    /** Where the parts of the tail begin, seen from the part before. Shorter than the box, so that they overlap. */
    private static final float[] TAIL_JOINTS = { 0, 4, 5 };

    private ModelRenderer chest;
    /** Nods, the head itself only turns. In one part it would turn around a tilted axis. */
    private ModelRenderer neck;
    private ModelRenderer head;
    private ModelRenderer muzzle;
    private final ModelRenderer[] ears = new ModelRenderer[2];
    private final ModelRenderer[] frontLegs = new ModelRenderer[2];
    private final ModelRenderer[] thighs = new ModelRenderer[2];
    private final ModelRenderer[] shins = new ModelRenderer[2];
    private final ModelRenderer[] tails = new ModelRenderer[GroundPoses.TAIL_PARTS];
    private final Map<Species, ModelRenderer> prey = new EnumMap<>(Species.class);

    ModelFox() {
        super(new FoxPoses(), new FoxPoses());
        addTrunk();
        addHead();
        for (int i = 0; i < 2; i++) addSide(i, i * 2 - 1);
        addTail();
        addPrey();
    }

    private void addTrunk() {
        body = joint(null, 0, 0, 3);
        box(body, RUMP, -3, -4, -3);
        chest = joint(body, 0, 0, CHEST_Z);
        box(chest, CHEST, -3, -4.2F, -7);
    }

    private void addHead() {
        neck = joint(chest, 0, NECK_Y, NECK_Z);
        head = joint(neck, 0, 0, 0);
        box(head, HEAD, -3.5F, -4, -6);
        muzzle = joint(head, 0, 0.5F, -5.5F);
        box(muzzle, MUZZLE, -1.5F, -1.5F, -4);
    }

    private void addSide(int i, int side) {
        ears[i] = joint(head, side * 2.2F, -3.6F, -2.2F);
        box(ears[i], EAR, -1.5F, -4, -0.5F);
        frontLegs[i] = joint(chest, side * 1.9F, 1.5F, -5);
        box(frontLegs[i], FRONT_LEG, -1, -0.5F, -1);
        thighs[i] = joint(body, side * 2.3F, 0, 2.5F);
        box(thighs[i], THIGH, -1, -1.5F, -2);
        shins[i] = joint(thighs[i], 0, 4, 1);
        box(shins[i], SHIN, -1, -0.5F, -1);
    }

    private void addTail() {
        tail = joint(body, 0, -2, 4.5F);
        tails[0] = tail;
        for (int i = 1; i < tails.length; i++) tails[i] = joint(tails[i - 1], 0, 0, TAIL_JOINTS[i]);
        box(tails[0], TAIL_ROOT, -1.5F, -1.5F, 0);
        box(tails[1], TAIL_MIDDLE, -2, -2, 0);
        box(tails[2], TAIL_TIP, -1.5F, -1.5F, 0);
    }

    /** Across the mouth. */
    private void addPrey() {
        for (Species species : new Species[] { Species.HARE, Species.MOUSE, Species.SQUIRREL }) {
            prey.put(species, joint(muzzle, 0, 1.2F, -2.4F));
        }
        box(prey.get(Species.HARE), HARE, -5, -1, -2);
        box(prey.get(Species.HARE), HARE_EARS, 5, 0, -1);
        box(prey.get(Species.MOUSE), MOUSE, -2, -0.5F, -1);
        box(prey.get(Species.MOUSE), MOUSE_TAIL, 2, 0, -0.5F);
        box(prey.get(Species.SQUIRREL), SQUIRREL, -3, -0.7F, -1.5F);
        box(prey.get(Species.SQUIRREL), SQUIRREL_TAIL, 3, -0.4F, -1);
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
        head.rotateAngleZ = ((FoxPoses) angles).tilt;
        muzzle.rotateAngleX = angles.chew;
        for (int i = 0; i < 2; i++) applySide(angles, i, i * 2 - 1);
        applyTail(angles);
    }

    private void applySide(GroundPoses angles, int i, int side) {
        ears[i].rotateAngleX = -(angles.ears + (i == 0 ? angles.twitch : 0) - angles.head);
        ears[i].rotateAngleY = -side * EAR_TURN;
        ears[i].rotateAngleZ = side * EAR_SPREAD;
        frontLegs[i].rotateAngleX = -(angles.front + side * angles.gap - angles.body - angles.chest);
        // Diagonal pairs of legs move together
        float hind = angles.back - side * angles.gap;
        thighs[i].rotateAngleX = -(hind - angles.body);
        shins[i].rotateAngleX = -(angles.foot - side * angles.gap - hind);
    }

    private void applyTail(GroundPoses angles) {
        for (int i = 0; i < tails.length; i++) {
            tails[i].rotateAngleX = -(angles.tail[i] - (i == 0 ? angles.body : 0));
            tails[i].rotateAngleY = angles.curl[i];
        }
    }

    @Override
    void show(Entity entity) {
        Species carried = ((EntityFox) entity).carried();
        prey.forEach((species, part) -> part.showModel = species == carried);
    }

    @Override
    void show(GroundPose pose) {
        // Between its paws, not in its mouth
        boolean isEating = pose == GroundPose.EAT;
        for (ModelRenderer part : prey.values()) part.rotationPointZ = isEating ? -3.4F : -2.4F;
    }
}
