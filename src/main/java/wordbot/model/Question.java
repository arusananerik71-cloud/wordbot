package wordbot.model;

import java.util.List;

/** Вопрос теста: слово и варианты перевода. */
public class Question {
    private final Word word;
    private final List<String> options;
    private final int correctIndex;

    public Question(Word word, List<String> options, int correctIndex) {
        this.word = word;
        this.options = List.copyOf(options);
        this.correctIndex = correctIndex;
    }

    public Word getWord() { return word; }
    public List<String> getOptions() { return options; }
    public int getCorrectIndex() { return correctIndex; }
    public String getCorrectAnswer() { return options.get(correctIndex); }
    public boolean isCorrect(int optionIndex) { return optionIndex == correctIndex; }
}
