package com.snellefiets.daycreatures.ground;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.AxisAlignedBB;

import com.snellefiets.daycreatures.place.Room;
import com.snellefiets.daycreatures.place.Wildlife;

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
        double feet = animal.boundingBox.minY;
        AxisAlignedBB box = animal.boundingBox.getOffsetBoundingBox(dx, 0, dz);
        box.maxY = box.minY + TOUCHES;
        box.minY = lowest;
        double highest = Edge.NONE;
        for (Object o : animal.worldObj.getCollidingBoundingBoxes(animal, box)) {
            highest = Math.max(highest, Math.min(feet, ((AxisAlignedBB) o).maxY));
        }
        return highest;
    }

    /** Where it gets on foot in a straight line. */
    Room room() {
        return new Room(Wildlife.of(animal.worldObj).look, this::isBarrier, animal.manners.deepestStep);
    }

    /** A fence only tells how high it is when it is asked for all its parts. */
    private boolean isBarrier(int x, int y, int z) {
        AxisAlignedBB column = AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 2, z + 1);
        List<AxisAlignedBB> boxes = new ArrayList<>();
        animal.worldObj.getBlock(x, y, z)
            .addCollisionBoxesToList(animal.worldObj, x, y, z, column, boxes, animal);
        for (AxisAlignedBB box : boxes) if (box.maxY - y > 1) return true;
        return false;
    }
}
