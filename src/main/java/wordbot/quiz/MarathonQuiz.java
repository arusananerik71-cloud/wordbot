package wordbot.quiz;

import wordbot.model.Question;

import java.util.List;

/** Марафон: все слова из всех тем сразу. */
public class MarathonQuiz extends Quiz {
    public MarathonQuiz(List<Question> questions) { super(questions); }

    @Override public String getTitle() { return "🏃 Марафон"; }
    @Override public String getHistoryLabel() { return "Марафон"; }
    @Override public boolean isStrict() { return false; }
}
