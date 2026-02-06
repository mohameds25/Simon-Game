import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SimonGame game = new SimonGame();
            ScoreBoard scoreBoard = new ScoreBoard();
            SimonUI ui = new SimonUI(game, scoreBoard);
            ui.show();
        });
    }
}
