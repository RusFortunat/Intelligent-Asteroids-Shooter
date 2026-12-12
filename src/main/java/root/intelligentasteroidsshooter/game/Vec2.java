package root.intelligentasteroidsshooter.game;

/** Immutable 2D vector in world coordinates (x to the right, y downwards, angles in degrees, clockwise). */
public record Vec2(double x, double y) {
    public static final Vec2 ZERO = new Vec2(0, 0);

    public static Vec2 fromAngle(double degrees, double length) {
        double rad = Math.toRadians(degrees);
        return new Vec2(Math.cos(rad) * length, Math.sin(rad) * length);
    }

    public Vec2 plus(Vec2 o) { return new Vec2(x + o.x, y + o.y); }

    public Vec2 minus(Vec2 o) { return new Vec2(x - o.x, y - o.y); }

    public Vec2 times(double k) { return new Vec2(x * k, y * k); }

    public double dot(Vec2 o) { return x * o.x + y * o.y; }

    public double length() { return Math.hypot(x, y); }
}
