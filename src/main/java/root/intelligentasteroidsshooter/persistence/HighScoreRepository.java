package root.intelligentasteroidsshooter.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Plain storage of the single-player record table; the top-10 rules live in {@link HighScores}. */
public class HighScoreRepository {
    private final String jdbcUrl;

    public HighScoreRepository(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
    }

    public HighScoreRepository() {
        this(Databases.RECORDS);
    }

    /** All entries, best first. */
    public List<HighScore> findAll() throws SQLException {
        List<HighScore> scores = new ArrayList<>();
        try (Connection c = connect();
             ResultSet rs = c.prepareStatement("SELECT id, name, score FROM RecordTable ORDER BY score DESC, id")
                     .executeQuery()) {
            while (rs.next()) scores.add(new HighScore(rs.getInt("id"), rs.getString("name"), rs.getInt("score")));
        }
        return scores;
    }

    /** Stores a new entry under the next free id and returns it. */
    public synchronized HighScore add(String name, int score) throws SQLException {
        try (Connection c = connect()) {
            int id;
            try (ResultSet rs = c.prepareStatement("SELECT COALESCE(MAX(id), 0) + 1 FROM RecordTable").executeQuery()) {
                rs.next();
                id = rs.getInt(1);
            }
            try (PreparedStatement stmt = c.prepareStatement("INSERT INTO RecordTable (id, name, score) VALUES (?, ?, ?)")) {
                stmt.setInt(1, id);
                stmt.setString(2, name);
                stmt.setInt(3, score);
                stmt.executeUpdate();
            }
            return new HighScore(id, name, score);
        }
    }

    public void remove(int id) throws SQLException {
        try (Connection c = connect();
             PreparedStatement stmt = c.prepareStatement("DELETE FROM RecordTable WHERE id = ?")) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    private Connection connect() throws SQLException {
        Connection conn = DriverManager.getConnection(jdbcUrl, "sa", "");
        try (PreparedStatement stmt = conn.prepareStatement(
                "CREATE TABLE IF NOT EXISTS RecordTable (id int primary key, name varchar(255), score int)")) {
            stmt.execute();
        } catch (SQLException e) {
            conn.close();
            throw e;
        }
        return conn;
    }
}
