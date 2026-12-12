package root.intelligentasteroidsshooter.ai;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.random.RandomGenerator;

/**
 * Two-layer fully connected network that maps an {@link Observation} to a probability distribution over the
 * eight flight directions. Parameters are updated by {@link EvolutionaryTrainer}, not by backpropagation.
 *
 * <p>{@link #forward} keeps no state, so one network can be evaluated from several threads; {@link #mutate}
 * must not run while another thread uses the network (hand out a {@link #copy()} instead).
 */
public class NeuralNetwork {
    private final int inputSize;
    private final int hiddenSize;
    private final int outputSize;
    private final double[][] firstLayerWeights;
    private final double[] firstLayerBiases;
    private final double[][] secondLayerWeights;
    private final double[] secondLayerBiases;

    private volatile int fitness;

    /** All parameters zero. */
    public NeuralNetwork(int inputSize, int hiddenSize, int outputSize) {
        this.inputSize = inputSize;
        this.hiddenSize = hiddenSize;
        this.outputSize = outputSize;
        this.firstLayerWeights = new double[hiddenSize][inputSize];
        this.firstLayerBiases = new double[hiddenSize];
        this.secondLayerWeights = new double[outputSize][hiddenSize];
        this.secondLayerBiases = new double[outputSize];
    }

    /** Parameters drawn uniformly from [-1, 1). */
    public static NeuralNetwork random(int inputSize, int hiddenSize, int outputSize) {
        NeuralNetwork n = new NeuralNetwork(inputSize, hiddenSize, outputSize);
        RandomGenerator rng = ThreadLocalRandom.current();
        n.forEachParameter((v) -> rng.nextDouble(-1.0, 1.0));
        return n;
    }

    /** Uniform crossover: every parameter is taken from one of the two parents at random. */
    public static NeuralNetwork crossover(NeuralNetwork p1, NeuralNetwork p2) {
        NeuralNetwork child = new NeuralNetwork(p1.inputSize, p1.hiddenSize, p1.outputSize);
        RandomGenerator rng = ThreadLocalRandom.current();
        for (int i = 0; i < child.hiddenSize; i++) {
            child.firstLayerBiases[i] = (rng.nextBoolean() ? p1 : p2).firstLayerBiases[i];
            for (int j = 0; j < child.inputSize; j++) {
                child.firstLayerWeights[i][j] = (rng.nextBoolean() ? p1 : p2).firstLayerWeights[i][j];
            }
        }
        for (int i = 0; i < child.outputSize; i++) {
            child.secondLayerBiases[i] = (rng.nextBoolean() ? p1 : p2).secondLayerBiases[i];
            for (int j = 0; j < child.hiddenSize; j++) {
                child.secondLayerWeights[i][j] = (rng.nextBoolean() ? p1 : p2).secondLayerWeights[i][j];
            }
        }
        return child;
    }

    public NeuralNetwork copy() {
        NeuralNetwork c = new NeuralNetwork(inputSize, hiddenSize, outputSize);
        for (int i = 0; i < hiddenSize; i++) c.firstLayerWeights[i] = firstLayerWeights[i].clone();
        for (int i = 0; i < outputSize; i++) c.secondLayerWeights[i] = secondLayerWeights[i].clone();
        System.arraycopy(firstLayerBiases, 0, c.firstLayerBiases, 0, hiddenSize);
        System.arraycopy(secondLayerBiases, 0, c.secondLayerBiases, 0, outputSize);
        c.fitness = fitness;
        return c;
    }

    /**
     * Probability of each action for the given input.
     *
     * <p>Note: each unit sums {@code ReLU(w*x + b)} over its inputs (the bias is added per input) rather than
     * computing {@code ReLU(sum(w*x) + b)}. That is how all saved networks were trained, so it is kept as is;
     * revisiting it belongs to the training-improvement work.
     */
    public double[] probabilities(double[] input) {
        double[] hidden = new double[hiddenSize];
        for (int i = 0; i < hiddenSize; i++) {
            double sum = 0;
            for (int j = 0; j < inputSize; j++) {
                double activation = firstLayerWeights[i][j] * input[j] + firstLayerBiases[i];
                if (activation > 0) sum += activation;
            }
            hidden[i] = sum;
        }
        double[] output = new double[outputSize];
        double total = 0;
        for (int i = 0; i < outputSize; i++) {
            double sum = 0;
            for (int j = 0; j < hiddenSize; j++) {
                double activation = secondLayerWeights[i][j] * hidden[j] + secondLayerBiases[i];
                if (activation > 0) sum += activation;
            }
            output[i] = Math.exp(sum);
            total += output[i];
        }
        for (int i = 0; i < outputSize; i++) output[i] /= total;
        return output;
    }

    /** Samples an action from {@link #probabilities}. */
    public int forward(double[] input) {
        double[] p = probabilities(input);
        double dice = ThreadLocalRandom.current().nextDouble();
        double sum = 0;
        for (int i = 0; i < outputSize; i++) {
            sum += p[i];
            if (sum >= dice) return i;
        }
        return outputSize - 1; // guards against rounding when the probabilities sum to slightly less than 1
    }

    /** Adds Gaussian noise with standard deviation {@code rate} to every parameter. */
    public void mutate(double rate) {
        RandomGenerator rng = ThreadLocalRandom.current();
        forEachParameter((v) -> v + rate * rng.nextGaussian());
    }

    private void forEachParameter(java.util.function.DoubleUnaryOperator f) {
        for (int i = 0; i < hiddenSize; i++) {
            firstLayerBiases[i] = f.applyAsDouble(firstLayerBiases[i]);
            for (int j = 0; j < inputSize; j++) firstLayerWeights[i][j] = f.applyAsDouble(firstLayerWeights[i][j]);
        }
        for (int i = 0; i < outputSize; i++) {
            secondLayerBiases[i] = f.applyAsDouble(secondLayerBiases[i]);
            for (int j = 0; j < hiddenSize; j++) secondLayerWeights[i][j] = f.applyAsDouble(secondLayerWeights[i][j]);
        }
    }

    // ---- persistence: the CSV format stored in the trained-networks database ----

    /** First-layer weights, first-layer biases, second-layer weights, second-layer biases, as CSV strings. */
    public List<String> toCsv() {
        StringBuilder w1 = new StringBuilder(), b1 = new StringBuilder();
        StringBuilder w2 = new StringBuilder(), b2 = new StringBuilder();
        for (int i = 0; i < hiddenSize; i++) for (int j = 0; j < inputSize; j++) w1.append(firstLayerWeights[i][j]).append(',');
        for (int i = 0; i < hiddenSize; i++) b1.append(firstLayerBiases[i]).append(',');
        for (int i = 0; i < outputSize; i++) for (int j = 0; j < hiddenSize; j++) w2.append(secondLayerWeights[i][j]).append(',');
        for (int i = 0; i < outputSize; i++) b2.append(secondLayerBiases[i]).append(',');
        return new ArrayList<>(List.of(w1.toString(), b1.toString(), w2.toString(), b2.toString()));
    }

    /** Inverse of {@link #toCsv()}; layer sizes are derived from the number of values. */
    public static NeuralNetwork fromCsv(String w1Csv, String b1Csv, String w2Csv, String b2Csv) {
        double[] w1 = parse(w1Csv), b1 = parse(b1Csv), w2 = parse(w2Csv), b2 = parse(b2Csv);
        int hidden = b1.length, output = b2.length;
        if (hidden == 0 || output == 0 || w1.length % hidden != 0 || w2.length != hidden * output) {
            throw new IllegalArgumentException("Inconsistent network parameters");
        }
        int input = w1.length / hidden;
        NeuralNetwork n = new NeuralNetwork(input, hidden, output);
        for (int i = 0; i < hidden; i++) {
            n.firstLayerBiases[i] = b1[i];
            System.arraycopy(w1, i * input, n.firstLayerWeights[i], 0, input);
        }
        for (int i = 0; i < output; i++) {
            n.secondLayerBiases[i] = b2[i];
            System.arraycopy(w2, i * hidden, n.secondLayerWeights[i], 0, hidden);
        }
        return n;
    }

    private static double[] parse(String csv) {
        return Arrays.stream(csv.split(",")).map(String::trim).filter(s -> !s.isEmpty())
                .mapToDouble(Double::parseDouble).toArray();
    }

    public int fitness() { return fitness; }

    public void setFitness(int fitness) { this.fitness = fitness; }

    public int inputSize() { return inputSize; }

    public int hiddenSize() { return hiddenSize; }

    public int outputSize() { return outputSize; }
}
