package root.intelligentasteroidsshooter.game;

public class Asteroid extends Entity {
    private final double size;
    private final double spin;

    public Asteroid(Vec2 position, double size, double rotation, double speed, double spin) {
        super(position, rotation);
        this.size = size;
        this.spin = spin;
        this.velocity = Vec2.fromAngle(rotation, speed);
    }

    @Override
    public void move(double width, double height) {
        super.move(width, height);
        rotation += spin;
    }

    public double size() { return size; }

    @Override
    protected double hitboxHalfLength() { return 0.375 * size; }

    @Override
    protected double hitboxHalfWidth() { return 0.375 * size; }
}
