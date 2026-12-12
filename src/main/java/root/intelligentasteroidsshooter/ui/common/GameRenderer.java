package root.intelligentasteroidsshooter.ui.common;

import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import root.intelligentasteroidsshooter.game.Asteroid;
import root.intelligentasteroidsshooter.game.Entity;
import root.intelligentasteroidsshooter.game.GameWorld;
import root.intelligentasteroidsshooter.game.Projectile;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Draws a {@link GameWorld} into a pane. Keeps one node per entity and adds or removes nodes as entities appear
 * and disappear, so the world itself never touches JavaFX. Must be used on the FX thread.
 */
public class GameRenderer {
    private final Pane pane;
    private final Image shipImage;
    private final Image asteroidImage;
    private final Map<Entity, Node> nodes = new IdentityHashMap<>();

    public GameRenderer(Pane pane, Image shipImage, Image asteroidImage) {
        this.pane = pane;
        this.shipImage = shipImage;
        this.asteroidImage = asteroidImage;
    }

    public void render(GameWorld world) {
        List<Entity> visible = new ArrayList<>(2 + world.asteroids().size() + world.projectiles().size());
        visible.add(world.ship());
        visible.addAll(world.asteroids());
        visible.addAll(world.projectiles());

        var gone = new ArrayList<Entity>();
        for (Entity e : nodes.keySet()) {
            if (!visible.contains(e)) gone.add(e);
        }
        for (Entity e : gone) pane.getChildren().remove(nodes.remove(e));

        place(world.ship(), world.ship().size(), shipImage);
        for (Asteroid a : world.asteroids()) place(a, a.size(), asteroidImage);
        for (Projectile p : world.projectiles()) place(p);
    }

    private void place(Entity e, double size, Image image) {
        ImageView view = (ImageView) nodes.computeIfAbsent(e, k -> {
            ImageView v = new ImageView(image);
            v.setPreserveRatio(true);
            v.setFitWidth(size);
            v.setSmooth(true);
            pane.getChildren().add(v);
            return v;
        });
        double height = size * image.getHeight() / image.getWidth();
        view.setLayoutX(e.position().x() - size / 2);
        view.setLayoutY(e.position().y() - height / 2);
        view.setRotate(e.rotation());
    }

    private void place(Projectile p) {
        Rectangle r = (Rectangle) nodes.computeIfAbsent(p, k -> {
            Rectangle rect = new Rectangle(2 * Projectile.HALF_LENGTH, 2 * Projectile.HALF_WIDTH, Color.RED);
            pane.getChildren().add(rect);
            return rect;
        });
        r.setLayoutX(p.position().x() - Projectile.HALF_LENGTH);
        r.setLayoutY(p.position().y() - Projectile.HALF_WIDTH);
        r.setRotate(p.rotation());
    }

    /** Removes every node this renderer added. */
    public void clear() {
        pane.getChildren().removeAll(nodes.values());
        nodes.clear();
    }
}
