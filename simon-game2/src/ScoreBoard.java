import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ScoreBoard {
    private static final Path DEFAULT_STORAGE = Path.of("data", "scores.txt");

    private final List<Integer> topScores = new ArrayList<>();
    private final Path storageFile;

    public ScoreBoard() {
        this(DEFAULT_STORAGE);
    }

    public ScoreBoard(Path storageFile) {
        this.storageFile = storageFile;
        if (storageFile != null) {
            loadFromFile();
            sortAndTrim();
        }
    }

    public void addScore(int score) {
        topScores.add(score);
        sortAndTrim();
        saveToFile();
    }

    public List<Integer> getTopScores() {
        return Collections.unmodifiableList(topScores);
    }

    private void sortAndTrim() {
        topScores.sort(Comparator.reverseOrder());
        if (topScores.size() > 10) {
            topScores.subList(10, topScores.size()).clear();
        }
    }

    private void loadFromFile() {
        if (storageFile == null || !Files.exists(storageFile)) {
            return;
        }

        try {
            for (String line : Files.readAllLines(storageFile)) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    topScores.add(Integer.parseInt(trimmed));
                }
            }
        } catch (IOException | NumberFormatException ignored) {
            topScores.clear();
        }
    }

    private void saveToFile() {
        if (storageFile == null) {
            return;
        }

        try {
            Path parent = storageFile.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            List<String> lines = topScores.stream()
                    .map(String::valueOf)
                    .toList();
            Files.write(storageFile, lines);
        } catch (IOException ignored) {
            // Keep gameplay working even if file writing fails.
        }
    }
}
