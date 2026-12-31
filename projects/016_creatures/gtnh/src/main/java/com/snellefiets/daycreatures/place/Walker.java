package com.snellefiets.daycreatures.place;

import java.util.function.Supplier;

import net.minecraft.entity.EntityCreature;
import net.minecraft.pathfinding.PathEntity;

/** Takes an animal over the ground, in short stages: Minecraft searches everything if a target is out of reach. */
public final class Walker {

    /** How fast, and when it is there. */
    public static final class Gait {

        public final double speed;
        public final double stop;
        public final double closeEnough;

        /**
         * @param stop        arrived at this distance
         * @param closeEnough also arrived at this distance, if there is no way closer
         */
        public Gait(double speed, double stop, double closeEnough) {
            this.speed = speed;
            this.stop = stop;
            this.closeEnough = closeEnough;
        }
    }

    private static final double STAGE = 14;
    private static final int MOST_FAILURES = 5;
    private static final int LONGEST = 60 * 20;
    private static final int PAUSE_TICKS = 5;
    /** It is looked at once a second whether it gets on. */
    private static final int CHECK_TICKS = 20;
    private static final double STUCK = 0.3;
    /** After a stage without progress it tries a detour, in degrees. */
    private static final int[] DETOURS = { 0, 35, -35, 70, -70, 110 };

    private final EntityCreature animal;
    private final Wildlife wildlife;
    private final Supplier<double[]> target;
    private final Gait gait;

    private int ticks;
    private int failures;
    private int pause;
    private double stageStart = Double.MAX_VALUE;
    private double lastX;
    private double lastZ;

    /** @param target x and z, {@code null} once it is gone */
    public Walker(EntityCreature animal, Supplier<double[]> target, Gait gait) {
        this.animal = animal;
        this.target = target;
        this.gait = gait;
        wildlife = Wildlife.of(animal.worldObj);
    }

    /** It may have stopped for a moment on the way. */
    public void resume() {
        stageStart = Double.MAX_VALUE;
    }

    /** The target has moved. Looks for a new way while it keeps going, but not in the middle of a detour. */
    public void turn() {
        double[] to = target.get();
        boolean isOnItsWay = failures == 0 && !animal.getNavigator()
            .noPath();
        boolean canTurn = to != null && isOnItsWay && animal.onGround && wildlife.takePath();
        if (!canTurn) return;
        double x = lastX;
        double z = lastZ;
        resume();
        stage(to, Math.hypot(to[0] - animal.posX, to[1] - animal.posZ));
        // Otherwise nobody would ever find out that it does not get on
        lastX = x;
        lastZ = z;
    }

    /** Call once per tick. */
    public Result tick() {
        double[] to = target.get();
        if (to == null) return end(Result.FAILED);
        double distance = Math.hypot(to[0] - animal.posX, to[1] - animal.posZ);
        if (distance <= gait.stop) return end(Result.DONE);
        if (++ticks > LONGEST) return cannotGetCloser(distance);
        if (!animal.getNavigator()
            .noPath()) {
            if (ticks % CHECK_TICKS == 0) check();
            return Result.RUNNING;
        }
        if (!animal.onGround && !Footing.isInLiquid(animal, wildlife.look)) {
            return Footing.isInTheMud(animal, wildlife.look) ? end(Result.FAILED) : Result.RUNNING;
        }
        if (--pause > 0) return Result.RUNNING;
        if (stageStart != Double.MAX_VALUE) {
            failures = stageStart - distance < 1 ? failures + 1 : Math.max(0, failures - 1);
        }
        if (failures > MOST_FAILURES) return cannotGetCloser(distance);
        if (!wildlife.takePath()) return Result.RUNNING;
        stageStart = distance;
        stage(to, distance);
        return Result.RUNNING;
    }

    private void check() {
        if (Math.abs(animal.posX - lastX) + Math.abs(animal.posZ - lastZ) < STUCK) {
            animal.getNavigator()
                .clearPathEntity();
            failures++;
        }
        lastX = animal.posX;
        lastZ = animal.posZ;
    }

    private void stage(double[] to, double distance) {
        double angle = Math.toRadians(DETOURS[Math.min(failures, DETOURS.length - 1)]);
        double length = Math.min(distance, failures > 0 ? STAGE / 2 : STAGE) / distance;
        double dx = to[0] - animal.posX;
        double dz = to[1] - animal.posZ;
        double x = animal.posX + (dx * Math.cos(angle) - dz * Math.sin(angle)) * length;
        double z = animal.posZ + (dx * Math.sin(angle) + dz * Math.cos(angle)) * length;
        int y = Shelter.surface(wildlife.look, (int) Math.floor(x), (int) Math.floor(z));
        PathEntity path = y < 0 ? null
            : animal.getNavigator()
                .getPathToXYZ(x, y, z);
        if (path != null) GroundCheck.cut(animal.worldObj, wildlife.look, path);
        if (path == null || path.getCurrentPathLength() < 2) {
            pause = PAUSE_TICKS;
            return;
        }
        animal.getNavigator()
            .setPath(path, gait.speed);
        lastX = Double.MAX_VALUE;
    }

    private Result cannotGetCloser(double distance) {
        return end(distance <= gait.closeEnough ? Result.DONE : Result.FAILED);
    }

    private Result end(Result result) {
        animal.getNavigator()
            .clearPathEntity();
        return result;
    }
}
