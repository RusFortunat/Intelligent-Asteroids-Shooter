package root.intelligentasteroidsshooter.game;

/** Whoever flies the ship: a human at the keyboard or a neural network. */
public interface Pilot {
    /**
     * Called once per step before anything moves. Steers {@code world.ship()} and returns whether the pilot
     * wants to fire; the world decides whether a shot is actually possible.
     */
    boolean steer(GameWorld world);

    /** Called after the world has been reset. */
    default void onReset() {}
}
