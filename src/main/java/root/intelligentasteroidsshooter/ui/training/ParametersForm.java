package root.intelligentasteroidsshooter.ui.training;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.util.Optional;

/** Asks for the population size and the number of training episodes, shown inside the {@link MessagePanel}. */
class ParametersForm {
    /** What the user entered. */
    record Parameters(int populationSize, int episodes) {}

    private final TextField populationField;
    private final TextField episodesField;
    private final Button done;

    ParametersForm(TextField populationField, TextField episodesField, Button done) {
        this.populationField = populationField;
        this.episodesField = episodesField;
        this.done = done;
    }

    void showIn(MessagePanel panel) {
        populationField.clear();
        episodesField.clear();
        Text title = new Text("Choose simulation parameters:");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        Text note = new Text("Recommended parameters are 1000 networks\nand 100 episodes");
        note.setLineSpacing(5);
        note.setFont(Font.font("Arial", 16));
        done.setVisible(true);
        done.setFont(Font.font("Arial", 16));
        panel.show(Pos.CENTER_LEFT, 15, title,
                row("Networks population size: ", populationField),
                row("Number of training episodes: ", episodesField),
                done, note);
    }

    /** The entered parameters, or empty after marking the invalid fields. */
    Optional<Parameters> read() {
        Optional<Integer> population = positive(populationField);
        Optional<Integer> episodes = positive(episodesField);
        if (population.isEmpty() || episodes.isEmpty()) return Optional.empty();
        return Optional.of(new Parameters(population.get(), episodes.get()));
    }

    private static HBox row(String text, TextField field) {
        Label label = new Label(text);
        label.setFont(Font.font("Arial", 16));
        label.setMinWidth(Region.USE_PREF_SIZE); // never truncate the label; the field shrinks instead
        field.setVisible(true);
        field.setPrefColumnCount(6);
        HBox row = new HBox(10, label, field);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private static Optional<Integer> positive(TextField field) {
        try {
            int value = Integer.parseInt(field.getText().trim());
            if (value > 0) return Optional.of(value);
        } catch (NumberFormatException ignored) {
            // fall through
        }
        field.setText("Invalid Input!");
        return Optional.empty();
    }
}
