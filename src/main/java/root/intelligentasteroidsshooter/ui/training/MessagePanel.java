package root.intelligentasteroidsshooter.ui.training;

import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import root.intelligentasteroidsshooter.ui.common.Backgrounds;

/** The beige pop-up in the middle of the training window. */
class MessagePanel {
    private static final Duration LINGER = Duration.seconds(5);

    private final VBox box;
    private final PauseTransition autoHide = new PauseTransition(LINGER);

    MessagePanel(VBox box) {
        this.box = box;
        box.setViewOrder(-100.0); // always on top
        box.setBackground(Backgrounds.color(Color.BEIGE));
        box.setPadding(new Insets(10));
        autoHide.setOnFinished(e -> box.setVisible(false));
    }

    /** Shows the given content until it is replaced or hidden. */
    void show(Pos alignment, double spacing, Node... content) {
        autoHide.stop();
        box.getChildren().setAll(content);
        box.setAlignment(alignment);
        box.setSpacing(spacing);
        box.setVisible(true);
    }

    /** Shows the given content for a few seconds. */
    void flash(Pos alignment, double spacing, Node... content) {
        show(alignment, spacing, content);
        autoHide.playFromStart();
    }

    void hide() {
        autoHide.stop();
        box.setVisible(false);
    }
}
