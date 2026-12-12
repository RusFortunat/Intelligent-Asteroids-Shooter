package root.intelligentasteroidsshooter.ui.singleplayer;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import root.intelligentasteroidsshooter.persistence.HighScore;
import root.intelligentasteroidsshooter.persistence.HighScores;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** Configures a {@link TableView} to show the record table, padded with empty rows, highlighting one entry. */
public class HighScoreTable {
    private static final String EMPTY_NAME = "EMPTY";
    private static final String HIGHLIGHT = "-fx-background-color: #F08080;";

    private final TableView<HighScore> table;
    private Integer highlightedId;

    public HighScoreTable(TableView<HighScore> table) {
        this.table = table;
        table.getColumns().setAll(List.of(column("Name", HighScore::name), column("Score", h -> "" + h.score())));
        table.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-base: rgba(56, 176, 209, 0);");
        table.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(HighScore row, boolean empty) {
                super.updateItem(row, empty);
                boolean highlight = !empty && row != null && highlightedId != null && row.id() == highlightedId;
                setStyle(highlight ? HIGHLIGHT : "");
            }
        });
    }

    private TableColumn<HighScore, String> column(String title, Function<HighScore, String> value) {
        TableColumn<HighScore, String> c = new TableColumn<>(title);
        c.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        c.prefWidthProperty().bind(table.widthProperty().multiply(0.49));
        c.setStyle("-fx-alignment: CENTER; -fx-font-size: 14px; -fx-text-fill: white;");
        c.setResizable(false);
        c.setSortable(false);
        return c;
    }

    /** Shows {@code scores}, highlighting the entry with {@code highlightedId} (may be {@code null}). */
    public void show(List<HighScore> scores, Integer highlightedId) {
        this.highlightedId = highlightedId;
        List<HighScore> rows = new ArrayList<>(scores);
        while (rows.size() < HighScores.SIZE) rows.add(new HighScore(-rows.size() - 1, EMPTY_NAME, 0));
        table.getItems().setAll(rows);
    }
}
