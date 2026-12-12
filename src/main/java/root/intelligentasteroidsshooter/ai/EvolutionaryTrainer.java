package root.intelligentasteroidsshooter.ai;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Evolutionary search over a population of networks:
 * <ol>
 *   <li>evaluate every network (in parallel),</li>
 *   <li>keep the best quarter,</li>
 *   <li>refill the population with children made by crossover of networks from the top 10%,</li>
 *   <li>mutate the survivors.</li>
 * </ol>
 * Not thread-safe: call {@link #runGeneration()} from one thread at a time.
 */
public class EvolutionaryTrainer {
    public static final int HIDDEN_SIZE = 16;
    public static final int OUTPUT_SIZE = 8;

    private static final double SURVIVOR_FRACTION = 0.25;
    private static final double PARENT_FRACTION = 0.1;

    /**
     * Evaluates networks in parallel on half of the cores, so the UI thread (and the GC) keep enough headroom for a
     * steady frame rate. Its worker threads are daemons, so it never keeps the application alive.
     */
    private static final ForkJoinPool EVALUATION_POOL =
            new ForkJoinPool(Math.max(1, Runtime.getRuntime().availableProcessors() / 2));

    private final List<NeuralNetwork> population = new ArrayList<>();
    private final int populationSize;
    private final double mutationRate;
    private final FitnessFunction fitness;
    private int generation;

    public EvolutionaryTrainer(int populationSize, double mutationRate, FitnessFunction fitness) {
        if (populationSize < 1) throw new IllegalArgumentException("populationSize must be positive");
        this.populationSize = populationSize;
        this.mutationRate = mutationRate;
        this.fitness = fitness;
        for (int i = 0; i < populationSize; i++) {
            population.add(NeuralNetwork.random(Observation.SIZE, HIDDEN_SIZE, OUTPUT_SIZE));
        }
    }

    public GenerationResult runGeneration() {
        EVALUATION_POOL.submit(() -> population.parallelStream().forEach(n -> n.setFitness(fitness.evaluate(n))))
                .join();

        population.sort(Comparator.comparingInt(NeuralNetwork::fitness).reversed());
        double average = population.stream().mapToInt(NeuralNetwork::fitness).average().orElse(0);
        NeuralNetwork best = population.get(0).copy();
        generation++;

        int survivors = Math.max(1, (int) (SURVIVOR_FRACTION * populationSize));
        int parents = Math.max(1, Math.min(survivors, (int) (PARENT_FRACTION * populationSize)));
        population.subList(survivors, population.size()).clear();

        ThreadLocalRandom rng = ThreadLocalRandom.current();
        List<NeuralNetwork> children = new ArrayList<>(populationSize - survivors);
        while (survivors + children.size() < populationSize) {
            children.add(NeuralNetwork.crossover(population.get(rng.nextInt(parents)), population.get(rng.nextInt(parents))));
        }
        population.forEach(n -> n.mutate(mutationRate));
        population.addAll(children);

        return new GenerationResult(generation, average, best.fitness(), best);
    }

    public int generation() { return generation; }

    public int populationSize() { return population.size(); }
}
