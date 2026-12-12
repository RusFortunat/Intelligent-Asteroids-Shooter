package root.intelligentasteroidsshooter.game;

public class Ship extends Entity {
    public static final double TURN_STEP = 3;
    private static final double THRUST = 0.05;
    private static final double BRAKE_FACTOR = 0.9;

    private final double size;

    public Ship(Vec2 position, double size) {
        super(position, 0);
        this.size = size;
    }

    public void turnLeft() { rotation -= TURN_STEP; }

    public void turnRight() { rotation += TURN_STEP; }

    /**
     * Turns by at most one {@link #TURN_STEP} along the shortest path to {@code targetDegrees}, snapping onto the
     * target when it is closer than one step (so the ship does not oscillate around it).
     */
    public void turnTowards(double targetDegrees) {
        double diff = ((targetDegrees - rotation) % 360 + 540) % 360 - 180; // in [-180, 180)
        if (Math.abs(diff) <= TURN_STEP) {
            rotation = targetDegrees;
        } else {
            rotation += Math.signum(diff) * TURN_STEP;
        }
        rotation = wrap(rotation, 360);
    }

    public void accelerate() { velocity = velocity.plus(Vec2.fromAngle(rotation, THRUST)); }

    public void decelerate() { velocity = velocity.times(BRAKE_FACTOR); }

    public double size() { return size; }

    /** Point just in front of the ship's nose, where projectiles appear. */
    public Vec2 nose() { return position.plus(Vec2.fromAngle(rotation, hitboxHalfLength())); }

    @Override
    protected double hitboxHalfLength() { return 0.375 * size; }

    @Override
    protected double hitboxHalfWidth() { return 0.375 * size; }
}
