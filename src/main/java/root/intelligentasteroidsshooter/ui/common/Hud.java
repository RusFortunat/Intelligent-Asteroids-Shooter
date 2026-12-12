package root.intelligentasteroidsshooter.ui.common;

import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

/** Text styles shared by the windows. */
public final class Hud {
    private Hud() {}

    /** Overlay label drawn on top of the game, e.g. the score. */
    public static Text label(double x, double y, String text) {
        Text t = new Text(x, y, text);
        t.setViewOrder(-100.0); // always on top
        t.setFill(Color.CRIMSON);
        t.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        return t;
    }

    /** Bold message text used in pop-up panels. */
    public static Text bold(String text, double size) {
        Text t = new Text(text);
        t.setLineSpacing(10);
        t.setFont(Font.font("Arial", FontWeight.BOLD, size));
        return t;
    }
}
