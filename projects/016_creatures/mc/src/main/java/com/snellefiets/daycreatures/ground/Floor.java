package com.snellefiets.daycreatures.ground;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.snellefiets.daycreatures.place.Room;
import com.snellefiets.daycreatures.place.Wildlife;
import com.snellefiets.daycreatures.tree.WorldLook;

/** What an animal stands on and where it could step, down to parts of a block. */
final class Floor implements Edge.Ground {

    /** Lets it touch the ground, in blocks. */
    private static final double TOUCHES = 0.01;

    private final EntityGroundAnimal animal;

    Floor(EntityGroundAnimal animal) {
        this.animal = animal;
    }

    @Override
    public double below(double dx, double dz, double lowest) {
        AABB body = animal.getBoundingBox()
            .move(dx, 0, dz);
        AABB box = new AABB(body.minX, lowest, body.minZ, body.maxX, body.minY + TOUCHES, body.maxZ);
        double highest = Edge.NONE;
        for (VoxelShape block : animal.level()
            .getBlockCollisions(animal, box)) {
            highest = Math.max(highest, Math.min(animal.getY(), block.max(Direction.Axis.Y)));
        }
        return highest;
    }

    /** Where it gets on foot in a straight line. */
    Room room() {
        return new Room(Wildlife.of(animal.level()).look, (x, y, z) -> {
            BlockPos at = new BlockPos(x, y, z);
            return WorldLook.blockAt(animal.level(), at)
                .getCollisionShape(animal.level(), at)
                .max(Direction.Axis.Y) > 1;
        }, animal.manners.deepestStep);
    }
}
