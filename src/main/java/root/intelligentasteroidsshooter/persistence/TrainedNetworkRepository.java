package root.intelligentasteroidsshooter.persistence;

import root.intelligentasteroidsshooter.ai.NeuralNetwork;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Stores trained networks keyed by their score (one network per score). */
public class TrainedNetworkRepository {
    private static final String DUPLICATE_KEY = "23505";

    private final String jdbcUrl;

    public TrainedNetworkRepository(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
    }

    public TrainedNetworkRepository() {
        this(Databases.TRAINED_NETWORKS);
    }

    /** Saves the network unless one with the same score is already stored. Returns whether it was saved. */
    public synchronized boolean save(int score, NeuralNetwork network) throws SQLException {
        List<String> csv = network.toCsv();
        try (Connection c = connect();
             PreparedStatement stmt = c.prepareStatement("INSERT INTO TrainedNNs "
                     + "(score, firstLayerWeights, firstLayerBiases, secondLayerWeights, secondLayerBiases) "
                     + "VALUES (?, ?, ?, ?, ?)")) {
            stmt.setInt(1, score);
            for (int i = 0; i < 4; i++) stmt.setString(i + 2, csv.get(i));
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            if (DUPLICATE_KEY.equals(e.getSQLState())) return false;
            throw e;
        }
    }

    public Optional<NeuralNetwork> load(int score) throws SQLException {
        try (Connection c = connect();
             PreparedStatement stmt = c.prepareStatement("SELECT * FROM TrainedNNs WHERE score = ?")) {
            stmt.setInt(1, score);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                NeuralNetwork n = NeuralNetwork.fromCsv(rs.getString("firstLayerWeights"),
                        rs.getString("firstLayerBiases"), rs.getString("secondLayerWeights"),
                        rs.getString("secondLayerBiases"));
                n.setFitness(score);
                return Optional.of(n);
            }
        }
    }

    /** Scores of all stored networks, best first. */
    public List<Integer> scores() throws SQLException {
        List<Integer> scores = new ArrayList<>();
        try (Connection c = connect();
             ResultSet rs = c.prepareStatement("SELECT score FROM TrainedNNs ORDER BY score DESC").executeQuery()) {
            while (rs.next()) scores.add(rs.getInt(1));
        }
        return scores;
    }

    public void remove(int score) throws SQLException {
        try (Connection c = connect();
             PreparedStatement stmt = c.prepareStatement("DELETE FROM TrainedNNs WHERE score = ?")) {
            stmt.setInt(1, score);
            stmt.executeUpdate();
        }
    }

    private Connection connect() throws SQLException {
        Connection conn = DriverManager.getConnection(jdbcUrl, "sa", "");
        try (PreparedStatement stmt = conn.prepareStatement("CREATE TABLE IF NOT EXISTS TrainedNNs (score int primary key, "
                + "firstLayerWeights varchar(10000), firstLayerBiases varchar(1000), "
                + "secondLayerWeights varchar(10000), secondLayerBiases varchar(1000))")) {
            stmt.execute();
        } catch (SQLException e) {
            conn.close();
            throw e;
        }
        return conn;
    }
}
