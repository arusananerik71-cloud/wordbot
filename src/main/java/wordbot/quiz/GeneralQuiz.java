package wordbot.quiz;

import wordbot.model.Question;

import java.util.List;

public class GeneralQuiz extends AbstractQuiz {
    public GeneralQuiz(List<Question> questions) {
        super(questions);
    }

    @Override
    public String getTitle() {
        return "🎯 Общий тест";
    }

    @Override
    public String getHistoryLabel() {
        return "Общий тест";
    }

    @Override
    public boolean isStrict() {
        return false;
    }

    @Override
    public String getRetryCommand() {
        return "gen";
    }
}
