import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class SimonGame {
    public enum InputResult {
        CORRECT,
        ROUND_COMPLETE,
        WRONG
    }

    private final List<SimonColor> sequence = new ArrayList<>();
    private final Random random = new Random();
    private int inputIndex = 0;
    private int roundsCompleted = 0;

    public void startNewGame() {
        sequence.clear();
        roundsCompleted = 0;
        inputIndex = 0;
        addStep();
    }

    public void addStep() {
        SimonColor[] values = SimonColor.values();
        sequence.add(values[random.nextInt(values.length)]);
        inputIndex = 0;
    }

    public InputResult registerInput(SimonColor color) {
        if (sequence.isEmpty()) {
            return InputResult.WRONG;
        }

        SimonColor expected = sequence.get(inputIndex);
        if (expected != color) {
            return InputResult.WRONG;
        }

        inputIndex++;
        if (inputIndex >= sequence.size()) {
            roundsCompleted = sequence.size();
            return InputResult.ROUND_COMPLETE;
        }

        return InputResult.CORRECT;
    }

    public List<SimonColor> getSequence() {
        return Collections.unmodifiableList(sequence);
    }

    public int getRoundsCompleted() {
        return roundsCompleted;
    }
}
