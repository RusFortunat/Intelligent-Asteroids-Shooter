package root.intelligentasteroidsshooter.game;

/** A shot; unlike other entities it does not wrap around but disappears at the edge of the field. */
public class Projectile extends Entity {
    public static final double SPEED = 3.05;
    public static final double HALF_LENGTH = 9;
    public static final double HALF_WIDTH = 2;

    public Projectile(Vec2 position, double rotation) {
        super(position, rotation);
        this.velocity = Vec2.fromAngle(rotation, SPEED);
    }

    @Override
    public void move(double width, double height) {
        position = position.plus(velocity);
        if (position.x() < 0 || position.x() > width || position.y() < 0 || position.y() > height) {
            kill();
        }
    }

    @Override
    protected double hitboxHalfLength() { return HALF_LENGTH; }

    @Override
    protected double hitboxHalfWidth() { return HALF_WIDTH; }
}
