package com.snellefiets.daycreatures.swim;

/** Carries an animal through the water in curves. It never turns, starts or stops with a jerk. */
public final class Glide {

    /** In one tick, as an angle. */
    static final double SHARPEST_TURN = Math.toRadians(12);
    /** Of its top speed, that much faster or slower in one tick. */
    private static final double CHANGE = 0.12;
    /** With its goal behind it, it only moves this part of its speed. Otherwise it would circle around it. */
    private static final double TURNING = 0.15;
    /** Each tick it covers at most this part of the way that is left. */
    private static final double BRAKES = 0.2;

    /** Where it is heading. */
    private double angle;
    /** In blocks per tick. */
    private double speed;

    public void face(double angle) {
        this.angle = angle;
    }

    public double angle() {
        return angle;
    }

    /**
     * One tick on the way to a point.
     *
     * @param dx  from here to there
     * @param dz  from here to there
     * @param top so fast at most, in blocks per tick
     * @return how far it moves, as x and z
     */
    public double[] towards(double dx, double dz, double top) {
        double turn = turnTo(Math.atan2(dz, dx));
        double wanted = Math.min(top * Math.max(TURNING, Math.cos(turn)), Math.hypot(dx, dz) * BRAKES);
        return step(wanted, top);
    }

    /** One tick on its way to stand still. */
    public double[] slowDown() {
        return step(0, Math.max(speed, CHANGE));
    }

    /** @return how far it was from looking there */
    public double turnTo(double wanted) {
        double turn = Math.IEEEremainder(wanted - angle, Math.PI * 2);
        angle += Math.max(-SHARPEST_TURN, Math.min(SHARPEST_TURN, turn));
        return turn;
    }

    private double[] step(double wanted, double top) {
        double most = top * CHANGE;
        speed += Math.max(-most, Math.min(most, wanted - speed));
        return new double[] { Math.cos(angle) * speed, Math.sin(angle) * speed };
    }
}
