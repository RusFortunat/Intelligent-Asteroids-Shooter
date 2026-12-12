package root.intelligentasteroidsshooter.ui;

/** The FXML-backed windows of the app. */
public enum View {
    START("start-view.fxml"),
    CHOOSE_FIGHTER("choose-fighter.fxml"),
    GAME_OVER("restart-view.fxml"),
    TRAINING("AI-training-pane.fxml");

    private static final String FXML_DIR = "/root/intelligentasteroidsshooter/";

    private final String file;

    View(String file) {
        this.file = file;
    }

    String resource() {
        return FXML_DIR + file;
    }
}
