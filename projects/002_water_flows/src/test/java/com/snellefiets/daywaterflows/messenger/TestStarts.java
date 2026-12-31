package com.snellefiets.daywaterflows.messenger;

import com.snellefiets.daywaterflows.flow.IRuleWorld;
import com.snellefiets.daywaterflows.flow.TestWorld;

/** Random columns of a world of numbers. */
final class TestStarts implements IStarts {

    private final TestWorld world;

    TestStarts(TestWorld world) {
        this.world = world;
    }

    @Override
    public void refresh() {}

    @Override
    public Start pick() {
        int x = world.random(world.width);
        int z = world.random(world.depth);
        for (int y = world.height - 1; y >= 0; y--) {
            int level = world.level(x, y, z);
            if (level > 0) {
                return level < IRuleWorld.FULL ? new Start(world, x, y, z) : null;
            }
        }
        return null;
    }
}
