package com.snellefiets.daycreatures.bird;

import com.snellefiets.daycreatures.BlueTitConfig;
import com.snellefiets.daycreatures.CrowConfig;
import com.snellefiets.daycreatures.OwlConfig;
import com.snellefiets.daycreatures.RobinConfig;
import com.snellefiets.daycreatures.mind.Shyness;

/** Every number that makes one kind of bird different from the others. Distances are in blocks. */
public enum BirdKind {

    ROBIN(new Body(0.3F, 0.3F, 80), 6, 3, 2),
    BLUE_TIT(new Body(0.25F, 0.25F, 80), 6, 4, 2.5),
    CROW(new Body(0.55F, 0.5F, 100), 7, 8, 4),
    OWL(new Body(0.5F, 0.65F, 100), 7, 5.5, 3);

    /** Those that come flying in troops from far away. */
    static final BirdKind[] TRAVELLERS = { ROBIN, BLUE_TIT, CROW };

    /** How large it is, and from how far away one can see it. */
    private static final class Body {

        private final float width;
        private final float height;
        private final double visible;

        Body(float width, float height, double visible) {
            this.width = width;
            this.height = height;
            this.visible = visible;
        }
    }

    private static final double TICKS_PER_SECOND = 20;
    private static final double SMALL_BIRD_LOOKS = 28;
    private static final double CROW_LOOKS = 48;
    /** Two owls never share a tree, unless one of them is still small. */
    private static final int OWL_DISTANCE = 16;

    public final float width;
    public final float height;
    /** Further away nobody sees it. */
    public final double visible;
    /** Blocks per tick in the air. */
    public final double pace;
    public final double keepsAway;
    public final Shyness shyness;
    /** So much higher than everything below it flies. */
    public final double lift;

    BirdKind(Body body, double blocksPerSecond, double keepsAway, double lift) {
        width = body.width;
        height = body.height;
        visible = body.visible;
        pace = blocksPerSecond / TICKS_PER_SECOND;
        this.keepsAway = keepsAway;
        shyness = new Shyness(keepsAway);
        this.lift = lift;
    }

    /** A crow feels at home where neither trees nor buildings are, and it walks instead of hopping. */
    public boolean isCrow() {
        return this == CROW;
    }

    /** It knows every place to sit this close. A crow sees the highest one from far away. */
    double looksAround() {
        return this == ROBIN || this == BLUE_TIT ? SMALL_BIRD_LOOKS : CROW_LOOKS;
    }

    /** How many may be around one player. */
    public int maxNearby() {
        return switch (this) {
            case ROBIN -> RobinConfig.maxNearby;
            case BLUE_TIT -> BlueTitConfig.maxNearby;
            case CROW -> CrowConfig.maxNearby;
            case OWL -> OwlConfig.maxAround;
        };
    }

    public int maxTogether() {
        return switch (this) {
            case ROBIN -> RobinConfig.maxTogether;
            case BLUE_TIT -> BlueTitConfig.maxTogether;
            case CROW -> CrowConfig.maxTogether;
            case OWL -> 1;
        };
    }

    /** This close to each other they count as together. */
    public int distance() {
        return switch (this) {
            case ROBIN -> RobinConfig.distance;
            case BLUE_TIT -> BlueTitConfig.distance;
            case CROW -> CrowConfig.distance;
            case OWL -> OWL_DISTANCE;
        };
    }
}
