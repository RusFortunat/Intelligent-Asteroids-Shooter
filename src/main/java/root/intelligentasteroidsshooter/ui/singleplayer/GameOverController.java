package root.intelligentasteroidsshooter.ui.singleplayer;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import root.intelligentasteroidsshooter.persistence.HighScore;
import root.intelligentasteroidsshooter.persistence.HighScoreRepository;
import root.intelligentasteroidsshooter.persistence.HighScores;
import root.intelligentasteroidsshooter.ui.Navigator;
import root.intelligentasteroidsshooter.ui.View;
import root.intelligentasteroidsshooter.ui.common.Assets;
import root.intelligentasteroidsshooter.ui.common.Backgrounds;

import java.sql.SQLException;

/** Shows the final score and the record table, lets a new record holder enter a name, and offers a new game. */
public class GameOverController {
    @FXML
    private AnchorPane restartPane;
    @FXML
    private Label scoreText;
    @FXML
    private Label recordTableLabel;
    @FXML
    private Label yourName;
    @FXML
    private Label question;
    @FXML
    private HBox newRecord;
    @FXML
    private TextField recordName;
    @FXML
    private TableView<HighScore> recordTable;
    @FXML
    private Button yesButton;

    private final HighScores highScores = new HighScores(new HighScoreRepository());
    private HighScoreTable table;
    private int score;

    @FXML
    public void initialize() {
        restartPane.setBackground(Backgrounds.tiled(Assets.MOVING_STARS));
        for (Label l : new Label[]{recordTableLabel, scoreText, yourName, question}) l.setTextFill(Color.WHITE);
        table = new HighScoreTable(recordTable);
        newRecord.setVisible(false);
        recordName.setOnAction(e -> submitName()); // Enter
    }

    /** Called right after the window opens. */
    public void showResult(int score) {
        this.score = score;
        scoreText.setText("Final score: " + score);
        try {
            table.show(highScores.top(), null);
            newRecord.setVisible(highScores.qualifies(score));
        } catch (SQLException e) {
            System.err.println("Could not read the record table: " + e.getMessage());
        }
    }

    private void submitName() {
        String name = recordName.getText();
        try {
            if (!highScores.isNameAvailable(name)) {
                recordName.selectAll(); // empty or taken: let the player try another one
                return;
            }
            HighScore entry = highScores.submit(name, score);
            recordName.setEditable(false);
            recordName.setOnAction(null);
            table.show(highScores.top(), entry.id());
        } catch (SQLException e) {
            System.err.println("Could not save the record: " + e.getMessage());
        }
    }

    @FXML
    protected void onYesButtonClick() {
        Navigator.open(View.CHOOSE_FIGHTER, yesButton.getScene().getWindow());
    }

    @FXML
    protected void onCloseButtonClick() {
        Navigator.open(View.START, yesButton.getScene().getWindow());
    }
}
