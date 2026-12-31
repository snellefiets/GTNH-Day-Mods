package com.snellefiets.daycreatures.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class LowestPointTest {

    private static final float EXACT = 0.01F;
    private static final float QUARTER_TURN = (float) Math.PI / 2;

    @Test
    void reachIsTheBottomOfTheBoxBelowItsJoint() {
        assertEquals(17, LowestPoint.of(leg(10), null), EXACT);
    }

    @Test
    void legTurnedForwardReachesOnlyItsThickness() {
        Bone leg = leg(10);
        leg.rotateAngleX = -QUARTER_TURN;
        assertEquals(10.5F, LowestPoint.of(leg, null), EXACT);
    }

    @Test
    void childTurnsWithItsParent() {
        Bone body = leg(0);
        body.addChild(leg(5));
        body.rotateAngleX = -QUARTER_TURN;
        assertEquals(0.5F, LowestPoint.of(body, null), EXACT);
    }

    @Test
    void hiddenAndLeftOutPartsDoNotCarryTheAnimal() {
        Bone body = leg(0);
        Bone tail = leg(20);
        Bone seed = leg(30);
        seed.showModel = false;
        body.addChild(tail);
        body.addChild(seed);
        assertEquals(7, LowestPoint.of(body, tail), EXACT);
    }

    /** 1 wide, 7 long, hanging from a joint at this height. */
    private Bone leg(float height) {
        Bone leg = new Bone(64, 64);
        leg.addBox(-0.5F, 0, -0.5F, 1, 7, 1);
        leg.setRotationPoint(0, height, 0);
        return leg;
    }
}
