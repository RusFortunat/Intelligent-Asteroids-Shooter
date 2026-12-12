package root.intelligentasteroidsshooter.persistence;

import java.sql.SQLException;
import java.util.List;

/** The record table: the best {@value #SIZE} scores, each under a distinct name. */
public class HighScores {
    public static final int SIZE = 10;

    private final HighScoreRepository repository;

    public HighScores(HighScoreRepository repository) {
        this.repository = repository;
    }

    /** The current table, best first, at most {@value #SIZE} entries. */
    public List<HighScore> top() throws SQLException {
        List<HighScore> all = repository.findAll();
        return List.copyOf(all.subList(0, Math.min(SIZE, all.size())));
    }

    /** Whether {@code score} earns a place in the table. */
    public boolean qualifies(int score) throws SQLException {
        List<HighScore> top = top();
        return top.size() < SIZE || score > top.get(top.size() - 1).score();
    }

    /** Whether a new entry may use {@code name}: not blank and not already in the table. */
    public boolean isNameAvailable(String name) throws SQLException {
        if (name == null || name.isBlank()) return false;
        return top().stream().noneMatch(h -> h.name().equals(name.trim()));
    }

    /** Adds the entry and drops everything that falls out of the table. Returns the stored entry. */
    public HighScore submit(String name, int score) throws SQLException {
        HighScore added = repository.add(name.trim(), score);
        List<HighScore> all = repository.findAll();
        for (HighScore h : all.subList(Math.min(SIZE, all.size()), all.size())) {
            repository.remove(h.id());
        }
        return added;
    }
}
