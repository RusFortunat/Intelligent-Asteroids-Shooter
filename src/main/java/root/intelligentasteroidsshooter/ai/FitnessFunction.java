package root.intelligentasteroidsshooter.ai;

/** Scores one network; higher is better. Implementations must be thread-safe. */
@FunctionalInterface
public interface FitnessFunction {
    int evaluate(NeuralNetwork network);
}
