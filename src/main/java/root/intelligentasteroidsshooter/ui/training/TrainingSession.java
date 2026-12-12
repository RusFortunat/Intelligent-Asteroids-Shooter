package root.intelligentasteroidsshooter.ui.training;

import javafx.application.Platform;
import javafx.concurrent.Task;
import root.intelligentasteroidsshooter.ai.EvolutionaryTrainer;
import root.intelligentasteroidsshooter.ai.GenerationResult;
import root.intelligentasteroidsshooter.ai.SyntheticFitness;
import root.intelligentasteroidsshooter.persistence.TrainedNetworkRepository;

import java.sql.SQLException;
import java.util.function.Consumer;

/**
 * Trains a population on a background thread. Every finished generation is handed to {@code onGeneration} on the
 * FX thread; networks worth keeping are saved to the database from the background thread.
 */
public class TrainingSession {
    static final double MUTATION_RATE = 0.01;
    static final int EVALUATION_ITERATIONS = 1000;
    /** Save the best network when the average or the best score of a generation exceeds this. */
    static final int SAVE_THRESHOLD = 500;

    private final int populationSize;
    private final int generations;
    private final Consumer<GenerationResult> onGeneration;
    private final Runnable onFinished;
    private final TrainedNetworkRepository repository;
    private Task<Void> task;

    public TrainingSession(int populationSize, int generations, TrainedNetworkRepository repository,
                           Consumer<GenerationResult> onGeneration, Runnable onFinished) {
        this.populationSize = populationSize;
        this.generations = generations;
        this.repository = repository;
        this.onGeneration = onGeneration;
        this.onFinished = onFinished;
    }

    public void start() {
        task = new Task<>() {
            @Override
            protected Void call() {
                EvolutionaryTrainer trainer = new EvolutionaryTrainer(populationSize, MUTATION_RATE,
                        new SyntheticFitness(EVALUATION_ITERATIONS));
                for (int g = 0; g < generations && !isCancelled(); g++) {
                    GenerationResult result = trainer.runGeneration();
                    System.out.printf("Generation %d: average %.1f, best %d%n",
                            result.generation(), result.averageFitness(), result.bestFitness());
                    if (result.averageFitness() > SAVE_THRESHOLD || result.bestFitness() > SAVE_THRESHOLD) {
                        save(result);
                    }
                    if (!isCancelled()) Platform.runLater(() -> onGeneration.accept(result));
                }
                return null;
            }

            @Override
            protected void succeeded() { onFinished.run(); }

            @Override
            protected void failed() {
                System.err.println("Training failed: " + getException());
                onFinished.run();
            }
        };
        Thread thread = new Thread(task, "nn-training");
        thread.setDaemon(true);
        thread.start();
    }

    private void save(GenerationResult result) {
        try {
            repository.save(result.bestFitness(), result.best());
        } catch (SQLException e) {
            System.err.println("Could not save network: " + e.getMessage());
        }
    }

    /** Stops after the generation that is currently running; no further callbacks are made. */
    public void stop() {
        if (task != null) task.cancel(false);
    }

    public boolean isRunning() { return task != null && task.isRunning(); }
}
