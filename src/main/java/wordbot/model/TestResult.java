package wordbot.model;

import java.time.Instant;

/** Результат пройденного теста (для статистики). */
public class TestResult {
    private final String label;
    private final int correct;
    private final int total;
    private final boolean passed;
    private final Instant time;

    public TestResult(String label, int correct, int total, boolean passed, Instant time) {
        this.label = label;
        this.correct = correct;
        this.total = total;
        this.passed = passed;
        this.time = time;
    }

    public String getLabel() { return label; }
    public int getCorrect() { return correct; }
    public int getTotal() { return total; }
    public boolean isPassed() { return passed; }
    public Instant getTime() { return time; }
}
