package wordbot.quiz;

import wordbot.model.Question;

import java.util.List;

/** Общий тест: по 5 случайных вопросов из каждой темы. Ошибки не прерывают тест. */
public class GeneralQuiz extends Quiz {
    public GeneralQuiz(List<Question> questions) { super(questions); }

    @Override public String getTitle() { return "🎯 Общий тест"; }
    @Override public String getHistoryLabel() { return "Общий тест"; }
    @Override public boolean isStrict() { return false; }
}
