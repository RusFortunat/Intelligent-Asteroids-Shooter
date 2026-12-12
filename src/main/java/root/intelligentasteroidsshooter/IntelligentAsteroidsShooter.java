package root.intelligentasteroidsshooter;

import javafx.application.Application;
import javafx.stage.Stage;
import root.intelligentasteroidsshooter.ui.Navigator;
import root.intelligentasteroidsshooter.ui.View;

public class IntelligentAsteroidsShooter extends Application {

    @Override
    public void start(Stage primaryStage) {
        // every screen opens its own window (see Navigator), so the primary stage is not used
        Navigator.open(View.START, null);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
