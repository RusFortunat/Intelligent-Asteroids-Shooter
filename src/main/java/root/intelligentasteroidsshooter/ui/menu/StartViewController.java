package root.intelligentasteroidsshooter.ui.menu;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import root.intelligentasteroidsshooter.ui.Navigator;
import root.intelligentasteroidsshooter.ui.View;
import root.intelligentasteroidsshooter.ui.common.Assets;
import root.intelligentasteroidsshooter.ui.common.Backgrounds;

/** Main menu: choose between single player and AI training. */
public class StartViewController {
    @FXML
    private Button singlePlayerButton;
    @FXML
    private ChoiceBox<String> languageChoice;
    @FXML
    private Pane startViewPane;
    @FXML
    private Label chooseMode;
    @FXML
    private Label language;

    @FXML
    public void initialize() {
        startViewPane.setBackground(Backgrounds.tiled(Assets.MOVING_STARS));
        chooseMode.setTextFill(Color.WHITE);
        // language selection is not implemented yet
        language.setVisible(false);
        languageChoice.setVisible(false);
    }

    @FXML
    protected void onSinglePlayerButtonClick() {
        Navigator.open(View.CHOOSE_FIGHTER, singlePlayerButton.getScene().getWindow());
    }

    @FXML
    protected void onTrainAIButtonClick() {
        Navigator.open(View.TRAINING, singlePlayerButton.getScene().getWindow());
    }
}
