package root.intelligentasteroidsshooter.ui.common;

import javafx.animation.AnimationTimer;
import root.intelligentasteroidsshooter.game.GameConfig;

/**
 * Runs the simulation at a fixed {@value GameConfig#STEPS_PER_SECOND} steps per second regardless of the screen's
 * refresh rate, then renders once per frame.
 */
public class GameLoop extends AnimationTimer {
    private static final long STEP_NANOS = 1_000_000_000L / GameConfig.STEPS_PER_SECOND;
    private static final int MAX_STEPS_PER_FRAME = 5; // after a stall, skip ahead instead of fast-forwarding

    private final Runnable step;
    private final Runnable render;
    private long last = -1;
    private long accumulated;

    public GameLoop(Runnable step, Runnable render) {
        this.step = step;
        this.render = render;
    }

    @Override
    public void start() {
        last = -1;
        accumulated = 0;
        super.start();
    }

    @Override
    public void handle(long now) {
        if (last < 0) {
            last = now;
            accumulated = STEP_NANOS; // take one step on the first frame
        } else {
            accumulated += now - last;
            last = now;
        }
        int steps = 0;
        while (accumulated >= STEP_NANOS && steps < MAX_STEPS_PER_FRAME) {
            step.run();
            accumulated -= STEP_NANOS;
            steps++;
        }
        if (steps == MAX_STEPS_PER_FRAME) accumulated = 0;
        render.run();
    }
}
