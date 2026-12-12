package root.intelligentasteroidsshooter.ai;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class NeuralNetworkTest {
    private static final double[] INPUT = {1, 0, 0, 1, 0, 0, 1, 0, 0, 1, 0, 0, 1};

    private static NeuralNetwork random() {
        return NeuralNetwork.random(Observation.SIZE, 16, 8);
    }

    @Test
    void probabilitiesFormADistributionAndActionsAreInRange() {
        NeuralNetwork n = random();
        double[] p = n.probabilities(INPUT);
        assertEquals(8, p.length);
        assertEquals(1.0, IntStream.range(0, 8).mapToDouble(i -> p[i]).sum(), 1e-9);
        for (int i = 0; i < 1000; i++) {
            int a = n.forward(INPUT);
            assertTrue(a >= 0 && a < 8);
        }
    }

    @Test
    void zeroNetworkIsUniform() {
        double[] p = new NeuralNetwork(Observation.SIZE, 16, 8).probabilities(INPUT);
        for (double v : p) assertEquals(1.0 / 8, v, 1e-12);
    }

    @Test
    void csvRoundTripPreservesBehaviour() {
        NeuralNetwork n = random();
        List<String> csv = n.toCsv();
        NeuralNetwork loaded = NeuralNetwork.fromCsv(csv.get(0), csv.get(1), csv.get(2), csv.get(3));
        assertEquals(n.inputSize(), loaded.inputSize());
        assertEquals(n.hiddenSize(), loaded.hiddenSize());
        assertEquals(n.outputSize(), loaded.outputSize());
        assertArrayEquals(n.probabilities(INPUT), loaded.probabilities(INPUT), 0.0);
    }

    @Test
    void fromCsvRejectsInconsistentSizes() {
        assertThrows(IllegalArgumentException.class, () -> NeuralNetwork.fromCsv("1,2,3,", "1,2,", "1,", "1,"));
    }

    @Test
    void copyIsIndependent() {
        NeuralNetwork n = random();
        NeuralNetwork c = n.copy();
        double[] before = c.probabilities(INPUT);
        n.mutate(1.0);
        assertArrayEquals(before, c.probabilities(INPUT), 0.0);
        assertNotEquals(n.toCsv(), c.toCsv());
    }

    @Test
    void crossoverTakesEveryParameterFromAParent() {
        NeuralNetwork zeros = new NeuralNetwork(Observation.SIZE, 16, 8);
        List<String> onesCsv = zeros.toCsv();
        onesCsv.replaceAll(s -> s.replace("0.0", "1.0"));
        NeuralNetwork ones = NeuralNetwork.fromCsv(onesCsv.get(0), onesCsv.get(1), onesCsv.get(2), onesCsv.get(3));

        NeuralNetwork child = NeuralNetwork.crossover(zeros, ones);
        String all = String.join("", child.toCsv());
        for (String v : all.split(",")) assertTrue(v.equals("0.0") || v.equals("1.0"), v);
        assertTrue(all.contains("0.0") && all.contains("1.0"), "both parents contribute");
    }
}
