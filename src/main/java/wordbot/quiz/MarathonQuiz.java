package wordbot.quiz;

import wordbot.model.Question;

import java.util.List;

public class MarathonQuiz extends AbstractQuiz {
    public MarathonQuiz(List<Question> questions) {
        super(questions);
    }

    @Override
    public String getTitle() {
        return "🏃 Марафон";
    }

    @Override
    public String getHistoryLabel() {
        return "Марафон";
    }

    @Override
    public boolean isStrict() {
        return false;
    }

    @Override
    public String getRetryCommand() {
        return "mar";
    }
}
