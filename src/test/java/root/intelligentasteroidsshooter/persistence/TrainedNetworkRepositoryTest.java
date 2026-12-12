package root.intelligentasteroidsshooter.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import root.intelligentasteroidsshooter.ai.NeuralNetwork;
import root.intelligentasteroidsshooter.ai.Observation;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TrainedNetworkRepositoryTest {
    @TempDir
    Path dir;

    @Test
    void savesLoadsAndListsNetworksByScore() throws Exception {
        TrainedNetworkRepository repo = new TrainedNetworkRepository("jdbc:h2:" + dir.resolve("nns").toAbsolutePath());
        NeuralNetwork a = NeuralNetwork.random(Observation.SIZE, 16, 8);
        NeuralNetwork b = NeuralNetwork.random(Observation.SIZE, 16, 8);

        assertTrue(repo.save(700, a));
        assertTrue(repo.save(900, b));
        assertFalse(repo.save(700, b), "a score that is already stored is not overwritten");
        assertEquals(List.of(900, 700), repo.scores());

        NeuralNetwork loaded = repo.load(700).orElseThrow();
        double[] input = new double[Observation.SIZE];
        input[3] = 1;
        assertArrayEquals(a.probabilities(input), loaded.probabilities(input), 0.0,
                "the loaded network has the saved parameters, not zeros");
        assertTrue(repo.load(123).isEmpty());

        repo.remove(700);
        assertEquals(List.of(900), repo.scores());
    }
}
