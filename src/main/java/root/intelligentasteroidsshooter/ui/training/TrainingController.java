package root.intelligentasteroidsshooter.ui.training;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import root.intelligentasteroidsshooter.ai.EvolutionaryTrainer;
import root.intelligentasteroidsshooter.ai.NeuralNetwork;
import root.intelligentasteroidsshooter.ai.NeuralPilot;
import root.intelligentasteroidsshooter.ai.Observation;
import root.intelligentasteroidsshooter.game.GameConfig;
import root.intelligentasteroidsshooter.persistence.TrainedNetworkRepository;
import root.intelligentasteroidsshooter.ui.ClosableView;
import root.intelligentasteroidsshooter.ui.Navigator;
import root.intelligentasteroidsshooter.ui.View;
import root.intelligentasteroidsshooter.ui.common.Assets;
import root.intelligentasteroidsshooter.ui.common.Backgrounds;
import root.intelligentasteroidsshooter.ui.common.Hud;

import java.sql.SQLException;
import java.util.Optional;

/**
 * The "Train your AI" window. Training runs on a background thread ({@link TrainingSession}) while the game pane
 * shows the best network found so far playing ({@link NetworkDemo}). The regions of the window are handled by
 * {@link MessagePanel}, {@link ParametersForm}, {@link PerformanceChart} and {@link SavedNetworksPanel}.
 */
public class TrainingController implements ClosableView {
    /** Decision interval of the pilot, in simulation steps (0.2 s +/- 0.1 s during training). */
    private static final int TRAINING_MIN_DECISION_STEPS = 6;
    private static final int TRAINING_MAX_DECISION_STEPS = 18;
    /** Loaded networks decide twice as often (0.1 s +/- 0.05 s). */
    private static final int LOADED_MIN_DECISION_STEPS = 3;
    private static final int LOADED_MAX_DECISION_STEPS = 9;

    @FXML
    private AnchorPane anchorPane;
    @FXML
    private Pane gamingPane;
    @FXML
    private Pane graphPane;
    @FXML
    private Button beginTraining;
    @FXML
    private Button done;
    @FXML
    private VBox messageWindow;
    @FXML
    private TextField userInputNN;
    @FXML
    private TextField userInputEpNum;
    @FXML
    private VBox loadListPane;
    @FXML
    private Label loadListLabel;
    @FXML
    private ListView<Integer> loadList;
    @FXML
    private Label selection;
    @FXML
    private HBox wrapSelection;
    @FXML
    private HBox loadButtons;

    private final TrainedNetworkRepository repository = new TrainedNetworkRepository();
    private MessagePanel messages;
    private ParametersForm parametersForm;
    private PerformanceChart chart;
    private SavedNetworksPanel savedNetworks;

    private TrainingSession training;
    private NetworkDemo demo;
    private Text episodeLabel;

    @FXML
    public void initialize() {
        anchorPane.setBackground(Backgrounds.single(Assets.TRAINING_BACKGROUND));
        gamingPane.setBackground(Backgrounds.single(Assets.GAME_BACKGROUND));
        gamingPane.setClip(new Rectangle(GameConfig.WIDTH, GameConfig.HEIGHT));

        messages = new MessagePanel(messageWindow);
        parametersForm = new ParametersForm(userInputNN, userInputEpNum, done);
        chart = new PerformanceChart(graphPane);
        savedNetworks = new SavedNetworksPanel(loadListPane, loadListLabel, loadList, selection, wrapSelection,
                loadButtons, repository);

        chart.showPlaceholder();
        Text welcome = Hud.bold("Welcome!", 24);
        welcome.setLineSpacing(0);
        messages.show(Pos.CENTER, 20, welcome,
                Hud.bold("Here we will train neural networks \n        to control our spaceship.", 24),
                Hud.bold("Press 'Begin' to start.", 24));
    }

    // ---- training ----

    @FXML
    protected void beginToTrainAI() {
        stopAll();
        savedNetworks.hide();
        parametersForm.showIn(messages);
    }

    @FXML
    protected void passParamenters() {
        parametersForm.read().ifPresent(p -> {
            beginTraining.setText("Restart");
            startTraining(p.populationSize(), p.episodes());
        });
    }

    private void startTraining(int populationSize, int episodes) {
        stopAll();
        PerformanceChart.TrainingSeries series = chart.showTraining(episodes);

        Text label = Hud.label(315, 30, "Episode: 0");
        episodeLabel = label;
        gamingPane.getChildren().add(label);

        NeuralPilot pilot = new NeuralPilot(randomNetwork(), TRAINING_MIN_DECISION_STEPS, TRAINING_MAX_DECISION_STEPS);
        demo = new NetworkDemo(gamingPane, pilot, score -> {});
        demo.start();

        // Updates are queued on the FX thread and may arrive after the user pressed Restart or Load;
        // those from a session that is no longer current are ignored.
        TrainingSession[] self = new TrainingSession[1];
        self[0] = new TrainingSession(populationSize, episodes, repository,
                result -> {
                    if (training != self[0]) return;
                    series.add(result);
                    label.setText("Episode: " + result.generation());
                    pilot.setNetwork(result.best()); // plays from the next game on
                },
                () -> {
                    if (training == self[0]) trainingFinished();
                });
        training = self[0];
        training.start();

        messages.flash(Pos.CENTER, 30,
                Hud.bold("We create " + populationSize + " neural networks\n"
                        + "with randomly chosen parameters\n"
                        + "and train them in the background.", 22),
                Hud.bold("The game shows the best network\n   so far; the ship always shoots.", 22));
    }

    private static NeuralNetwork randomNetwork() {
        return NeuralNetwork.random(Observation.SIZE, EvolutionaryTrainer.HIDDEN_SIZE, EvolutionaryTrainer.OUTPUT_SIZE);
    }

    private void trainingFinished() {
        messageWindow.setPadding(new Insets(20));
        messages.flash(Pos.CENTER, 20,
                Hud.bold("The training is finished", 22), Hud.bold("To test the performance, load the models", 22));
    }

    // ---- watching saved networks ----

    @FXML
    protected void loadTrainedModelButton() {
        stopAll();
        messages.hide();
        savedNetworks.open();
    }

    @FXML
    protected void loadNetwork() {
        Optional<Integer> score = savedNetworks.selectedScore();
        if (score.isEmpty()) return;
        Optional<NeuralNetwork> network;
        try {
            network = repository.load(score.get());
        } catch (SQLException | IllegalArgumentException e) {
            System.err.println("Could not load network: " + e.getMessage());
            return;
        }
        if (network.isEmpty()) return;
        savedNetworks.hide();
        stopAll();

        PerformanceChart.GameSeries series = chart.showGames();
        NeuralPilot pilot = new NeuralPilot(network.get(), LOADED_MIN_DECISION_STEPS, LOADED_MAX_DECISION_STEPS);
        demo = new NetworkDemo(gamingPane, pilot, series::add);
        demo.start();
    }

    @FXML
    protected void cancelLoad() {
        savedNetworks.hide();
    }

    // ---- window ----

    @FXML
    protected void closeTrainingSession() {
        Navigator.open(View.START, anchorPane.getScene().getWindow()); // closing triggers onClose()
    }

    /** Stops the demo and the background training, however the window is closed. */
    @Override
    public void onClose() {
        stopAll();
        messages.hide();
    }

    private void stopAll() {
        if (training != null) training.stop();
        training = null;
        if (demo != null) demo.stop();
        demo = null;
        if (episodeLabel != null) gamingPane.getChildren().remove(episodeLabel);
        episodeLabel = null;
    }
}
