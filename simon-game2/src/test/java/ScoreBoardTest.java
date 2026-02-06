import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ScoreBoardTest {

    @Test
    void keepsTopTenScoresInDescendingOrder() {
        ScoreBoard scoreBoard = new ScoreBoard();
        for (int i = 1; i <= 12; i++) {
            scoreBoard.addScore(i);
        }

        List<Integer> topScores = scoreBoard.getTopScores();
        assertEquals(10, topScores.size());
        assertEquals(12, topScores.get(0));
        assertEquals(3, topScores.get(9));
    }

    @Test
    void handlesDuplicateScores() {
        ScoreBoard scoreBoard = new ScoreBoard();
        scoreBoard.addScore(5);
        scoreBoard.addScore(5);
        scoreBoard.addScore(7);

        List<Integer> topScores = scoreBoard.getTopScores();
        assertEquals(3, topScores.size());
        assertEquals(7, topScores.get(0));
        assertEquals(5, topScores.get(1));
        assertEquals(5, topScores.get(2));
    }

    @Test
    void loadsScoresFromFile() throws IOException {
        Path tempFile = Files.createTempFile("scores", ".txt");
        Files.writeString(tempFile, "8\n3\n11\n");

        ScoreBoard scoreBoard = new ScoreBoard(tempFile);
        List<Integer> topScores = scoreBoard.getTopScores();

        assertEquals(3, topScores.size());
        assertEquals(11, topScores.get(0));
        assertEquals(8, topScores.get(1));
        assertEquals(3, topScores.get(2));

        Files.deleteIfExists(tempFile);
    }
}
