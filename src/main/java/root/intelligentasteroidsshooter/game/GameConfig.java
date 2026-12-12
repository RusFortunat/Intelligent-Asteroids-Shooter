package root.intelligentasteroidsshooter.game;

/**
 * Rules of one game. Sizes are in world units (pixels), times in simulation steps (60 per second).
 *
 * @param width                width of the playing field
 * @param height               height of the playing field
 * @param initialAsteroids     asteroids placed on reset
 * @param spawnChance          probability of a new asteroid per step
 * @param extraAsteroidBoosts  extra accelerations given to each asteroid (difficulty)
 * @param maxProjectiles       projectiles that may be in flight at once
 * @param shotCooldownSteps    minimum steps between two shots
 * @param asteroidValue        points per destroyed asteroid
 * @param shipSize             displayed ship size
 * @param minAsteroidSize      smallest displayed asteroid size
 * @param maxAsteroidSize      largest displayed asteroid size
 */
public record GameConfig(
        int width,
        int height,
        int initialAsteroids,
        double spawnChance,
        int extraAsteroidBoosts,
        int maxProjectiles,
        int shotCooldownSteps,
        int asteroidValue,
        double shipSize,
        double minAsteroidSize,
        double maxAsteroidSize) {

    public static final int WIDTH = 500;
    public static final int HEIGHT = 400;
    public static final int STEPS_PER_SECOND = 60;

    /** Game played by a human at the given difficulty. */
    public static GameConfig singlePlayer(Difficulty difficulty) {
        return new GameConfig(WIDTH, HEIGHT, 5, difficulty.spawnChance(), difficulty.extraAsteroidBoosts(),
                10, 6, 1000, 48, 40, 80);
    }

    /** Game played by a neural network: it fires whenever it can. */
    public static GameConfig aiPlayer() {
        return new GameConfig(WIDTH, HEIGHT, 5, 0.01, 0, 5, 0, 1000, 48, 40, 80);
    }
}
