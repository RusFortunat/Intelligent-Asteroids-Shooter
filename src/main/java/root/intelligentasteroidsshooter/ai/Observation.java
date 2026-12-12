package root.intelligentasteroidsshooter.ai;

import root.intelligentasteroidsshooter.game.Asteroid;
import root.intelligentasteroidsshooter.game.GameWorld;

/**
 * What the network "sees": the field is split into 100x100 cells and the input vector marks which of the 3x3
 * cells around the ship hold an asteroid, plus whether the ship is near one of the edges where asteroids spawn.
 *
 * <pre>
 * 0 - X,Y        1 - nextX,Y    2 - nextX,nextY  3 - X,nextY   4 - prevX,nextY
 * 5 - prevX,Y    6 - prevX,prevY 7 - X,prevY     8 - nextX,prevY
 * 9 - left edge  10 - top edge (y = 0)  11 - right edge  12 - bottom edge
 * </pre>
 *
 * Action {@code k} of the network means "fly at {@code k * 45} degrees"; action k moves towards cell
 * {@code k + 1} of the grid above (action 7 towards cell 8).
 */
public final class Observation {
    public static final int SIZE = 13;
    private static final int CELL = 100;

    private Observation() {}

    public static double[] of(GameWorld world) {
        int width = world.config().width();
        int height = world.config().height();
        int cols = width / CELL;
        int rows = height / CELL;

        int X = (int) world.ship().position().x() / CELL;
        int Y = (int) world.ship().position().y() / CELL;
        int prevX = X <= 0 ? cols - 1 : X - 1;
        int prevY = Y <= 0 ? rows - 1 : Y - 1;
        int nextX = X >= cols - 1 ? 0 : X + 1;
        int nextY = Y >= rows - 1 ? 0 : Y + 1;

        double[] obs = new double[SIZE];
        for (Asteroid a : world.asteroids()) {
            // asteroid cells are rounded while the ship's cell is truncated, as in the original implementation
            int ax = (int) Math.round(((int) a.position().x()) / (double) CELL);
            int ay = (int) Math.round(((int) a.position().y()) / (double) CELL);
            if (ax == X && ay == Y) obs[0] = 1;
            if (ax == nextX && ay == Y) obs[1] = 1;
            if (ax == nextX && ay == nextY) obs[2] = 1;
            if (ax == X && ay == nextY) obs[3] = 1;
            if (ax == prevX && ay == nextY) obs[4] = 1;
            if (ax == prevX && ay == Y) obs[5] = 1;
            if (ax == prevX && ay == prevY) obs[6] = 1;
            if (ax == X && ay == prevY) obs[7] = 1;
            if (ax == nextX && ay == prevY) obs[8] = 1;
        }

        if (X == 0 || prevX == 0) obs[9] = 1;
        if (Y == 0 || prevY == 0) obs[10] = 1;
        if (X == cols - 1 || nextX == cols - 1) obs[11] = 1;
        if (Y == rows - 1 || nextY == rows - 1) obs[12] = 1;
        return obs;
    }
}
