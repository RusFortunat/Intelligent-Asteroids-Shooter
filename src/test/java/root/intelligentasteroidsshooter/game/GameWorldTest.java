package root.intelligentasteroidsshooter.game;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class GameWorldTest {
    private static final Pilot IDLE = world -> false;
    private static final Pilot TRIGGER_HAPPY = world -> true;

    /** No random asteroids, so scenarios are fully scripted. */
    private static GameConfig emptyField(int maxProjectiles, int cooldown) {
        return new GameConfig(500, 400, 0, 0.0, 0, maxProjectiles, cooldown, 1000, 48, 40, 80);
    }

    @Test
    void resetPlacesShipInCentreAndAsteroidsAwayFromIt() {
        for (int seed = 0; seed < 50; seed++) {
            GameWorld world = new GameWorld(GameConfig.aiPlayer(), new Random(seed));
            assertEquals(new Vec2(250, 200), world.ship().position());
            assertEquals(5, world.asteroids().size());
            world.asteroids().forEach(a -> assertFalse(a.collides(world.ship())));
            assertFalse(world.isGameOver());
        }
    }

    @Test
    void entitiesWrapAroundTheField() {
        Asteroid a = new Asteroid(new Vec2(499, 1), 40, 0, 0, 0);
        a.velocity = new Vec2(2, -2);
        a.move(500, 400);
        assertEquals(1, a.position().x(), 1e-9);
        assertEquals(399, a.position().y(), 1e-9);
    }

    @Test
    void projectilesDisappearAtTheEdge() {
        Projectile p = new Projectile(new Vec2(499, 200), 0);
        p.move(500, 400);
        assertFalse(p.isAlive());
    }

    @Test
    void separatingAxisCollision() {
        Asteroid a = new Asteroid(new Vec2(100, 100), 40, 0, 0, 0); // half extent 15
        assertTrue(a.collides(new Asteroid(new Vec2(129, 100), 40, 0, 0, 0)));
        assertFalse(a.collides(new Asteroid(new Vec2(131, 100), 40, 0, 0, 0)));
        // rotated by 45 degrees the corner reaches further out: 15 * sqrt(2) = 21.2
        assertTrue(a.collides(new Asteroid(new Vec2(135, 100), 40, 45, 0, 0)));
    }

    @Test
    void shootingAnAsteroidScores() {
        GameWorld world = new GameWorld(emptyField(5, 0), new Random(1));
        world.addAsteroid(new Asteroid(new Vec2(350, 200), 40, 0, 0, 0)); // straight ahead of the ship
        for (int i = 0; i < 60 && world.score() == 0; i++) world.step(TRIGGER_HAPPY);
        assertEquals(1000, world.score());
        assertTrue(world.asteroids().isEmpty());
        assertFalse(world.isGameOver());
    }

    @Test
    void projectileLimitAndCooldownAreEnforced() {
        GameWorld limited = new GameWorld(emptyField(3, 0), new Random(1));
        for (int i = 0; i < 10; i++) limited.step(TRIGGER_HAPPY);
        assertEquals(3, limited.projectiles().size());

        GameWorld cooled = new GameWorld(emptyField(100, 6), new Random(1));
        for (int i = 0; i < 12; i++) cooled.step(TRIGGER_HAPPY);
        assertEquals(2, cooled.projectiles().size());
    }

    @Test
    void collidingWithAnAsteroidEndsTheGame() {
        GameWorld world = new GameWorld(emptyField(5, 0), new Random(1));
        world.addAsteroid(new Asteroid(new Vec2(260, 200), 40, 0, 0, 0));
        world.step(IDLE);
        assertTrue(world.isGameOver());
        long steps = world.steps();
        world.step(IDLE);
        assertEquals(steps, world.steps(), "a finished game does not advance");
        world.reset();
        assertFalse(world.isGameOver());
    }

    @Test
    void turnTowardsTakesShortestPathAndSnaps() {
        Ship ship = new Ship(new Vec2(0, 0), 48);
        ship.turnTowards(315); // shortest way is counter-clockwise
        assertEquals(357, ship.rotation(), 1e-9);
        for (int i = 0; i < 20; i++) ship.turnTowards(315);
        assertEquals(315, ship.rotation(), 1e-9);
        ship.turnTowards(316);
        assertEquals(316, ship.rotation(), 1e-9, "within one step it snaps instead of overshooting");
    }
}
