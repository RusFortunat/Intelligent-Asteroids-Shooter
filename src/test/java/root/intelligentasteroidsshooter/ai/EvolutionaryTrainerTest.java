package root.intelligentasteroidsshooter.ai;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class EvolutionaryTrainerTest {

    @ParameterizedTest
    @ValueSource(ints = {1, 3, 7, 10, 101, 1000})
    void populationSizeIsPreserved(int size) {
        EvolutionaryTrainer trainer = new EvolutionaryTrainer(size, 0.01, n -> 0);
        for (int g = 0; g < 3; g++) trainer.runGeneration();
        assertEquals(size, trainer.populationSize());
        assertEquals(3, trainer.generation());
    }

    @Test
    void reportsTheBestNetworkAsEvaluated() {
        // fitness = how strongly the network prefers action 0 on an empty observation
        FitnessFunction preferAction0 = n -> (int) (1000 * n.probabilities(new double[Observation.SIZE])[0]);
        EvolutionaryTrainer trainer = new EvolutionaryTrainer(50, 0.05, preferAction0);
        GenerationResult r = trainer.runGeneration();
        assertEquals(r.bestFitness(), preferAction0.evaluate(r.best()), "best is a snapshot taken before mutation");
        assertTrue(r.bestFitness() >= r.averageFitness());
    }

    @Test
    void evolutionImprovesASimpleObjective() {
        FitnessFunction preferAction0 = n -> (int) (1000 * n.probabilities(new double[Observation.SIZE])[0]);
        EvolutionaryTrainer trainer = new EvolutionaryTrainer(200, 0.05, preferAction0);
        double first = trainer.runGeneration().averageFitness();
        GenerationResult last = null;
        for (int g = 0; g < 30; g++) last = trainer.runGeneration();
        assertTrue(last.averageFitness() > first + 100,
                "average went from " + first + " to " + last.averageFitness());
    }

    @Test
    void syntheticFitnessRewardsAvoidingAsteroidsAndEdges() {
        int iterations = 1000;
        int score = new SyntheticFitness(iterations).evaluate(NeuralNetwork.random(Observation.SIZE, 16, 8));
        assertTrue(score <= 2 * iterations && score >= -10 * iterations);
    }
}
