package root.intelligentasteroidsshooter.ui.training;

import javafx.scene.layout.Pane;
import javafx.scene.text.Text;
import root.intelligentasteroidsshooter.ai.NeuralPilot;
import root.intelligentasteroidsshooter.game.GameConfig;
import root.intelligentasteroidsshooter.game.GameWorld;
import root.intelligentasteroidsshooter.ui.common.Assets;
import root.intelligentasteroidsshooter.ui.common.GameLoop;
import root.intelligentasteroidsshooter.ui.common.GameRenderer;
import root.intelligentasteroidsshooter.ui.common.Hud;

import java.util.Random;
import java.util.function.IntConsumer;

/** Shows a {@link NeuralPilot} playing game after game in a pane. Runs on the FX thread. */
public class NetworkDemo {
    private final Pane pane;
    private final NeuralPilot pilot;
    private final IntConsumer onGameOver;
    private final GameWorld world = new GameWorld(GameConfig.aiPlayer(), new Random());
    private final GameRenderer renderer;
    private final GameLoop loop;
    private final Text points = Hud.label(10, 30, "Points: 0");
    private int gamesPlayed;

    /** @param onGameOver receives the score of every finished game */
    public NetworkDemo(Pane pane, NeuralPilot pilot, IntConsumer onGameOver) {
        this.pane = pane;
        this.pilot = pilot;
        this.onGameOver = onGameOver;
        this.renderer = new GameRenderer(pane, Assets.image(Assets.FALCON), Assets.image(Assets.ASTEROID));
        this.loop = new GameLoop(this::step, this::render);
    }

    public void start() {
        pane.getChildren().add(points);
        pilot.onReset();
        loop.start();
    }

    public void stop() {
        loop.stop();
        renderer.clear();
        pane.getChildren().remove(points);
    }

    private void step() {
        world.step(pilot);
        if (world.isGameOver()) {
            gamesPlayed++;
            onGameOver.accept(world.score());
            world.reset();
            pilot.onReset();
        }
    }

    private void render() {
        renderer.render(world);
        points.setText("Points: " + world.score());
    }

    public int gamesPlayed() { return gamesPlayed; }
}
