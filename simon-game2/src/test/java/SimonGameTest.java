import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class SimonGameTest {

    @Test
    void startNewGameCreatesFirstStep() {
        SimonGame game = new SimonGame();
        game.startNewGame();

        assertEquals(1, game.getSequence().size());
        assertEquals(0, game.getRoundsCompleted());
    }

    @Test
    void correctInputCompletesRound() {
        SimonGame game = new SimonGame();
        game.startNewGame();

        SimonColor first = game.getSequence().get(0);
        SimonGame.InputResult result = game.registerInput(first);

        assertEquals(SimonGame.InputResult.ROUND_COMPLETE, result);
        assertEquals(1, game.getRoundsCompleted());
    }

    @Test
    void wrongInputEndsRound() {
        SimonGame game = new SimonGame();
        game.startNewGame();

        SimonColor first = game.getSequence().get(0);
        SimonColor wrong = differentColor(first);
        SimonGame.InputResult result = game.registerInput(wrong);

        assertEquals(SimonGame.InputResult.WRONG, result);
        assertNotEquals(1, game.getRoundsCompleted());
    }

    private SimonColor differentColor(SimonColor original) {
        for (SimonColor color : SimonColor.values()) {
            if (color != original) {
                return color;
            }
        }
        return original;
    }
}
