package root.intelligentasteroidsshooter.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.random.RandomGenerator;

/**
 * The complete game state and rules, independent of JavaFX so it can run headless (tests, training) as well as
 * behind a renderer. Not thread-safe: use one world per thread.
 */
public class GameWorld {
    private final GameConfig config;
    private final RandomGenerator random;

    private Ship ship;
    private final List<Asteroid> asteroids = new ArrayList<>();
    private final List<Projectile> projectiles = new ArrayList<>();
    private int score;
    private long steps;
    private long lastShotStep;
    private boolean gameOver;

    public GameWorld(GameConfig config, RandomGenerator random) {
        this.config = config;
        this.random = random;
        reset();
    }

    public void reset() {
        ship = new Ship(new Vec2(config.width() / 2.0, config.height() / 2.0), config.shipSize());
        asteroids.clear();
        projectiles.clear();
        score = 0;
        steps = 0;
        lastShotStep = Long.MIN_VALUE / 2;
        gameOver = false;
        while (asteroids.size() < config.initialAsteroids()) {
            Asteroid a = randomAsteroid();
            if (!a.collides(ship)) asteroids.add(a);
        }
    }

    /** Advances the game by one step. Does nothing once the game is over. */
    public void step(Pilot pilot) {
        if (gameOver) return;
        steps++;

        if (pilot.steer(this)) fire();

        double w = config.width(), h = config.height();
        ship.move(w, h);
        asteroids.forEach(a -> a.move(w, h));
        projectiles.forEach(p -> p.move(w, h));

        for (Projectile p : projectiles) {
            for (Asteroid a : asteroids) {
                if (p.isAlive() && a.isAlive() && p.collides(a)) {
                    p.kill();
                    a.kill();
                    score += config.asteroidValue();
                }
            }
        }
        projectiles.removeIf(p -> !p.isAlive());
        asteroids.removeIf(a -> !a.isAlive());

        if (random.nextDouble() < config.spawnChance()) {
            Asteroid a = randomAsteroid();
            if (!a.collides(ship)) asteroids.add(a);
        }

        for (Asteroid a : asteroids) {
            if (ship.collides(a)) {
                gameOver = true;
                break;
            }
        }
    }

    private void fire() {
        if (projectiles.size() >= config.maxProjectiles()) return;
        if (steps - lastShotStep < config.shotCooldownSteps()) return;
        lastShotStep = steps;
        projectiles.add(new Projectile(ship.nose(), ship.rotation()));
    }

    /** New asteroids appear in the corners of the field, away from the ship which starts in the centre. */
    private Asteroid randomAsteroid() {
        double x = Entity.wrap(random.nextDouble(-config.width() / 4.0, config.width() / 4.0), config.width());
        double y = Entity.wrap(random.nextDouble(-config.height() / 4.0, config.height() / 4.0), config.height());
        double size = random.nextDouble(config.minAsteroidSize(), config.maxAsteroidSize());
        double rotation = random.nextInt(360);
        double speed = 0.05 * (1 + random.nextInt(10) + config.extraAsteroidBoosts());
        double spin = 0.5 - random.nextDouble();
        return new Asteroid(new Vec2(x, y), size, rotation, speed, spin);
    }

    /** Adds an asteroid directly; meant for tests and scripted scenarios. */
    public void addAsteroid(Asteroid asteroid) { asteroids.add(asteroid); }

    public GameConfig config() { return config; }

    public RandomGenerator random() { return random; }

    public Ship ship() { return ship; }

    public List<Asteroid> asteroids() { return Collections.unmodifiableList(asteroids); }

    public List<Projectile> projectiles() { return Collections.unmodifiableList(projectiles); }

    public int score() { return score; }

    public long steps() { return steps; }

    public boolean isGameOver() { return gameOver; }
}
