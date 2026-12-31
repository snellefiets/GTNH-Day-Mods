package com.snellefiets.daycreatures.client;

import com.snellefiets.daycreatures.bird.BirdKind;

/** The sizes of the boxes in pixels, width, height and depth. They have to match art/draw_birds.py. */
enum BirdShape {

    ROBIN(0.42F, 0.5F, 0.15F),
    BLUE_TIT(0.38F, 0.35F, 0.1F),
    CROW(0.5F, 0.32F, 0),
    WILD_GOOSE(0.6F, 0.15F, 0),
    OWL(0.66F, 1, 0);

    static {
        ROBIN.trunk(new int[] { 5, 5, 7 }, new int[] { 4, 4, 4 }, new int[] { 1, 1, 2 }, new int[] { 3, 1, 5 });
        ROBIN.limbs(new int[] { 1, 3, 7 }, new int[] { 5, 1, 5 }, new int[] { 5, 1, 4 }, 4);
        BLUE_TIT.trunk(new int[] { 4, 4, 6 }, new int[] { 4, 4, 4 }, new int[] { 1, 1, 1 }, new int[] { 2, 1, 5 });
        BLUE_TIT.limbs(new int[] { 1, 3, 6 }, new int[] { 4, 1, 4 }, new int[] { 4, 1, 3 }, 3);
        CROW.trunk(new int[] { 6, 6, 10 }, new int[] { 5, 5, 5 }, new int[] { 2, 2, 4 }, new int[] { 4, 1, 7 });
        CROW.limbs(new int[] { 1, 4, 11 }, new int[] { 8, 1, 7 }, new int[] { 4, 1, 6 }, 5);
        WILD_GOOSE.trunk(new int[] { 7, 6, 12 }, new int[] { 3, 3, 4 }, new int[] { 2, 2, 2 }, new int[] { 5, 1, 4 });
        OWL.trunk(new int[] { 7, 7, 9 }, new int[] { 8, 6, 6 }, new int[] { 1, 2, 1 }, new int[] { 5, 1, 4 });
        OWL.limbs(new int[] { 1, 5, 9 }, new int[] { 8, 1, 8 }, new int[] { 7, 1, 7 }, 3);
        WILD_GOOSE.limbs(null, new int[] { 10, 1, 8 }, new int[] { 10, 1, 6 }, 4);
    }

    final float scale;
    /** How far it lifts its body while it sits, in radians. */
    final float upright;
    final float tailUp;

    int[] body;
    int[] head;
    int[] beak;
    int[] tail;
    /** {@code null} for a bird that is only seen in the air. */
    int[] foldedWing;
    int[] innerWing;
    int[] outerWing;
    int leg;

    BirdShape(float scale, float upright, float tailUp) {
        this.scale = scale;
        this.upright = upright;
        this.tailUp = tailUp;
    }

    private void trunk(int[] body, int[] head, int[] beak, int[] tail) {
        this.body = body;
        this.head = head;
        this.beak = beak;
        this.tail = tail;
    }

    private void limbs(int[] foldedWing, int[] innerWing, int[] outerWing, int leg) {
        this.foldedWing = foldedWing;
        this.innerWing = innerWing;
        this.outerWing = outerWing;
        this.leg = leg;
    }

    static BirdShape of(BirdKind kind) {
        return switch (kind) {
            case ROBIN -> ROBIN;
            case BLUE_TIT -> BLUE_TIT;
            case CROW -> CROW;
            case OWL -> OWL;
        };
    }

    /** From the ground to the middle of the body, in pixels. */
    float hip() {
        return leg + body[1] * 0.35F;
    }
}
