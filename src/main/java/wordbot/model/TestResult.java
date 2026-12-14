package wordbot.model;

import java.time.Instant;

public final class TestResult {
    private final String label;
    private final int correct;
    private final int total;
    private final boolean passed;
    private final Instant time;

    public TestResult(String label, int correct, int total, boolean passed, Instant time) {
        if (label == null || label.isBlank() || total <= 0 || correct < 0 || correct > total || time == null) {
            throw new IllegalArgumentException();
        }
        this.label = label.trim();
        this.correct = correct;
        this.total = total;
        this.passed = passed;
        this.time = time;
    }

    public String getLabel() {
        return label;
    }

    public int getCorrect() {
        return correct;
    }

    public int getTotal() {
        return total;
    }

    public boolean isPassed() {
        return passed;
    }

    public Instant getTime() {
        return time;
    }
}
