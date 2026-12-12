package root.intelligentasteroidsshooter.ui.training;

import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import root.intelligentasteroidsshooter.ai.GenerationResult;
import root.intelligentasteroidsshooter.ui.common.Backgrounds;

/** The chart on the right of the training window. Each {@code show...} method replaces the previous chart. */
class PerformanceChart {
    private final Pane pane;

    PerformanceChart(Pane pane) {
        this.pane = pane;
        pane.setBackground(Backgrounds.color(Color.GAINSBORO));
    }

    /** Empty chart shown before anything has run. */
    void showPlaceholder() {
        replace(axis("Episode", 0, 20, 5), axis("Score", -3500, 1000, 500));
    }

    /** Average and best score per generation of a training run. */
    TrainingSeries showTraining(int episodes) {
        LineChart<Number, Number> chart = replace(
                axis("Episode", 0, episodes, Math.max(1, episodes / 10)), autoAxis("Score"));
        TrainingSeries s = new TrainingSeries(series("average"), series("best"));
        chart.getData().add(s.average);
        chart.getData().add(s.best);
        chart.setLegendVisible(true);
        return s;
    }

    /** Points scored in each game of a loaded network. */
    GameSeries showGames() {
        LineChart<Number, Number> chart = replace(autoAxis("Game Number"), autoAxis("Total Points"));
        GameSeries s = new GameSeries(series("points"));
        chart.getData().add(s.points);
        return s;
    }

    static final class TrainingSeries {
        private final XYChart.Series<Number, Number> average;
        private final XYChart.Series<Number, Number> best;

        private TrainingSeries(XYChart.Series<Number, Number> average, XYChart.Series<Number, Number> best) {
            this.average = average;
            this.best = best;
        }

        void add(GenerationResult r) {
            average.getData().add(new XYChart.Data<>(r.generation(), r.averageFitness()));
            best.getData().add(new XYChart.Data<>(r.generation(), r.bestFitness()));
        }
    }

    static final class GameSeries {
        private final XYChart.Series<Number, Number> points;

        private GameSeries(XYChart.Series<Number, Number> points) {
            this.points = points;
        }

        void add(int score) {
            points.getData().add(new XYChart.Data<>(points.getData().size() + 1, score));
        }
    }

    private LineChart<Number, Number> replace(NumberAxis xAxis, NumberAxis yAxis) {
        LineChart<Number, Number> chart = new LineChart<>(xAxis, yAxis);
        chart.setStyle("-fx-font-size: 20px;");
        chart.setLegendVisible(false);
        chart.setCreateSymbols(false);
        chart.setAnimated(false);
        chart.setLayoutX(-15);
        chart.setLayoutY(50);
        Text title = new Text(0, 40, "Neural Networks Performance");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        title.setWrappingWidth(pane.getPrefWidth()); // centred across the pane, so it never sticks out
        title.setTextAlignment(TextAlignment.CENTER);
        pane.getChildren().setAll(chart, title);
        return chart;
    }

    private static NumberAxis axis(String label, double lower, double upper, double tick) {
        NumberAxis axis = new NumberAxis(lower, upper, tick);
        style(axis, label);
        return axis;
    }

    private static NumberAxis autoAxis(String label) {
        NumberAxis axis = new NumberAxis();
        axis.setAutoRanging(true);
        style(axis, label);
        return axis;
    }

    private static void style(NumberAxis axis, String label) {
        axis.setLabel(label);
        axis.setTickLabelFont(Font.font(15));
    }

    private static XYChart.Series<Number, Number> series(String name) {
        XYChart.Series<Number, Number> s = new XYChart.Series<>();
        s.setName(name);
        return s;
    }
}
