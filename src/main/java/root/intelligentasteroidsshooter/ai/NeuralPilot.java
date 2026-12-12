package root.intelligentasteroidsshooter.ai;

import root.intelligentasteroidsshooter.game.GameWorld;
import root.intelligentasteroidsshooter.game.Pilot;
import root.intelligentasteroidsshooter.game.Ship;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Lets a network fly the ship. Every few steps it picks a direction and brakes; in between it turns towards that
 * direction and accelerates. It always fires.
 *
 * <p>The network can be swapped from another thread with {@link #setNetwork}; the new one takes over at the next
 * reset so that one game is always played by one network.
 */
public class NeuralPilot implements Pilot {
    private final AtomicReference<NeuralNetwork> pending = new AtomicReference<>();
    private final int minDecisionSteps;
    private final int maxDecisionSteps;

    private NeuralNetwork network;
    private int action;
    private int stepsUntilDecision;

    /**
     * @param minDecisionSteps fewest steps between two decisions
     * @param maxDecisionSteps most steps between two decisions
     */
    public NeuralPilot(NeuralNetwork network, int minDecisionSteps, int maxDecisionSteps) {
        this.network = network;
        this.minDecisionSteps = minDecisionSteps;
        this.maxDecisionSteps = maxDecisionSteps;
    }

    /** Uses {@code next} from the next game on. May be called from any thread. */
    public void setNetwork(NeuralNetwork next) { pending.set(next); }

    @Override
    public void onReset() {
        NeuralNetwork next = pending.getAndSet(null);
        if (next != null) network = next;
        stepsUntilDecision = 0;
    }

    @Override
    public boolean steer(GameWorld world) {
        Ship ship = world.ship();
        if (stepsUntilDecision <= 0) {
            stepsUntilDecision = world.random().nextInt(minDecisionSteps, maxDecisionSteps + 1);
            action = network.forward(Observation.of(world));
            for (int k = 0; k < 5; k++) ship.decelerate(); // slow down before turning
        } else {
            stepsUntilDecision--;
            ship.turnTowards(action * 45.0);
            ship.accelerate();
        }
        return true;
    }

    public NeuralNetwork network() { return network; }
}
