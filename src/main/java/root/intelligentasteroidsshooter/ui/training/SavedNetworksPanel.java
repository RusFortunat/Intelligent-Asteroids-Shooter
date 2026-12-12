package root.intelligentasteroidsshooter.ui.training;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import root.intelligentasteroidsshooter.persistence.TrainedNetworkRepository;
import root.intelligentasteroidsshooter.ui.common.Backgrounds;

import java.sql.SQLException;
import java.util.Optional;

/** Pop-up listing the saved networks by score; the user picks one to watch it play. */
class SavedNetworksPanel {
    private final VBox box;
    private final ListView<Integer> list;
    private final Label selection;
    private final TrainedNetworkRepository repository;

    SavedNetworksPanel(VBox box, Label title, ListView<Integer> list, Label selection, HBox selectionRow,
                       HBox buttons, TrainedNetworkRepository repository) {
        this.box = box;
        this.list = list;
        this.selection = selection;
        this.repository = repository;

        box.setBackground(Backgrounds.color(Color.BEIGE));
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(20));
        box.setSpacing(10);
        box.setVisible(false);
        title.setText("List of best Networks");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        list.setCellFactory(listView -> new ScoreCell());
        list.setStyle("-fx-font-size:16.0;");
        list.getSelectionModel().selectedItemProperty().addListener((obs, old, score) ->
                selection.setText("Your selection: " + (score == null ? "" : score)));
        selectionRow.setAlignment(Pos.CENTER_LEFT);
        selection.setFont(Font.font("Arial", 18));
        buttons.setSpacing(30);
        buttons.setAlignment(Pos.CENTER);
    }

    /** Reloads the list from the database and shows the panel. */
    void open() {
        list.getItems().clear();
        try {
            list.getItems().setAll(repository.scores());
        } catch (SQLException e) {
            System.err.println("Could not read saved networks: " + e.getMessage());
        }
        selection.setText("Your selection: ");
        box.setVisible(true);
    }

    Optional<Integer> selectedScore() {
        return Optional.ofNullable(list.getSelectionModel().getSelectedItem());
    }

    void hide() {
        box.setVisible(false);
    }

    /** Centred "Score: N" cell; uses the cell's own text so the selected row keeps a readable text colour. */
    private static final class ScoreCell extends ListCell<Integer> {
        ScoreCell() {
            setAlignment(Pos.CENTER);
        }

        @Override
        protected void updateItem(Integer score, boolean empty) {
            super.updateItem(score, empty);
            setText(empty || score == null ? null : "Score: " + score);
        }
    }
}
