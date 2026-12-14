package wordbot.quiz;

import wordbot.model.Question;
import wordbot.model.User;

import java.util.List;

public interface Quiz {
    Question getCurrentQuestion();

    boolean answer(int optionIndex);

    boolean isFinished();

    boolean isPassed();

    boolean isStrict();

    int getNumber();

    int getSize();

    int getCorrectCount();

    List<Question> getMistakes();

    String getTitle();

    String getHistoryLabel();

    String getRetryCommand();

    void applyProgress(User user);

    QuizOutcome buildFailureOutcome(String feedback);

    QuizOutcome buildCompletionOutcome(User user, String feedback);
}
