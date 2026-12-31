package com.snellefiets.daycreatures.ground;

import java.util.ArrayDeque;
import java.util.Deque;

import com.snellefiets.daycreatures.place.Landing;
import com.snellefiets.daycreatures.place.Pit;
import com.snellefiets.daycreatures.place.Result;
import com.snellefiets.daycreatures.place.Shore;
import com.snellefiets.daycreatures.place.Wildlife;

/** Moves without Minecraft's physics: a leap out of the water, or up a wall and over its edge. */
final class LeapAct extends Act {

    private static final double LEAP_SPEED = 0.35;
    private static final double CLIMB_SPEED = 0.12;
    /** So deep are its feet while it swims, in blocks. */
    private static final double UNDER_WATER = 0.3;
    /** With a bank this high it goes straight up or down beside it, a flat arc would end in it. In blocks. */
    private static final double HIGH_BANK = 0.6;
    /** One leap up a wall takes it this high, in blocks. For more it kicks off again. */
    private static final double KICK = 2.5;

    /** A straight way or an arc. */
    private static final class Part {

        final double[] goal;
        final GroundPose pose;

        Part(double[] goal, GroundPose pose) {
            this.goal = goal;
            this.pose = pose;
        }
    }

    private final Deque<Part> parts = new ArrayDeque<>();
    private Part part;
    private boolean isAtBank;
    private boolean isBlocked;
    private double[] start;
    private int ticks;
    private int duration;

    private LeapAct(EntityGroundAnimal animal) {
        super(animal);
    }

    /** @param goal x, y and z for its feet */
    static LeapAct to(EntityGroundAnimal animal, double[] goal) {
        LeapAct leap = new LeapAct(animal);
        leap.parts.add(new Part(goal, GroundPose.LEAP));
        return leap;
    }

    /**
     * Into the water or out of it, over a bank that may be high.
     *
     * @param goal x, y and z for its feet
     */
    static LeapAct overTheBank(EntityGroundAnimal animal, double[] goal) {
        LeapAct leap = to(animal, goal);
        leap.isAtBank = true;
        return leap;
    }

    @Override
    void start() {
        if (!isAtBank) return;
        double[] here = { animal.posX, animal.posY, animal.posZ };
        double[] goal = parts.peek().goal;
        // It may stand somewhere else than planned
        isBlocked = !Shore.isReached(Wildlife.of(animal.worldObj).look, here, goal);
        if (Math.abs(goal[1] - here[1]) <= HIGH_BANK) return;
        boolean isUp = goal[1] > animal.posY;
        double[] edge = isUp ? new double[] { animal.posX, goal[1], animal.posZ }
            : new double[] { goal[0], animal.posY, goal[2] };
        parts.addFirst(new Part(edge, GroundPose.LEAP));
    }

    /** From the foot of the wall. */
    static LeapAct outOf(EntityGroundAnimal animal, Pit.Exit exit) {
        LeapAct leap = new LeapAct(animal);
        leap.upTheWall(exit);
        return leap;
    }

    /** All the way through the water or the mud, and up the wall. */
    static LeapAct swimmingOutOf(EntityGroundAnimal animal, Pit.Exit exit) {
        LeapAct leap = new LeapAct(animal);
        for (int[] cell : exit.way) {
            double[] middle = { cell[0] + 0.5, cell[1] - UNDER_WATER, cell[2] + 0.5 };
            leap.parts.add(new Part(middle, GroundPose.STAND));
        }
        leap.upTheWall(exit);
        return leap;
    }

    private void upTheWall(Pit.Exit exit) {
        int[] foot = exit.way.get(exit.way.size() - 1);
        double close = 0.5 - animal.width / 2;
        double x = foot[0] + 0.5 + exit.toWallX * close;
        double z = foot[2] + 0.5 + exit.toWallZ * close;
        GroundPose pose = animal.manners.climbs ? GroundPose.CLIMB : GroundPose.LEAP;
        double step = animal.manners.climbs ? exit.top - foot[1] : KICK;
        for (double y = foot[1] + step; y < exit.top; y += step) {
            parts.add(new Part(new double[] { x, y, z }, pose));
        }
        parts.add(new Part(new double[] { x, exit.top, z }, pose));
        double[] over = { foot[0] + 0.5 + exit.toWallX, exit.top, foot[2] + 0.5 + exit.toWallZ };
        parts.add(new Part(over, GroundPose.LEAP));
    }

    @Override
    Result tick() {
        if (isBlocked) return Result.FAILED;
        if (part == null) {
            part = parts.poll();
            if (part == null) return land();
            begin();
        }
        double done = Math.min(1, (double) ++ticks / duration);
        double[] goal = part.goal;
        double arc = part.pose == GroundPose.LEAP ? Landing.height(distance(), done) : 0;
        animal.setPosition(
            start[0] + (goal[0] - start[0]) * done,
            start[1] + (goal[1] - start[1]) * done + arc,
            start[2] + (goal[2] - start[2]) * done);
        if (ticks >= duration) part = null;
        return Result.RUNNING;
    }

    private void begin() {
        start = new double[] { animal.posX, animal.posY, animal.posZ };
        ticks = 0;
        double speed = part.pose == GroundPose.LEAP ? LEAP_SPEED : CLIMB_SPEED;
        duration = Math.max(1, (int) Math.ceil(distance() / speed));
        animal.getNavigator()
            .clearPathEntity();
        animal.setPose(part.pose);
        double dx = (parts.isEmpty() ? part : parts.peekLast()).goal[0] - animal.posX;
        double dz = (parts.isEmpty() ? part : parts.peekLast()).goal[2] - animal.posZ;
        if (dx == 0 && dz == 0) return;
        animal.rotationYaw = animal.renderYawOffset = animal.rotationYawHead = EntityGroundAnimal.yaw(dx, dz);
    }

    private double distance() {
        double dx = part.goal[0] - start[0];
        double dy = part.goal[1] - start[1];
        double dz = part.goal[2] - start[2];
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    private Result land() {
        animal.setPose(GroundPose.STAND);
        return Result.DONE;
    }

    @Override
    boolean canStop() {
        return false;
    }
}
