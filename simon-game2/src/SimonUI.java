import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class SimonUI {
    private final SimonGame game;
    private final ScoreBoard scoreBoard;
    private final JFrame frame = new JFrame("Simon Game");
    private final JLabel statusLabel = new JLabel("Press Start", SwingConstants.CENTER);
    private final JButton startButton = new JButton("Start");
    private final JButton resetButton = new JButton("Reset");
    private final JLabel scoreLabel = new JLabel("Score: 0", SwingConstants.RIGHT);
    private final DefaultListModel<String> topScoresModel = new DefaultListModel<>();
    private final JList<String> topScoresList = new JList<>(topScoresModel);
    private final Map<SimonColor, JButton> buttons = new EnumMap<>(SimonColor.class);
    private boolean acceptingInput = false;

    public SimonUI(SimonGame game, ScoreBoard scoreBoard) {
        this.game = game;
        this.scoreBoard = scoreBoard;
        buildUI();
    }

    public void show() {
        frame.setVisible(true);
    }

    private void buildUI() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));

        JPanel grid = new JPanel(new GridLayout(2, 2, 10, 10));
        grid.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        for (SimonColor color : SimonColor.values()) {
            JButton button = new JButton();
            button.setBackground(color.getBase());
            button.setOpaque(true);
            button.setBorderPainted(false);
            button.setPreferredSize(new Dimension(140, 140));
            button.addActionListener(e -> handleInput(color));
            buttons.put(color, button);
            grid.add(button);
        }

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(resetButton, BorderLayout.WEST);
        topPanel.add(statusLabel, BorderLayout.CENTER);
        JPanel rightPanel = new JPanel(new GridLayout(2, 1, 0, 6));
        rightPanel.add(scoreLabel);
        rightPanel.add(startButton);
        topPanel.add(rightPanel, BorderLayout.EAST);

        startButton.addActionListener(e -> startGame());
        resetButton.addActionListener(e -> resetGame());

        JPanel scoresPanel = new JPanel(new BorderLayout(6, 6));
        scoresPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 10));
        JLabel scoresTitle = new JLabel("Top 10", SwingConstants.CENTER);
        scoresPanel.add(scoresTitle, BorderLayout.NORTH);
        scoresPanel.add(new JScrollPane(topScoresList), BorderLayout.CENTER);

        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(grid, BorderLayout.CENTER);
        frame.add(scoresPanel, BorderLayout.EAST);

        setButtonsEnabled(false);
        refreshTopScores();
        frame.pack();
        frame.setLocationRelativeTo(null);
    }

    private void startGame() {
        startButton.setEnabled(false);
        resetButton.setEnabled(true);
        scoreLabel.setText("Score: 0");
        statusLabel.setText("Watch the pattern");
        game.startNewGame();
        playSequence();
    }

    private void playSequence() {
        setButtonsEnabled(false);
        acceptingInput = false;

        List<SimonColor> sequence = game.getSequence();
        final int[] index = {0};

        Timer timer = new Timer(700, null);
        timer.addActionListener(e -> {
            if (index[0] >= sequence.size()) {
                timer.stop();
                statusLabel.setText("Your turn");
                setButtonsEnabled(true);
                acceptingInput = true;
                return;
            }

            flash(sequence.get(index[0]));
            index[0]++;
        });
        timer.setInitialDelay(500);
        timer.start();
    }

    private void flash(SimonColor color) {
        JButton button = buttons.get(color);
        button.setBackground(color.getFlash());
        Timer t = new Timer(300, e -> button.setBackground(color.getBase()));
        t.setRepeats(false);
        t.start();
    }

    private void handleInput(SimonColor color) {
        if (!acceptingInput) {
            return;
        }

        flash(color);
        SimonGame.InputResult result = game.registerInput(color);
        if (result == SimonGame.InputResult.WRONG) {
            acceptingInput = false;
            endGame();
            return;
        }

        if (result == SimonGame.InputResult.ROUND_COMPLETE) {
            scoreLabel.setText("Score: " + game.getRoundsCompleted());
            statusLabel.setText("Good! Next round...");
            game.addStep();
            playSequence();
        }
    }

    private void endGame() {
        setButtonsEnabled(false);
        startButton.setEnabled(true);
        int score = game.getRoundsCompleted();
        scoreBoard.addScore(score);
        refreshTopScores();
        statusLabel.setText("Game over. Score: " + score);

        String topScores = formatTopScores(scoreBoard.getTopScores());
        JOptionPane.showMessageDialog(frame,
                "Your score: " + score + "\nTop 10 Scores:\n" + topScores,
                "Game Over",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private String formatTopScores(List<Integer> scores) {
        if (scores.isEmpty()) {
            return "No scores yet";
        }
        return scores.stream()
                .map(s -> "- " + s)
                .collect(Collectors.joining("\n"));
    }

    private void refreshTopScores() {
        topScoresModel.clear();
        int rank = 1;
        for (Integer score : scoreBoard.getTopScores()) {
            topScoresModel.addElement(rank + ". " + score);
            rank++;
        }
        if (topScoresModel.isEmpty()) {
            topScoresModel.addElement("No scores yet");
        }
    }

    private void resetGame() {
        acceptingInput = false;
        setButtonsEnabled(false);
        startButton.setEnabled(true);
        scoreLabel.setText("Score: 0");
        statusLabel.setText("Press Start");
    }

    private void setButtonsEnabled(boolean enabled) {
        for (JButton button : buttons.values()) {
            button.setEnabled(enabled);
        }
    }
}
