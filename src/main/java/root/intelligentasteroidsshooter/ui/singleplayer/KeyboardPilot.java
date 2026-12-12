package root.intelligentasteroidsshooter.ui.singleplayer;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import root.intelligentasteroidsshooter.game.GameWorld;
import root.intelligentasteroidsshooter.game.Pilot;
import root.intelligentasteroidsshooter.game.Ship;

import java.util.EnumSet;
import java.util.Set;

/** Arrow keys steer, SPACE fires. */
public class KeyboardPilot implements Pilot {
    private final Set<KeyCode> pressed = EnumSet.noneOf(KeyCode.class);

    public KeyboardPilot(Scene scene) {
        scene.setOnKeyPressed(e -> pressed.add(e.getCode()));
        scene.setOnKeyReleased(e -> pressed.remove(e.getCode()));
    }

    @Override
    public boolean steer(GameWorld world) {
        Ship ship = world.ship();
        if (pressed.contains(KeyCode.LEFT)) ship.turnLeft();
        if (pressed.contains(KeyCode.RIGHT)) ship.turnRight();
        if (pressed.contains(KeyCode.UP)) ship.accelerate();
        if (pressed.contains(KeyCode.DOWN)) ship.decelerate();
        return pressed.contains(KeyCode.SPACE);
    }
}
