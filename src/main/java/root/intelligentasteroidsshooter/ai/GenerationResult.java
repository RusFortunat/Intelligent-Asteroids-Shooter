package root.intelligentasteroidsshooter.ai;

/**
 * Outcome of one generation.
 *
 * @param generation     1-based generation number
 * @param averageFitness mean fitness of the evaluated population
 * @param bestFitness    fitness of the best network
 * @param best           copy of the best network as it was evaluated (safe to use from any thread)
 */
public record GenerationResult(int generation, double averageFitness, int bestFitness, NeuralNetwork best) {}
