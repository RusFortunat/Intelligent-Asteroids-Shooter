package root.intelligentasteroidsshooter.ui.common;

import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.paint.Color;

/** Shorthands for the backgrounds used across the windows. */
public final class Backgrounds {
    private Backgrounds() {}

    /** The image at {@code path}, tiled. */
    public static Background tiled(String path) {
        return image(path, BackgroundRepeat.REPEAT);
    }

    /** The image at {@code path}, drawn once in the top-left corner. */
    public static Background single(String path) {
        return image(path, BackgroundRepeat.NO_REPEAT);
    }

    public static Background color(Color color) {
        return new Background(new BackgroundFill(color, null, null));
    }

    private static Background image(String path, BackgroundRepeat repeat) {
        return new Background(new BackgroundImage(Assets.image(path), repeat, repeat,
                BackgroundPosition.DEFAULT, BackgroundSize.DEFAULT));
    }
}
