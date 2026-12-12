package root.intelligentasteroidsshooter.ai;

import java.util.concurrent.ThreadLocalRandom;

/**
 * The original training signal: instead of playing the game, feed the network random observations and reward
 * actions that move away from asteroids (+1, else -5) and away from the edges (+1, else -5).
 */
public class SyntheticFitness implements FitnessFunction {
    private static final int PUNISH = -5;
    private static final int REWARD = 1;

    private final int iterations;

    public SyntheticFitness(int iterations) {
        this.iterations = iterations;
    }

    @Override
    public int evaluate(NeuralNetwork network) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        int score = 0;
        for (int it = 0; it < iterations; it++) {
            double[] input = new double[Observation.SIZE];
            for (int k = 0; k < 9; k++) {
                if (rng.nextBoolean()) input[k] = rng.nextInt(0, 2); // occupied in ~25% of cases
            }
            input[rng.nextBoolean() ? 9 : 11] = 1;
            input[rng.nextBoolean() ? 10 : 12] = 1;

            int action = network.forward(input);

            score += input[action + 1] == 1 ? PUNISH : REWARD;

            boolean towardsEdge = (input[9] == 1 && (action == 3 || action == 4 || action == 5))
                    || (input[10] == 1 && (action == 5 || action == 6 || action == 7))
                    || (input[11] == 1 && (action == 0 || action == 1 || action == 7))
                    || (input[12] == 1 && (action == 1 || action == 2 || action == 3));
            score += towardsEdge ? PUNISH : REWARD;
        }
        return score;
    }
}
