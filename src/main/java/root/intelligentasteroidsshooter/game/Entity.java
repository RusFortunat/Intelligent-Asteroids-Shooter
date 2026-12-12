package root.intelligentasteroidsshooter.game;

/**
 * A moving object with a rectangular hitbox. Position is the centre of the object; rotation is in degrees,
 * clockwise from the +x axis, matching JavaFX's {@code Node.setRotate}.
 */
public abstract class Entity {
    protected Vec2 position;
    protected Vec2 velocity = Vec2.ZERO;
    protected double rotation;
    private boolean alive = true;

    protected Entity(Vec2 position, double rotation) {
        this.position = position;
        this.rotation = rotation;
    }

    /** Half extents of the hitbox along the entity's own axes (before rotation). */
    protected abstract double hitboxHalfLength();

    protected abstract double hitboxHalfWidth();

    /** Advances the entity by one step on a field of the given size. */
    public void move(double width, double height) {
        position = new Vec2(wrap(position.x() + velocity.x(), width), wrap(position.y() + velocity.y(), height));
    }

    static double wrap(double value, double size) {
        double r = value % size;
        return r < 0 ? r + size : r;
    }

    /** The four corners of the rotated hitbox, in world coordinates. */
    public Vec2[] corners() {
        Vec2 ax = Vec2.fromAngle(rotation, hitboxHalfLength());
        Vec2 ay = Vec2.fromAngle(rotation + 90, hitboxHalfWidth());
        return new Vec2[]{
                position.plus(ax).plus(ay), position.plus(ax).minus(ay),
                position.minus(ax).minus(ay), position.minus(ax).plus(ay)};
    }

    /** Separating-axis test between two rotated rectangles. */
    public boolean collides(Entity other) {
        Vec2[] a = corners();
        Vec2[] b = other.corners();
        Vec2[] axes = {
                Vec2.fromAngle(rotation, 1), Vec2.fromAngle(rotation + 90, 1),
                Vec2.fromAngle(other.rotation, 1), Vec2.fromAngle(other.rotation + 90, 1)};
        for (Vec2 axis : axes) {
            double minA = Double.MAX_VALUE, maxA = -Double.MAX_VALUE;
            double minB = Double.MAX_VALUE, maxB = -Double.MAX_VALUE;
            for (Vec2 p : a) {
                double d = p.dot(axis);
                minA = Math.min(minA, d);
                maxA = Math.max(maxA, d);
            }
            for (Vec2 p : b) {
                double d = p.dot(axis);
                minB = Math.min(minB, d);
                maxB = Math.max(maxB, d);
            }
            if (maxA < minB || maxB < minA) return false;
        }
        return true;
    }

    public Vec2 position() { return position; }

    public Vec2 velocity() { return velocity; }

    public double rotation() { return rotation; }

    public boolean isAlive() { return alive; }

    public void kill() { alive = false; }
}
