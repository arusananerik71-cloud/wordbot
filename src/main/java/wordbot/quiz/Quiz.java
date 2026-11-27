package wordbot.quiz;

import wordbot.model.Question;

import java.util.ArrayList;
import java.util.List;

/** Базовый класс теста: хранит вопросы и ход прохождения. Подклассы задают правила. */
public abstract class Quiz {
    private final List<Question> questions;
    private final List<Question> mistakes = new ArrayList<>();
    private int current = 0;
    private int correct = 0;

    protected Quiz(List<Question> questions) {
        this.questions = List.copyOf(questions);
    }

    public Question getCurrentQuestion() { return questions.get(current); }

    /** Принимает ответ, возвращает true, если он верный. */
    public boolean answer(int optionIndex) {
        Question q = getCurrentQuestion();
        boolean ok = q.isCorrect(optionIndex);
        if (ok) correct++; else mistakes.add(q);
        current++;
        return ok;
    }

    public boolean isFinished() { return current >= questions.size(); }
    public boolean isPassed() { return isFinished() && mistakes.isEmpty(); }
    public int getNumber() { return current + 1; }
    public int getSize() { return questions.size(); }
    public int getCorrectCount() { return correct; }
    public List<Question> getMistakes() { return mistakes; }

    /** Заголовок для экрана. */
    public abstract String getTitle();

    /** Название теста для истории. */
    public abstract String getHistoryLabel();

    /** true: любая ошибка прерывает тест, и он начинается заново. */
    public abstract boolean isStrict();
}
