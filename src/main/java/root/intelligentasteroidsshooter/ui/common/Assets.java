package root.intelligentasteroidsshooter.ui.common;

import javafx.scene.image.Image;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Paths of the bundled images, loaded once and cached. */
public final class Assets {
    public static final String BASE = "/root/intelligentasteroidsshooter/images/";

    // sprites
    public static final String ASTEROID = BASE + "asteroid_nobackgr.png";
    public static final String FALCON = BASE + "falcon_no_bgr.png";
    public static final String ENTERPRISE = BASE + "start-treck-removebg-preview.png";
    public static final String PEPE = BASE + "pepeShip_nobackgr.png";

    // backgrounds and icons
    public static final String APP_ICON = BASE + "pepega.png";
    public static final String MOVING_STARS = BASE + "stars_moving.gif";
    public static final String DEEP_SPACE = BASE + "deep_space.jpg";
    public static final String GAME_BACKGROUND = BASE + "space2.gif";
    public static final String TRAINING_BACKGROUND = BASE + "trainAIbackground.png";

    public static final String STYLESHEET = "/root/intelligentasteroidsshooter/static/customStyles.css";

    private static final Map<String, Image> CACHE = new ConcurrentHashMap<>();

    private Assets() {}

    public static Image image(String path) {
        return CACHE.computeIfAbsent(path, p -> new Image(url(p)));
    }

    public static String url(String path) {
        var url = Assets.class.getResource(path);
        if (url == null) throw new IllegalArgumentException("Missing resource " + path);
        return url.toExternalForm();
    }
}
