package root.intelligentasteroidsshooter.ui.singleplayer;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import root.intelligentasteroidsshooter.game.Difficulty;
import root.intelligentasteroidsshooter.ui.common.Assets;
import root.intelligentasteroidsshooter.ui.common.Backgrounds;

/** Pick a ship, then a difficulty, to start a single-player game. */
public class ChooseFighterController {
    @FXML
    private AnchorPane chooseFighterPane;
    @FXML
    private VBox diffcultySelection;
    @FXML
    private Label chooseFighterText;
    @FXML
    private Label controls;
    @FXML
    private Label up;
    @FXML
    private Label down;
    @FXML
    private Label left;
    @FXML
    private Label right;
    @FXML
    private Label space;
    @FXML
    private Label difficultyLabel;
    @FXML
    private Button pepeButton;

    private String chosenShip;

    @FXML
    public void initialize() {
        chooseFighterPane.setBackground(Backgrounds.tiled(Assets.DEEP_SPACE));
        for (Label l : new Label[]{chooseFighterText, controls, up, down, left, right, space}) {
            l.setTextFill(Color.WHITE);
        }
        diffcultySelection.setBackground(Backgrounds.color(Color.GAINSBORO));
        diffcultySelection.setVisible(false);
        diffcultySelection.setAlignment(Pos.CENTER);
        diffcultySelection.setSpacing(10);
        diffcultySelection.setPadding(new Insets(10));
        difficultyLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
    }

    // ---- ship ----

    @FXML
    protected void onSTButtonClick() { chooseShip(Assets.ENTERPRISE); }

    @FXML
    protected void onSWButtonClick() { chooseShip(Assets.FALCON); }

    @FXML
    protected void onPepeButtonClick() { chooseShip(Assets.PEPE); }

    private void chooseShip(String image) {
        chosenShip = image;
        diffcultySelection.setVisible(true);
    }

    // ---- difficulty ----

    @FXML
    protected void onEasyClick() { start(Difficulty.NO_SWEAT); }

    @FXML
    protected void onNormalClick() { start(Difficulty.SURVIVAL); }

    @FXML
    protected void onHardClick() { start(Difficulty.EXTREME); }

    private void start(Difficulty difficulty) {
        new SinglePlayerGame(chosenShip, difficulty).start(pepeButton.getScene().getWindow());
    }
}
