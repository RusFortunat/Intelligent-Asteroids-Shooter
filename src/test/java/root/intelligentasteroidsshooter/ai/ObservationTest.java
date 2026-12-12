package root.intelligentasteroidsshooter.ai;

import org.junit.jupiter.api.Test;
import root.intelligentasteroidsshooter.game.Asteroid;
import root.intelligentasteroidsshooter.game.GameConfig;
import root.intelligentasteroidsshooter.game.GameWorld;
import root.intelligentasteroidsshooter.game.Vec2;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class ObservationTest {

    private static GameWorld emptyWorld() {
        return new GameWorld(new GameConfig(500, 400, 0, 0.0, 0, 5, 0, 1000, 48, 40, 80), new Random(1));
    }

    @Test
    void shipInTheCentreSeesNoEdgesAndNoAsteroids() {
        // ship at (250, 200) -> cell (2, 2) of a 5x4 grid; neighbours 1..3 and 1..3
        double[] obs = Observation.of(emptyWorld());
        assertEquals(Observation.SIZE, obs.length);
        for (int i = 0; i < 9; i++) assertEquals(0, obs[i], "cell " + i);
        assertEquals(0, obs[9]);
        assertEquals(0, obs[10]);
        assertEquals(0, obs[11]);
        assertEquals(1, obs[12], "row 3 is the last row of a 400 px high field");
    }

    @Test
    void asteroidToTheRightIsReportedInCell1() {
        GameWorld world = emptyWorld();
        world.addAsteroid(new Asteroid(new Vec2(300, 200), 40, 0, 0, 0)); // rounds to cell (3, 2)
        double[] obs = Observation.of(world);
        assertEquals(1, obs[1]);
        assertEquals(0, obs[5]);
    }
}
