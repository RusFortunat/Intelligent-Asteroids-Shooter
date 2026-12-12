package root.intelligentasteroidsshooter.ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Group;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;
import javafx.stage.Window;
import root.intelligentasteroidsshooter.ui.common.Assets;

import java.io.IOException;
import java.io.UncheckedIOException;

/** Opens windows. Every screen of the app is its own window; moving on closes the previous one. */
public final class Navigator {
    private static final String TITLE = "Intelligent Asteroids Shooter";

    /**
     * Zoom applied to every window, so the fixed-size layouts stay readable on large screens. Override with
     * {@code -Dias.uiScale=1.0}, e.g. where the operating system already scales the app.
     */
    public static final double UI_SCALE = uiScale();

    private Navigator() {}

    /**
     * Shows {@code view} in a new window and closes {@code from}, if given.
     *
     * @return the view's controller, for passing it data
     */
    public static <T> T open(View view, Window from) {
        FXMLLoader loader = new FXMLLoader(Navigator.class.getResource(view.resource()));
        Parent root;
        try {
            root = loader.load();
        } catch (IOException e) {
            throw new UncheckedIOException("Could not load " + view.resource(), e);
        }
        T controller = loader.getController();
        Stage stage = open(root, from);
        if (controller instanceof ClosableView closable) {
            stage.setOnHidden(e -> closable.onClose());
        }
        return controller;
    }

    /** Shows {@code root} in a new window and closes {@code from}, if given. */
    public static Stage open(Parent root, Window from) {
        Stage stage = new Stage();
        stage.setScene(scene(root));
        stage.setTitle(TITLE);
        stage.getIcons().setAll(Assets.image(Assets.APP_ICON));
        stage.setResizable(false); // layouts have a fixed size
        stage.show();
        if (from != null) from.hide();
        return stage;
    }

    /** A scene showing {@code root} zoomed by {@link #UI_SCALE}, with the app's stylesheet. */
    private static Scene scene(Parent root) {
        root.getTransforms().add(new Scale(UI_SCALE, UI_SCALE, 0, 0));
        Scene scene = new Scene(new Group(root)); // the Group's bounds include the zoom, so the window grows with it
        scene.getStylesheets().add(Assets.url(Assets.STYLESHEET));
        return scene;
    }

    private static double uiScale() {
        try {
            double s = Double.parseDouble(System.getProperty("ias.uiScale", "1.5"));
            return s > 0 ? s : 1.5;
        } catch (NumberFormatException e) {
            return 1.5;
        }
    }
}
