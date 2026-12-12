package root.intelligentasteroidsshooter.ui.singleplayer;

import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.stage.Window;
import root.intelligentasteroidsshooter.game.Difficulty;
import root.intelligentasteroidsshooter.game.GameConfig;
import root.intelligentasteroidsshooter.game.GameWorld;
import root.intelligentasteroidsshooter.ui.Navigator;
import root.intelligentasteroidsshooter.ui.View;
import root.intelligentasteroidsshooter.ui.common.Assets;
import root.intelligentasteroidsshooter.ui.common.Backgrounds;
import root.intelligentasteroidsshooter.ui.common.GameLoop;
import root.intelligentasteroidsshooter.ui.common.GameRenderer;
import root.intelligentasteroidsshooter.ui.common.Hud;

import java.util.Random;

/** A single-player game window. When the ship is hit it closes and opens the game-over screen. */
public class SinglePlayerGame {
    private final String shipImage;
    private final Difficulty difficulty;
    private final GameWorld world;

    private Stage stage;
    private GameLoop loop;
    private GameRenderer renderer;
    private Text points;

    public SinglePlayerGame(String shipImage, Difficulty difficulty) {
        this.shipImage = shipImage;
        this.difficulty = difficulty;
        this.world = new GameWorld(GameConfig.singlePlayer(difficulty), new Random());
    }

    /** Opens the game window and closes {@code from}. */
    public void start(Window from) {
        Pane pane = new Pane();
        pane.setPrefSize(GameConfig.WIDTH, GameConfig.HEIGHT);
        pane.setBackground(Backgrounds.tiled(Assets.GAME_BACKGROUND));
        // without a clip, objects crossing the edge would make the window grow past the background
        pane.setClip(new Rectangle(GameConfig.WIDTH, GameConfig.HEIGHT));
        points = Hud.label(10, 20, "Points: 0");
        Text difficultyLabel = Hud.label(0, 20, "Difficulty: " + difficulty.label());
        difficultyLabel.setX(GameConfig.WIDTH - difficultyLabel.getLayoutBounds().getWidth() - 10); // right-aligned
        pane.getChildren().addAll(points, difficultyLabel);

        stage = Navigator.open(pane, from);
        KeyboardPilot pilot = new KeyboardPilot(stage.getScene());
        renderer = new GameRenderer(pane, Assets.image(shipImage), Assets.image(Assets.ASTEROID));
        loop = new GameLoop(() -> world.step(pilot), this::render);
        stage.setOnHidden(e -> loop.stop());
        loop.start();
    }

    private void render() {
        renderer.render(world);
        points.setText("Points: " + world.score());
        if (world.isGameOver()) {
            loop.stop();
            GameOverController gameOver = Navigator.open(View.GAME_OVER, stage);
            gameOver.showResult(world.score());
        }
    }
}
