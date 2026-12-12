package root.intelligentasteroidsshooter.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HighScoresTest {
    @TempDir
    Path dir;
    HighScores highScores;

    @BeforeEach
    void setUp() {
        highScores = new HighScores(new HighScoreRepository("jdbc:h2:" + dir.resolve("records").toAbsolutePath()));
    }

    @Test
    void anyScoreQualifiesWhileTheTableIsNotFull() throws Exception {
        assertTrue(highScores.qualifies(0));
        for (int i = 1; i <= 9; i++) highScores.submit("p" + i, i * 1000);
        assertTrue(highScores.qualifies(0));
    }

    @Test
    void fullTableKeepsTheTenBestScores() throws Exception {
        for (int i = 1; i <= 10; i++) highScores.submit("p" + i, i * 1000);
        assertFalse(highScores.qualifies(1000), "must beat the lowest entry, not tie it");
        assertTrue(highScores.qualifies(1001));

        HighScore added = highScores.submit("new", 5500);
        List<HighScore> top = highScores.top();
        assertEquals(10, top.size());
        assertEquals(10000, top.get(0).score());
        assertTrue(top.contains(added));
        assertTrue(top.stream().noneMatch(h -> h.name().equals("p1")), "the lowest entry dropped out");
    }

    @Test
    void namesMustBeNonBlankAndUnique() throws Exception {
        highScores.submit("ace", 3000);
        assertFalse(highScores.isNameAvailable("ace"));
        assertFalse(highScores.isNameAvailable(" ace "));
        assertFalse(highScores.isNameAvailable("  "));
        assertTrue(highScores.isNameAvailable("rookie"));
    }

    @Test
    void entriesGetDistinctIds() throws Exception {
        HighScore a = highScores.submit("a", 1);
        HighScore b = highScores.submit("b", 2);
        assertNotEquals(a.id(), b.id());
    }
}
