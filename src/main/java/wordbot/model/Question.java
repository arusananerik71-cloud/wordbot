package wordbot.model;

import java.util.List;

public final class Question {
    private final Word word;
    private final List<String> options;
    private final int correctIndex;

    public Question(Word word, List<String> options, int correctIndex) {
        if (word == null || options == null || options.isEmpty()) {
            throw new IllegalArgumentException();
        }
        this.word = word;
        this.options = List.copyOf(options);
        if (correctIndex < 0 || correctIndex >= this.options.size()) {
            throw new IllegalArgumentException();
        }
        this.correctIndex = correctIndex;
    }

    public Word getWord() {
        return word;
    }

    public List<String> getOptions() {
        return options;
    }

    public int getCorrectIndex() {
        return correctIndex;
    }

    public String getCorrectAnswer() {
        return options.get(correctIndex);
    }

    public boolean isCorrect(int optionIndex) {
        return optionIndex >= 0 && optionIndex < options.size() && optionIndex == correctIndex;
    }
}
